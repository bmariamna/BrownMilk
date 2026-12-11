package com.example.brownmilk.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.brownmilk.domain.Passwords;

import java.util.UUID;

public class DbHelper extends SQLiteOpenHelper {

    public DbHelper(Context context) {
        super(context, "coffee.db", null, 4);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(
                "CREATE TABLE users(id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, " +
                "email TEXT NOT NULL UNIQUE, hash TEXT NOT NULL, salt TEXT NOT NULL, " +
                "secret TEXT NOT NULL, role TEXT NOT NULL, avatar TEXT)"
        );
        db.execSQL(
                "CREATE TABLE products(id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, " +
                "description TEXT NOT NULL, category TEXT NOT NULL, price INTEGER NOT NULL)"
        );
        db.execSQL(
                "CREATE TABLE cart(user_id INTEGER, product_id INTEGER, quantity INTEGER NOT NULL, " +
                "PRIMARY KEY(user_id, product_id))"
        );
        db.execSQL(
                "CREATE TABLE orders(id INTEGER PRIMARY KEY AUTOINCREMENT, user_id INTEGER NOT NULL, " +
                "date TEXT NOT NULL, total INTEGER NOT NULL)"
        );
        db.execSQL(
                "CREATE TABLE order_items(id INTEGER PRIMARY KEY AUTOINCREMENT, order_id INTEGER NOT NULL, " +
                "name TEXT NOT NULL, price INTEGER NOT NULL, quantity INTEGER NOT NULL)"
        );
        seed(db);
    }

    private void seed(SQLiteDatabase db) {
        seedProducts(db);
        String salt = UUID.randomUUID().toString();
        ContentValues admin = new ContentValues();
        admin.put("name", "Администратор");
        admin.put("email", "admin@coffee.ru");
        admin.put("hash", Passwords.hash("admin123", salt));
        admin.put("salt", salt);
        admin.put("secret", "зерно");
        admin.put("role", "admin");
        db.insert("users", null, admin);
    }

    private void seedProducts(SQLiteDatabase db) {
        product(db, "Капучино", "Эспрессо с нежной молочной пенкой. 350 мл.", "Кофе", 285);
        product(db, "Латте", "Мягкий кофе с большим количеством молока. 350 мл.", "Кофе", 285);
        product(db, "Эспрессо", "Насыщенный крепкий кофе. 40 мл.", "Кофе", 150);
        product(db, "Американо", "Эспрессо с горячей водой, чистый и мягкий вкус. 350 мл.", "Кофе", 200);

        product(db, "Айс матча", "Охлаждённая японская матча со льдом. 400 мл.", "Матча", 310);
        product(db, "Матча латте", "Японский зелёный чай матча на молоке. 350 мл.", "Матча", 320);
        product(db, "Матча тоник", "Матча с тоником и льдом: свежая и слегка горчинкой. 400 мл.", "Матча", 340);
        product(db, "Шот матчи", "Концентрированная порция матчи без молока. 60 мл.", "Матча", 180);

        product(db, "Зелёный чай", "Классический зелёный чай, лёгкий и свежий. 400 мл.", "Чай", 220);
        product(db, "Чёрный чай", "Крепкий чёрный чай с насыщенным вкусом. 400 мл.", "Чай", 220);
        product(db, "Травяной чай", "Согревающий сбор из мяты, мелиссы и ромашки. 400 мл.", "Чай", 230);
        product(db, "Облепиховый чай", "Горячий чай с облепихой, апельсином и мёдом. 400 мл.", "Чай", 250);

        product(db, "Орешки", "Десерт из песочного теста с вареной карамелью. 3 шт.", "Десерты", 190);
        product(db, "Чизкейк", "Сливочный чизкейк с мягкой сердцевиной. 120 г.", "Десерты", 290);
        product(db, "Кекс", "Мягкий кекс на сливочном масле. 80 г.", "Десерты", 210);
        product(db, "Мадлен", "Миндальное французское пирожное с кремом. 1 шт.", "Десерты", 120);
    }

    private void product(SQLiteDatabase db, String name, String text, String category, int price) {
        ContentValues v = new ContentValues();
        v.put("name", name);
        v.put("description", text);
        v.put("category", category);
        v.put("price", price);
        db.insert("products", null, v);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DELETE FROM cart");
        db.execSQL("DELETE FROM products");
        seedProducts(db);
    }
}
