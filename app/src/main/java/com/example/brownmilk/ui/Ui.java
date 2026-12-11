package com.example.brownmilk.ui;

import android.app.Activity;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.LayoutRes;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;

import com.example.brownmilk.BrownMilkApp;
import com.example.brownmilk.R;
import com.example.brownmilk.data.Repository;
import com.example.brownmilk.data.Session;
import com.google.android.material.appbar.MaterialToolbar;

import java.util.ArrayList;
import java.util.List;

public final class Ui {
    private Ui() {}

    public static Repository repo(Activity activity) {
        return ((BrownMilkApp) activity.getApplication()).getRepo();
    }

    public static Session session(Activity activity) {
        return ((BrownMilkApp) activity.getApplication()).getSession();
    }

    public static void toast(Activity activity, String message) {
        Toast.makeText(activity, message, Toast.LENGTH_SHORT).show();
    }

    public static String input(Activity activity, int id) {
        return ((EditText) activity.findViewById(id)).getText().toString().trim();
    }

    public static void setupBack(AppCompatActivity activity) {
        MaterialToolbar toolbar = activity.findViewById(R.id.toolbar);
        if (toolbar != null) {
            toolbar.setNavigationOnClickListener(v -> activity.finish());
        }
    }

    public static void openMain(Activity activity) {
        activity.startActivity(new Intent(activity, MainActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
    }

    public static void show(View root, int id, String value) {
        ((TextView) root.findViewById(id)).setText(value);
    }

    public static class SimpleAdapter<T> extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
        private final int layout;
        private final Binder<T> binder;
        private List<T> items = new ArrayList<>();

        public interface Binder<T> {
            void bind(View view, T item);
        }

        public SimpleAdapter(@LayoutRes int layout, Binder<T> binder) {
            this.layout = layout;
            this.binder = binder;
        }

        public void submit(List<T> list) {
            items = list != null ? list : new ArrayList<>();
            notifyDataSetChanged();
        }

        public void refresh() {
            notifyDataSetChanged();
        }

        @Override
        public int getItemCount() {
            return items.size();
        }

        @NonNull
        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(layout, parent, false);
            return new RecyclerView.ViewHolder(view) {};
        }

        @Override
        public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
            binder.bind(holder.itemView, items.get(position));
        }
    }
}
