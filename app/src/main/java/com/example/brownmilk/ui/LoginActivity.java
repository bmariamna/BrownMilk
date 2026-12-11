package com.example.brownmilk.ui;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.brownmilk.R;

public class LoginActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        findViewById(R.id.loginButton).setOnClickListener(v -> {
            if (Ui.repo(this).login(Ui.input(this, R.id.email), Ui.input(this, R.id.password))) {
                Ui.openMain(this);
            } else {
                Ui.toast(this, "Неверная почта или пароль");
            }
        });
        findViewById(R.id.registerButton).setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));
        findViewById(R.id.forgotButton).setOnClickListener(v ->
                startActivity(new Intent(this, ResetActivity.class)));
        findViewById(R.id.guestButton).setOnClickListener(v -> {
            Ui.session(this).setUserId(0);
            Ui.openMain(this);
        });
    }
}
