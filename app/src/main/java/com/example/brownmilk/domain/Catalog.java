package com.example.brownmilk.domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public final class Catalog {
    public static final String[] CATEGORIES = {"Кофе", "Матча", "Чай", "Десерты"};

    private Catalog() {}

    public static List<Product> filter(List<Product> items, String query, String category, SortOrder sort) {
        String q = query == null ? "" : query.trim().toLowerCase();
        List<Product> found = new ArrayList<>();
        for (Product p : items) {
            boolean catOk = category == null || category.equals(p.category);
            boolean nameOk = q.isEmpty() || p.name.toLowerCase().contains(q);
            if (catOk && nameOk) found.add(p);
        }
        switch (sort) {
            case CHEAP:
                Collections.sort(found, Comparator.comparingInt(p -> p.price));
                break;
            case EXPENSIVE:
                Collections.sort(found, (a, b) -> Integer.compare(b.price, a.price));
                break;
            case NAME:
                Collections.sort(found, Comparator.comparing(p -> p.name));
                break;
            default:
                break;
        }
        return found;
    }

    public static int total(List<CartItem> items) {
        int sum = 0;
        for (CartItem item : items) {
            sum += item.product.price * item.quantity;
        }
        return sum;
    }
}
