package com.example.brownmilk.ui;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.brownmilk.BrownMilkApp;
import com.example.brownmilk.data.Repository;
import com.example.brownmilk.domain.CartItem;

import java.util.List;

public class CartViewModel extends AndroidViewModel {
    private final Repository repo;
    private final MutableLiveData<List<CartItem>> items = new MutableLiveData<>();

    public CartViewModel(@NonNull Application app) {
        super(app);
        repo = ((BrownMilkApp) app).getRepo();
    }

    public LiveData<List<CartItem>> getItems() { return items; }

    public boolean isGuest() {
        return repo.currentUser() == null;
    }

    public void refresh() {
        items.setValue(repo.cart());
    }

    public void change(long id, int delta) {
        repo.changeQuantity(id, delta);
        refresh();
    }

    public boolean checkout() {
        boolean ok = repo.checkout();
        refresh();
        return ok;
    }
}
