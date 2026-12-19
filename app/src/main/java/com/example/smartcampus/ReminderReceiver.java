package com.example.smartcampus;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

public class ReminderReceiver extends BroadcastReceiver {

    private static final String CHANNEL_ID = "smart_campus_reminders";

    @Override
    public void onReceive(Context context, Intent intent) {

        int reminderId = intent.getIntExtra("reminder_id", 0);
        String title = intent.getStringExtra("reminder_title");
        String description = intent.getStringExtra("reminder_description");

        if (title == null) {
            title = "Smart Campus Reminder";
        }

        if (description == null || description.isEmpty()) {
            description = "You have a scheduled reminder.";
        }

        createNotificationChannel(context);

        NotificationCompat.Builder builder =
                new NotificationCompat.Builder(context, CHANNEL_ID)
                        .setSmallIcon(R.mipmap.ic_launcher)
                        .setContentTitle(title)
                        .setContentText(description)
                        .setStyle(new NotificationCompat.BigTextStyle()
                                .bigText(description))
                        .setPriority(NotificationCompat.PRIORITY_HIGH)
                        .setAutoCancel(true);

        try {
            NotificationManagerCompat.from(context)
                    .notify(reminderId, builder.build());
        } catch (SecurityException e) {
            // Notification permission is not granted.
        }
    }

    private void createNotificationChannel(Context context) {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Smart Campus Reminders",
                    NotificationManager.IMPORTANCE_HIGH
            );

            channel.setDescription("Study and campus reminder notifications");

            NotificationManager manager =
                    context.getSystemService(NotificationManager.class);

            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }
}