package com.example.brownmilk;

import com.example.brownmilk.domain.CartItem;
import com.example.brownmilk.domain.Catalog;
import com.example.brownmilk.domain.Passwords;
import com.example.brownmilk.domain.Product;
import com.example.brownmilk.domain.SortOrder;
import com.example.brownmilk.domain.Validator;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

public class LogicTest {
    @Test
    public void emailValidation() {
        assertTrue(Validator.isEmail("user@mail.ru"));
        assertFalse(Validator.isEmail("bad"));
        assertFalse(Validator.isEmail(""));
    }

    @Test
    public void passwordValidation() {
        assertTrue(Validator.isPassword("123456"));
        assertFalse(Validator.isPassword("123"));
    }

    @Test
    public void priceValidation() {
        assertEquals(Integer.valueOf(100), Validator.price("100"));
        assertEquals(null, Validator.price("0"));
        assertEquals(null, Validator.price("abc"));
    }

    @Test
    public void filterAndSort() {
        List<Product> items = Arrays.asList(
                new Product(1, "Латте", "", "Кофе", 300),
                new Product(2, "Эспрессо", "", "Кофе", 150),
                new Product(3, "Матча", "", "Матча", 320)
        );
        List<Product> coffee = Catalog.filter(items, "", "Кофе", SortOrder.CHEAP);
        assertEquals(2, coffee.size());
        assertEquals("Эспрессо", coffee.get(0).name);

        List<Product> search = Catalog.filter(items, "мат", null, SortOrder.DEFAULT);
        assertEquals(1, search.size());
    }

    @Test
    public void cartTotal() {
        Product p = new Product(1, "Латте", "", "Кофе", 200);
        int total = Catalog.total(Collections.singletonList(new CartItem(p, 3)));
        assertEquals(600, total);
    }

    @Test
    public void passwordHash() {
        String h1 = Passwords.hash("secret", "salt");
        String h2 = Passwords.hash("secret", "salt");
        String h3 = Passwords.hash("other", "salt");
        assertEquals(h1, h2);
        assertNotEquals(h1, h3);
    }
}
