package com.example.brownmilk.domain;

import com.example.brownmilk.R;

public class Product {
    public final long id;
    public final String name;
    public final String description;
    public final String category;
    public final int price;

    public Product(long id, String name, String description, String category, int price) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.category = category;
        this.price = price;
    }

    public int getImageRes() {
        if (name == null) return R.drawable.matcha;
        switch (name) {
            case "Капучино": return R.drawable.capuchino;
            case "Латте": return R.drawable.latte;
            case "Эспрессо": return R.drawable.espresso;
            case "Американо": return R.drawable.americano;
            case "Айс матча": return R.drawable.iced_matcha;
            case "Матча латте": return R.drawable.matcha_latte;
            case "Матча тоник": return R.drawable.matcha_bumble;
            case "Шот матчи": return R.drawable.matcha;
            case "Зелёный чай": return R.drawable.green_tea;
            case "Чёрный чай": return R.drawable.black_tea;
            case "Травяной чай": return R.drawable.grass_tea;
            case "Облепиховый чай": return R.drawable.oblepihovyi;
            case "Орешки": return R.drawable.nuts;
            case "Чизкейк": return R.drawable.cheascacke;
            case "Кекс": return R.drawable.cack;
            case "Мадлен": return R.drawable.madlen;
            default:
                if ("Кофе".equals(category)) return R.drawable.capuchino;
                if ("Матча".equals(category)) return R.drawable.matcha;
                if ("Чай".equals(category)) return R.drawable.green_tea;
                return R.drawable.cheascacke;
        }
    }
}
