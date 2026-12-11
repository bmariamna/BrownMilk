package com.example.brownmilk.ui;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.brownmilk.R;
import com.example.brownmilk.domain.Validator;

public class RegisterActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);
        Ui.setupBack(this);

        findViewById(R.id.saveButton).setOnClickListener(v -> {
            String name = Ui.input(this, R.id.name);
            String email = Ui.input(this, R.id.email);
            String password = Ui.input(this, R.id.password);
            String secret = Ui.input(this, R.id.secret);
            if (name.isEmpty() || secret.isEmpty()) {
                Ui.toast(this, "Заполните все поля");
            } else if (!Validator.isEmail(email)) {
                Ui.toast(this, "Некорректная почта");
            } else if (!Validator.isPassword(password)) {
                Ui.toast(this, "Пароль: минимум 6 символов");
            } else if (Ui.repo(this).register(name, email, password, secret)) {
                Ui.openMain(this);
            } else {
                Ui.toast(this, "Такая почта уже зарегистрирована");
            }
        });
    }
}
