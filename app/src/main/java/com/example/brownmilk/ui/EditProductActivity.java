package com.example.brownmilk.ui;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;

import androidx.appcompat.app.AppCompatActivity;

import com.example.brownmilk.R;
import com.example.brownmilk.domain.Catalog;
import com.example.brownmilk.domain.Product;
import com.example.brownmilk.domain.User;
import com.example.brownmilk.domain.Validator;

/** Добавление и редактирование товара (только администратор) */
public class EditProductActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        User user = Ui.repo(this).currentUser();
        if (user == null || !user.isAdmin()) {
            finish();
            return;
        }
        setContentView(R.layout.activity_edit);
        Ui.setupBack(this);

        long id = getIntent().getLongExtra("id", 0);
        Spinner spinner = findViewById(R.id.category);
        spinner.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, Catalog.CATEGORIES));

        if (savedInstanceState == null) {
            Product existing = Ui.repo(this).product(id);
            if (existing != null) {
                ((EditText) findViewById(R.id.name)).setText(existing.name);
                ((EditText) findViewById(R.id.description)).setText(existing.description);
                ((EditText) findViewById(R.id.price)).setText(String.valueOf(existing.price));
                for (int i = 0; i < Catalog.CATEGORIES.length; i++) {
                    if (Catalog.CATEGORIES[i].equals(existing.category)) {
                        spinner.setSelection(i);
                        break;
                    }
                }
            }
        }

        findViewById(R.id.saveButton).setOnClickListener(v -> {
            String name = Ui.input(this, R.id.name);
            Integer price = Validator.price(Ui.input(this, R.id.price));
            if (name.isEmpty() || price == null) {
                Ui.toast(this, "Укажите название и цену");
            } else {
                Ui.repo(this).saveProduct(new Product(
                        id, name, Ui.input(this, R.id.description),
                        (String) spinner.getSelectedItem(), price));
                finish();
            }
        });
    }
}
