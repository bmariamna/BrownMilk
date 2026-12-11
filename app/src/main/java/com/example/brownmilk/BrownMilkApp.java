package com.example.brownmilk;

import android.app.Application;

import androidx.appcompat.app.AppCompatDelegate;

import com.example.brownmilk.data.DbHelper;
import com.example.brownmilk.data.Repository;
import com.example.brownmilk.data.Session;

public class BrownMilkApp extends Application {
    private Session session;
    private Repository repo;

    @Override
    public void onCreate() {
        super.onCreate();
        session = new Session(this);
        repo = new Repository(new DbHelper(this), session);
        AppCompatDelegate.setDefaultNightMode(
                session.isDarkTheme()
                        ? AppCompatDelegate.MODE_NIGHT_YES
                        : AppCompatDelegate.MODE_NIGHT_NO
        );
    }

    public Session getSession() {
        return session;
    }

    public Repository getRepo() {
        return repo;
    }
}
