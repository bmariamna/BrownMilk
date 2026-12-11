package com.example.brownmilk.ui;

import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.SystemClock;

import com.example.brownmilk.R;

/** Локальное напоминание о готовности заказа */
public class OrderReadyReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        NotificationManager manager = context.getSystemService(NotificationManager.class);
        manager.createNotificationChannel(
                new NotificationChannel("orders", "Заказы", NotificationManager.IMPORTANCE_DEFAULT));
        Notification notification = new Notification.Builder(context, "orders")
                .setSmallIcon(R.drawable.ic_logo)
                .setContentTitle("Заказ готов")
                .setContentText("Можно забирать на стойке")
                .setAutoCancel(true)
                .build();
        manager.notify(1, notification);
    }

    public static void schedule(Context context) {
        PendingIntent pending = PendingIntent.getBroadcast(
                context, 0,
                new Intent(context, OrderReadyReceiver.class),
                PendingIntent.FLAG_IMMUTABLE);
        context.getSystemService(AlarmManager.class)
                .set(AlarmManager.ELAPSED_REALTIME_WAKEUP,
                        SystemClock.elapsedRealtime() + 15_000, pending);
    }
}
