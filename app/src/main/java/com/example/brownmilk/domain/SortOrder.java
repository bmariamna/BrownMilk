package com.example.brownmilk.domain;

public enum SortOrder {
    DEFAULT("По умолчанию"),
    CHEAP("Сначала дешёвые"),
    EXPENSIVE("Сначала дорогие"),
    NAME("По названию");

    public final String title;

    SortOrder(String title) {
        this.title = title;
    }
}
