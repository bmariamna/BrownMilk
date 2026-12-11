package com.example.brownmilk.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.brownmilk.R;
import com.example.brownmilk.domain.Order;

import java.util.List;

public class OrderActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order);
        Ui.setupBack(this);

        long id = getIntent().getLongExtra("id", 0);
        Order order = null;
        for (Order o : Ui.repo(this).orders()) {
            if (o.id == id) {
                order = o;
                break;
            }
        }
        if (order == null) {
            finish();
            return;
        }

        List<String> lines = Ui.repo(this).orderLines(id);
        StringBuilder receipt = new StringBuilder();
        receipt.append("Заказ №").append(order.id).append(" от ").append(order.date).append("\n\n");
        for (String line : lines) receipt.append(line).append("\n");
        receipt.append("\nИтого: ").append(order.total).append(" ₽");

        ((TextView) findViewById(R.id.receipt)).setText(receipt.toString());
        findViewById(R.id.shareButton).setOnClickListener(v -> {
            Intent send = new Intent(Intent.ACTION_SEND)
                    .setType("text/plain")
                    .putExtra(Intent.EXTRA_TEXT, receipt.toString());
            startActivity(Intent.createChooser(send, "Экспорт чека"));
        });
    }
}
