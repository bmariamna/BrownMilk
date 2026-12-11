package com.example.brownmilk.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;

import com.example.brownmilk.BrownMilkApp;
import com.example.brownmilk.R;
import com.example.brownmilk.domain.Product;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

public class ProductSheet extends BottomSheetDialogFragment {
    private MainViewModel model;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.sheet_product, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        model = new ViewModelProvider(requireActivity()).get(MainViewModel.class);
        Product product = ((BrownMilkApp) requireActivity().getApplication())
                .getRepo().product(requireArguments().getLong("id"));
        if (product == null) {
            dismiss();
            return;
        }
        ((ImageView) view.findViewById(R.id.image)).setImageResource(product.getImageRes());
        Ui.show(view, R.id.name, product.name);
        Ui.show(view, R.id.description, product.description);
        Ui.show(view, R.id.price, product.price + " ₽");
        view.findViewById(R.id.addToCart).setOnClickListener(v -> {
            model.addToCart(product.id);
            Toast.makeText(requireContext(), "Добавлено в корзину", Toast.LENGTH_SHORT).show();
            dismiss();
        });
    }

    public static ProductSheet create(long id) {
        ProductSheet sheet = new ProductSheet();
        Bundle args = new Bundle();
        args.putLong("id", id);
        sheet.setArguments(args);
        return sheet;
    }
}
