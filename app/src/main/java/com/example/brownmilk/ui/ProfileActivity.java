package com.example.brownmilk.ui;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.brownmilk.R;
import com.example.brownmilk.domain.Order;
import com.example.brownmilk.domain.User;
import com.google.android.material.materialswitch.MaterialSwitch;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.List;

public class ProfileActivity extends AppCompatActivity {
    private final ActivityResultLauncher<String> gallery =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri == null) return;
                try (InputStream in = getContentResolver().openInputStream(uri)) {
                    BitmapFactory.Options opts = new BitmapFactory.Options();
                    opts.inSampleSize = 4;
                    Bitmap bitmap = BitmapFactory.decodeStream(in, null, opts);
                    if (bitmap != null) saveAvatar(bitmap);
                } catch (Exception ignored) {}
            });

    private final ActivityResultLauncher<Void> camera =
            registerForActivityResult(new ActivityResultContracts.TakePicturePreview(), bitmap -> {
                if (bitmap != null) saveAvatar(bitmap);
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);
        Ui.setupBack(this);

        User user = Ui.repo(this).currentUser();
        ((TextView) findViewById(R.id.name)).setText(user != null ? user.name : "Гость");
        ((TextView) findViewById(R.id.email)).setText(user != null ? user.email : "Войдите, чтобы заказывать");
        findViewById(R.id.photoButtons).setVisibility(user == null ? View.GONE : View.VISIBLE);
        showAvatar(user != null ? user.avatar : null);

        findViewById(R.id.galleryButton).setOnClickListener(v -> gallery.launch("image/*"));
        findViewById(R.id.cameraButton).setOnClickListener(v -> {
            try {
                camera.launch(null);
            } catch (ActivityNotFoundException e) {
                Ui.toast(this, "Камера недоступна");
            }
        });

        MaterialSwitch darkSwitch = findViewById(R.id.darkSwitch);
        darkSwitch.setChecked(Ui.session(this).isDarkTheme());
        darkSwitch.setOnCheckedChangeListener((button, checked) -> {
            Ui.session(this).setDarkTheme(checked);
            AppCompatDelegate.setDefaultNightMode(
                    checked ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);
        });

        List<Order> orders = Ui.repo(this).orders();
        Ui.SimpleAdapter<Order> orderAdapter = new Ui.SimpleAdapter<>(R.layout.item_order, (view, order) -> {
            Ui.show(view, R.id.name, "Заказ №" + order.id + " — " + order.total + " ₽");
            Ui.show(view, R.id.date, order.date);
            view.setOnClickListener(v ->
                    startActivity(new Intent(this, OrderActivity.class).putExtra("id", order.id)));
        });
        orderAdapter.submit(orders);
        RecyclerView list = findViewById(R.id.list);
        list.setLayoutManager(new LinearLayoutManager(this));
        list.setAdapter(orderAdapter);
        if (orders.isEmpty()) {
            ((TextView) findViewById(R.id.ordersTitle)).setText("Заказов пока нет");
        }

        Button logout = findViewById(R.id.logoutButton);
        logout.setText(user == null ? "Войти" : "Выйти");
        logout.setOnClickListener(v -> {
            Ui.session(this).setUserId(-1);
            startActivity(new Intent(this, LoginActivity.class)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
        });
    }

    private void saveAvatar(Bitmap bitmap) {
        File file = new File(getFilesDir(), "avatar_" + Ui.session(this).getUserId() + ".jpg");
        try (FileOutputStream out = new FileOutputStream(file)) {
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out);
            Ui.repo(this).setAvatar(file.getAbsolutePath());
            showAvatar(file.getAbsolutePath());
        } catch (Exception ignored) {}
    }

    private void showAvatar(String path) {
        ImageView image = findViewById(R.id.avatar);
        Bitmap bitmap = path != null ? BitmapFactory.decodeFile(path) : null;
        if (bitmap != null) image.setImageBitmap(bitmap);
        else image.setImageResource(R.drawable.ic_logo);
    }
}
