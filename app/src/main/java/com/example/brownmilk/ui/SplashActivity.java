package com.example.brownmilk.ui;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import com.example.brownmilk.R;

public class SplashActivity extends AppCompatActivity {
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable next = () -> {
        if (Ui.session(this).getUserId() == -1L) {
            startActivity(new Intent(this, LoginActivity.class));
        } else {
            Ui.openMain(this);
        }
        finish();
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);
    }

    @Override
    protected void onStart() {
        super.onStart();
        handler.postDelayed(next, 1800);
    }

    @Override
    protected void onStop() {
        handler.removeCallbacks(next);
        super.onStop();
    }
}
