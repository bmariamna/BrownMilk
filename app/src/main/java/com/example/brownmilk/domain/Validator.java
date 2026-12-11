package com.example.brownmilk.domain;

import java.util.regex.Pattern;

public final class Validator {
    private static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");

    private Validator() {}

    public static boolean isEmail(String value) {
        return value != null && EMAIL.matcher(value).matches();
    }

    public static boolean isPassword(String value) {
        return value != null && value.length() >= 6;
    }

    public static Integer price(String value) {
        try {
            int p = Integer.parseInt(value.trim());
            if (p >= 1 && p <= 100000) return p;
        } catch (Exception ignored) {}
        return null;
    }
}
