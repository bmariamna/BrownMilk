package com.example.brownmilk.ui;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.brownmilk.BrownMilkApp;
import com.example.brownmilk.data.Repository;
import com.example.brownmilk.data.Session;
import com.example.brownmilk.data.WeatherApi;
import com.example.brownmilk.domain.CartItem;
import com.example.brownmilk.domain.Catalog;
import com.example.brownmilk.domain.Product;
import com.example.brownmilk.domain.SortOrder;
import com.example.brownmilk.domain.User;

import java.util.List;
import java.util.Locale;
import java.util.concurrent.Executors;

public class MainViewModel extends AndroidViewModel {
    private final Repository repo;
    private final Session session;

    private final MutableLiveData<List<Product>> products = new MutableLiveData<>();
    private final MutableLiveData<Integer> cartCount = new MutableLiveData<>(0);
    private final MutableLiveData<String> weather = new MutableLiveData<>();

    private String query = "";
    private String category = "Кофе";
    private SortOrder sort = SortOrder.DEFAULT;

    public MainViewModel(@NonNull Application app) {
        super(app);
        BrownMilkApp coffee = (BrownMilkApp) app;
        repo = coffee.getRepo();
        session = coffee.getSession();
    }

    public LiveData<List<Product>> getProducts() { return products; }
    public LiveData<Integer> getCartCount() { return cartCount; }
    public LiveData<String> getWeather() { return weather; }

    public String getQuery() { return query; }
    public void setQuery(String value) { query = value; refresh(); }

    public String getCategory() { return category; }
    public void setCategory(String value) { category = value; refresh(); }

    public SortOrder getSort() { return sort; }
    public void setSort(SortOrder value) { sort = value; refresh(); }

    public boolean isAdmin() {
        User u = repo.currentUser();
        return u != null && u.isAdmin();
    }

    public void refresh() {
        String cat = query.trim().isEmpty() ? category : null;
        products.setValue(Catalog.filter(repo.products(), query, cat, sort));
        int count = 0;
        for (CartItem item : repo.cart()) count += item.quantity;
        cartCount.setValue(count);
    }

    public void addToCart(long id) {
        repo.changeQuantity(id, 1);
        refresh();
    }

    public void delete(long id) {
        repo.deleteProduct(id);
        refresh();
    }

    public void loadWeather() {
        String cached = session.getTemperature();
        if (cached != null) {
            try {
                weather.setValue(hint(Double.parseDouble(cached)));
            } catch (Exception ignored) {}
        }
        Executors.newSingleThreadExecutor().execute(() -> {
            Double t = WeatherApi.temperature();
            if (t == null) return;
            session.setTemperature(String.valueOf(t));
            weather.postValue(hint(t));
        });
    }

    private String hint(double t) {
        String advice = t < 10 ? "согрейтесь горячим напитком" : "самое время для матчи";
        return String.format(Locale.getDefault(), "В Москве %.0f°C — %s", t, advice);
    }
}
