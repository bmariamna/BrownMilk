package com.example.brownmilk.data;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.brownmilk.domain.CartItem;
import com.example.brownmilk.domain.Catalog;
import com.example.brownmilk.domain.Order;
import com.example.brownmilk.domain.Passwords;
import com.example.brownmilk.domain.Product;
import com.example.brownmilk.domain.User;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public class Repository {
    private final DbHelper helper;
    private final Session session;

    public Repository(DbHelper helper, Session session) {
        this.helper = helper;
        this.session = session;
    }

    private SQLiteDatabase db() {
        return helper.getWritableDatabase();
    }

    private Product toProduct(Cursor c) {
        return new Product(c.getLong(0), c.getString(1), c.getString(2), c.getString(3), c.getInt(4));
    }

    private List<Product> queryProducts(String sql, String... args) {
        List<Product> result = new ArrayList<>();
        Cursor c = db().rawQuery(sql, args);
        try {
            while (c.moveToNext()) result.add(toProduct(c));
        } finally {
            c.close();
        }
        return result;
    }

    public List<Product> products() {
        return queryProducts("SELECT id,name,description,category,price FROM products ORDER BY id");
    }

    public Product product(long id) {
        List<Product> list = queryProducts(
                "SELECT id,name,description,category,price FROM products WHERE id=?",
                String.valueOf(id));
        return list.isEmpty() ? null : list.get(0);
    }

    public void saveProduct(Product p) {
        ContentValues values = new ContentValues();
        values.put("name", p.name);
        values.put("description", p.description);
        values.put("category", p.category);
        values.put("price", p.price);
        if (p.id == 0L) {
            db().insert("products", null, values);
        } else {
            db().update("products", values, "id=?", new String[]{String.valueOf(p.id)});
        }
    }

    public void deleteProduct(long id) {
        db().delete("cart", "product_id=?", new String[]{String.valueOf(id)});
        db().delete("products", "id=?", new String[]{String.valueOf(id)});
    }

    public User currentUser() {
        Cursor c = db().rawQuery(
                "SELECT id,name,email,role,avatar FROM users WHERE id=?",
                new String[]{String.valueOf(session.getUserId())});
        try {
            if (!c.moveToFirst()) return null;
            return new User(c.getLong(0), c.getString(1), c.getString(2), c.getString(3), c.getString(4));
        } finally {
            c.close();
        }
    }

    public boolean register(String name, String email, String password, String secret) {
        String salt = UUID.randomUUID().toString();
        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("email", email.toLowerCase(Locale.ROOT));
        values.put("hash", Passwords.hash(password, salt));
        values.put("salt", salt);
        values.put("secret", secret.toLowerCase(Locale.ROOT));
        values.put("role", "client");
        long id = db().insert("users", null, values);
        if (id == -1L) return false;
        signIn(id);
        return true;
    }

    public boolean login(String email, String password) {
        Cursor c = db().rawQuery(
                "SELECT id,hash,salt FROM users WHERE email=?",
                new String[]{email.toLowerCase(Locale.ROOT)});
        try {
            if (!c.moveToFirst()) return false;
            long id = c.getLong(0);
            String hash = c.getString(1);
            String salt = c.getString(2);
            if (!Passwords.hash(password, salt).equals(hash)) return false;
            signIn(id);
            return true;
        } finally {
            c.close();
        }
    }

    public boolean resetPassword(String email, String secret, String password) {
        String salt = UUID.randomUUID().toString();
        ContentValues values = new ContentValues();
        values.put("hash", Passwords.hash(password, salt));
        values.put("salt", salt);
        int updated = db().update("users", values, "email=? AND secret=?",
                new String[]{email.toLowerCase(Locale.ROOT), secret.toLowerCase(Locale.ROOT)});
        return updated > 0;
    }

    private void signIn(long id) {
        for (CartItem item : cartOf(0)) {
            change(id, item.product.id, item.quantity);
        }
        db().delete("cart", "user_id=0", null);
        session.setUserId(id);
    }

    public void setAvatar(String path) {
        ContentValues values = new ContentValues();
        values.put("avatar", path);
        db().update("users", values, "id=?", new String[]{String.valueOf(session.getUserId())});
    }

    private long owner() {
        return Math.max(session.getUserId(), 0);
    }

    public List<CartItem> cart() {
        return cartOf(owner());
    }

    private List<CartItem> cartOf(long userId) {
        List<CartItem> result = new ArrayList<>();
        Cursor c = db().rawQuery(
                "SELECT p.id,p.name,p.description,p.category,p.price,c.quantity FROM cart c " +
                "JOIN products p ON p.id=c.product_id WHERE c.user_id=?",
                new String[]{String.valueOf(userId)});
        try {
            while (c.moveToNext()) {
                result.add(new CartItem(toProduct(c), c.getInt(5)));
            }
        } finally {
            c.close();
        }
        return result;
    }

    public void changeQuantity(long productId, int delta) {
        change(owner(), productId, delta);
    }

    private void change(long userId, long productId, int delta) {
        int current = 0;
        Cursor c = db().rawQuery(
                "SELECT quantity FROM cart WHERE user_id=? AND product_id=?",
                new String[]{String.valueOf(userId), String.valueOf(productId)});
        try {
            if (c.moveToFirst()) current = c.getInt(0);
        } finally {
            c.close();
        }
        int next = current + delta;
        if (next <= 0) {
            db().delete("cart", "user_id=? AND product_id=?",
                    new String[]{String.valueOf(userId), String.valueOf(productId)});
        } else {
            ContentValues values = new ContentValues();
            values.put("user_id", userId);
            values.put("product_id", productId);
            values.put("quantity", next);
            db().replace("cart", null, values);
        }
    }

    public boolean checkout() {
        List<CartItem> items = cart();
        if (owner() == 0L || items.isEmpty()) return false;
        SQLiteDatabase db = db();
        db.beginTransaction();
        try {
            ContentValues order = new ContentValues();
            order.put("user_id", owner());
            order.put("date", new SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(new Date()));
            order.put("total", Catalog.total(items));
            long orderId = db.insertOrThrow("orders", null, order);
            for (CartItem item : items) {
                ContentValues line = new ContentValues();
                line.put("order_id", orderId);
                line.put("name", item.product.name);
                line.put("price", item.product.price);
                line.put("quantity", item.quantity);
                db.insertOrThrow("order_items", null, line);
            }
            db.delete("cart", "user_id=?", new String[]{String.valueOf(owner())});
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
        return true;
    }

    public List<Order> orders() {
        List<Order> result = new ArrayList<>();
        Cursor c = db().rawQuery(
                "SELECT id,date,total FROM orders WHERE user_id=? ORDER BY id DESC",
                new String[]{String.valueOf(owner())});
        try {
            while (c.moveToNext()) {
                result.add(new Order(c.getLong(0), c.getString(1), c.getInt(2)));
            }
        } finally {
            c.close();
        }
        return result;
    }

    public List<String> orderLines(long orderId) {
        List<String> result = new ArrayList<>();
        Cursor c = db().rawQuery(
                "SELECT name,price,quantity FROM order_items WHERE order_id=?",
                new String[]{String.valueOf(orderId)});
        try {
            while (c.moveToNext()) {
                String name = c.getString(0);
                int price = c.getInt(1);
                int qty = c.getInt(2);
                result.add(name + " × " + qty + " — " + (price * qty) + " ₽");
            }
        } finally {
            c.close();
        }
        return result;
    }
}
