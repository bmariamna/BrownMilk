package com.example.brownmilk.ui;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.brownmilk.R;
import com.example.brownmilk.domain.CartItem;
import com.example.brownmilk.domain.Catalog;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public class CartActivity extends AppCompatActivity {
    private CartViewModel model;
    private final ActivityResultLauncher<String> permission =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> placeOrder());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);
        Ui.setupBack(this);
        model = new ViewModelProvider(this).get(CartViewModel.class);

        Ui.SimpleAdapter<CartItem> cartAdapter = new Ui.SimpleAdapter<>(R.layout.item_cart, (view, item) -> {
            Ui.show(view, R.id.name, item.product.name);
            Ui.show(view, R.id.price, (item.product.price * item.quantity) + " ₽");
            Ui.show(view, R.id.quantity, String.valueOf(item.quantity));
            view.findViewById(R.id.minus).setOnClickListener(v -> model.change(item.product.id, -1));
            view.findViewById(R.id.plus).setOnClickListener(v -> model.change(item.product.id, 1));
        });

        RecyclerView list = findViewById(R.id.list);
        list.setLayoutManager(new LinearLayoutManager(this));
        list.setAdapter(cartAdapter);

        TextView total = findViewById(R.id.total);
        View order = findViewById(R.id.orderButton);
        model.getItems().observe(this, items -> {
            cartAdapter.submit(items);
            if (items == null || items.isEmpty()) {
                total.setText("Корзина пуста");
                order.setEnabled(false);
            } else {
                total.setText("Итого: " + Catalog.total(items) + " ₽");
                order.setEnabled(true);
            }
        });
        order.setOnClickListener(v -> confirm());
    }

    @Override
    protected void onResume() {
        super.onResume();
        model.refresh();
    }

    private void confirm() {
        if (model.isGuest()) {
            Ui.toast(this, "Войдите, чтобы оформить заказ");
            startActivity(new Intent(this, LoginActivity.class));
            return;
        }
        new MaterialAlertDialogBuilder(this)
                .setTitle("Оформить заказ?")
                .setMessage("Оплата при получении")
                .setNegativeButton("Отмена", null)
                .setPositiveButton("Заказать", (d, w) -> {
                    if (Build.VERSION.SDK_INT >= 33 &&
                            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                                    != PackageManager.PERMISSION_GRANTED) {
                        permission.launch(Manifest.permission.POST_NOTIFICATIONS);
                    } else {
                        placeOrder();
                    }
                }).show();
    }

    private void placeOrder() {
        if (model.checkout()) {
            OrderReadyReceiver.schedule(this);
            Ui.toast(this, "Заказ принят!");
            finish();
        }
    }
}
