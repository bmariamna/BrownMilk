package com.example.brownmilk.data;

import android.content.Context;
import android.content.SharedPreferences;

public class Session {
    private final SharedPreferences prefs;

    public Session(Context context) {
        prefs = context.getSharedPreferences("session", Context.MODE_PRIVATE);
    }

    /** -1: ещё не входил, 0: гость, больше 0: пользователь */
    public long getUserId() {
        return prefs.getLong("userId", -1);
    }

    public void setUserId(long value) {
        prefs.edit().putLong("userId", value).apply();
    }

    public boolean isDarkTheme() {
        return prefs.getBoolean("dark", false);
    }

    public void setDarkTheme(boolean value) {
        prefs.edit().putBoolean("dark", value).apply();
    }

    public String getTemperature() {
        return prefs.getString("temperature", null);
    }

    public void setTemperature(String value) {
        prefs.edit().putString("temperature", value).apply();
    }
}
