package com.example.brownmilk.ui;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.brownmilk.R;
import com.example.brownmilk.domain.Validator;

public class ResetActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reset);
        Ui.setupBack(this);

        findViewById(R.id.saveButton).setOnClickListener(v -> {
            String password = Ui.input(this, R.id.password);
            if (!Validator.isPassword(password)) {
                Ui.toast(this, "Пароль: минимум 6 символов");
            } else if (Ui.repo(this).resetPassword(
                    Ui.input(this, R.id.email),
                    Ui.input(this, R.id.secret),
                    password)) {
                Ui.toast(this, "Пароль изменён");
                finish();
            } else {
                Ui.toast(this, "Почта или секретное слово не совпадают");
            }
        });
    }
}
