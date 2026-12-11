package com.example.brownmilk.domain;

public class Order {
    public final long id;
    public final String date;
    public final int total;

    public Order(long id, String date, int total) {
        this.id = id;
        this.date = date;
        this.total = total;
    }
}
