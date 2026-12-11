package com.example.brownmilk.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.brownmilk.R;
import com.example.brownmilk.domain.Catalog;
import com.example.brownmilk.domain.Product;
import com.example.brownmilk.domain.SortOrder;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public class MainActivity extends AppCompatActivity {
    private MainViewModel model;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        model = new ViewModelProvider(this).get(MainViewModel.class);

        Ui.SimpleAdapter<Product> productAdapter = new Ui.SimpleAdapter<>(R.layout.item_product, (view, product) -> {
            ImageView image = view.findViewById(R.id.image);
            if (image != null) {
                image.setImageResource(product.getImageRes());
            }
            Ui.show(view, R.id.name, product.name);
            Ui.show(view, R.id.price, product.price + " ₽");
            view.setOnClickListener(v -> openProduct(product.id));
            view.setOnLongClickListener(v -> {
                boolean admin = model.isAdmin();
                if (admin) adminMenu(product);
                return admin;
            });
        });

        RecyclerView list = findViewById(R.id.list);
        list.setLayoutManager(new GridLayoutManager(this, getResources().getInteger(R.integer.columns)));
        list.setAdapter(productAdapter);

        findViewById(R.id.cartButton).setOnClickListener(v ->
                startActivity(new Intent(this, CartActivity.class)));
        findViewById(R.id.profileButton).setOnClickListener(v ->
                startActivity(new Intent(this, ProfileActivity.class)));
        findViewById(R.id.addButton).setOnClickListener(v ->
                startActivity(new Intent(this, EditProductActivity.class)));

        EditText search = findViewById(R.id.search);
        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                model.setQuery(s.toString());
            }
        });
        setupChips();

        MaterialButton sortButton = findViewById(R.id.sortButton);
        sortButton.setText(model.getSort().title);
        sortButton.setOnClickListener(v -> {
            SortOrder[] orders = SortOrder.values();
            String[] titles = new String[orders.length];
            for (int i = 0; i < orders.length; i++) titles[i] = orders[i].title;
            new MaterialAlertDialogBuilder(this)
                    .setTitle("Сортировка")
                    .setItems(titles, (dialog, which) -> {
                        model.setSort(orders[which]);
                        sortButton.setText(orders[which].title);
                    }).show();
        });

        TextView badge = findViewById(R.id.cartBadge);
        model.getProducts().observe(this, products -> {
            productAdapter.submit(products);
            findViewById(R.id.empty).setVisibility(
                    products == null || products.isEmpty() ? View.VISIBLE : View.GONE);
        });
        model.getCartCount().observe(this, count -> {
            int c = count != null ? count : 0;
            badge.setText(String.valueOf(c));
            badge.setVisibility(c > 0 ? View.VISIBLE : View.GONE);
        });
        model.getWeather().observe(this, text -> {
            TextView weather = findViewById(R.id.weather);
            if (weather != null && text != null) weather.setText(text);
        });
        model.loadWeather();
    }

    @Override
    protected void onResume() {
        super.onResume();
        findViewById(R.id.addButton).setVisibility(model.isAdmin() ? View.VISIBLE : View.GONE);
        model.refresh();
    }

    private void setupChips() {
        ChipGroup group = findViewById(R.id.chips);
        group.removeAllViews();
        for (String title : Catalog.CATEGORIES) {
            Chip chip = (Chip) getLayoutInflater().inflate(R.layout.item_chip, group, false);
            chip.setId(View.generateViewId());
            chip.setText(title);
            group.addView(chip);
            chip.setChecked(title.equals(model.getCategory()));
            chip.setOnClickListener(v -> model.setCategory(title));
        }
    }

    private void openProduct(long id) {
        if (getSupportFragmentManager().findFragmentByTag("product") == null) {
            ProductSheet.create(id).show(getSupportFragmentManager(), "product");
        }
    }

    private void adminMenu(Product product) {
        new MaterialAlertDialogBuilder(this)
                .setTitle(product.name)
                .setItems(new String[]{"Редактировать", "Удалить"}, (dialog, which) -> {
                    if (which == 0) {
                        startActivity(new Intent(this, EditProductActivity.class)
                                .putExtra("id", product.id));
                    } else {
                        model.delete(product.id);
                    }
                }).show();
    }
}
