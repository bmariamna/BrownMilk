package com.example.brownmilk.domain;

public class User {
    public final long id;
    public final String name;
    public final String email;
    public final String role;
    public final String avatar;

    public User(long id, String name, String email, String role, String avatar) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.role = role;
        this.avatar = avatar;
    }

    public boolean isAdmin() {
        return "admin".equals(role);
    }
}
