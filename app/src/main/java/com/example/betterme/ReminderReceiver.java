
package com.example.betterme;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

public class ReminderReceiver extends BroadcastReceiver {

    private static final String CHANNEL_ID = "betterme_reminders";

    @Override
    public void onReceive(Context context, Intent intent) {
        android.util.Log.d("BetterMeReminder", "Receiver triggered!");

        int habitId = intent.getIntExtra("habit_id", 1);
        String habitName = intent.getStringExtra("habit_name");

        if (habitName == null || habitName.trim().isEmpty()) {
            habitName = "Your daily habit";
        }

        createNotificationChannel(context);

        NotificationCompat.Builder builder =
                new NotificationCompat.Builder(context, CHANNEL_ID)
                        .setSmallIcon(R.mipmap.ic_launcher)
                        .setContentTitle("Time for your habit!")
                        .setContentText("Don't forget: " + habitName)
                        .setPriority(NotificationCompat.PRIORITY_HIGH)
                        .setAutoCancel(true);

        try {
            NotificationManagerCompat.from(context)
                    .notify(habitId, builder.build());
        } catch (SecurityException e) {
            android.util.Log.e(
                    "BetterMeReminder",
                    "Notification permission missing",
                    e
            );
        }
    }

    private void createNotificationChannel(Context context) {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Daily Habit Reminders",
                    NotificationManager.IMPORTANCE_HIGH
            );

            channel.setDescription(
                    "Reminders for your BetterMe habits"
            );

            NotificationManager manager =
                    context.getSystemService(NotificationManager.class);

            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }
}
