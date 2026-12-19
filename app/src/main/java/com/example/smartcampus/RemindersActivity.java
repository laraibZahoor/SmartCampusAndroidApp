package com.example.smartcampus;

import android.app.AlarmManager;
import android.app.DatePickerDialog;
import android.app.PendingIntent;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.net.Uri;
import android.app.NotificationManager;
import android.content.Context;
import android.Manifest;
import android.content.pm.PackageManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.database.Cursor;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class RemindersActivity extends AppCompatActivity {

    EditText reminderTitle, reminderDescription;
    Button btnSelectDate, btnSelectTime, btnAddReminder;
    TextView btnBack;
    LinearLayout remindersContainer;

    RemindersDBHelper dbHelper;

    String selectedDate = "";
    String selectedTime = "";

    int editingId = -1;

    private static final int NOTIFICATION_PERMISSION_CODE = 100;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reminders);

        reminderTitle = findViewById(R.id.reminderTitle);
        reminderDescription = findViewById(R.id.reminderDescription);
        btnSelectDate = findViewById(R.id.btnSelectDate);
        btnSelectTime = findViewById(R.id.btnSelectTime);
        btnAddReminder = findViewById(R.id.btnAddReminder);
        btnBack = findViewById(R.id.btnBack);
        remindersContainer = findViewById(R.id.remindersContainer);

        dbHelper = new RemindersDBHelper(this);

        requestNotificationPermission();

        btnBack.setOnClickListener(v -> finish());

        btnSelectDate.setOnClickListener(v -> selectDate());

        btnSelectTime.setOnClickListener(v -> selectTime());

        btnAddReminder.setOnClickListener(v -> saveReminder());

        loadReminders();
    }

    private void requestNotificationPermission() {

        if (Build.VERSION.SDK_INT >= 33) {

            if (ContextCompat.checkSelfPermission(
                    this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {

                ActivityCompat.requestPermissions(
                        this,
                        new String[]{Manifest.permission.POST_NOTIFICATIONS},
                        NOTIFICATION_PERMISSION_CODE
                );
            }
        }
    }

    private void selectDate() {

        Calendar calendar = Calendar.getInstance();

        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, year, month, day) -> {

                    selectedDate = String.format(
                            Locale.getDefault(),
                            "%04d-%02d-%02d",
                            year, month + 1, day
                    );

                    btnSelectDate.setText(selectedDate);
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );

        dialog.getDatePicker().setMinDate(
                System.currentTimeMillis() - 1000
        );

        dialog.show();
    }

    private void selectTime() {

        Calendar calendar = Calendar.getInstance();

        TimePickerDialog dialog = new TimePickerDialog(
                this,
                (view, hour, minute) -> {

                    selectedTime = String.format(
                            Locale.getDefault(),
                            "%02d:%02d",
                            hour, minute
                    );

                    btnSelectTime.setText(selectedTime);
                },
                calendar.get(Calendar.HOUR_OF_DAY),
                calendar.get(Calendar.MINUTE),
                false
        );

        dialog.show();
    }

    private long getReminderTimeMillis(String date, String time) {

        try {

            SimpleDateFormat format =
                    new SimpleDateFormat(
                            "yyyy-MM-dd HH:mm",
                            Locale.getDefault()
                    );

            Calendar calendar = Calendar.getInstance();

            calendar.setTime(format.parse(date + " " + time));

            return calendar.getTimeInMillis();

        } catch (Exception e) {
            return -1;
        }
    }

    private void saveReminder() {

        String title = reminderTitle.getText().toString().trim();
        String description =
                reminderDescription.getText().toString().trim();

        if (title.isEmpty()) {
            reminderTitle.setError("Enter reminder title");
            return;
        }

        if (selectedDate.isEmpty()) {
            Toast.makeText(this, "Select date first",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (selectedTime.isEmpty()) {
            Toast.makeText(this, "Select time first",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        long alarmTime =
                getReminderTimeMillis(selectedDate, selectedTime);

        if (alarmTime <= System.currentTimeMillis()) {
            Toast.makeText(this,
                    "Please select a future date and time",
                    Toast.LENGTH_LONG).show();
            return;
        }

        boolean isEditing = editingId != -1;
        int reminderId = editingId;

        boolean success;

        if (!isEditing) {

            success = dbHelper.addReminder(
                    title, description, selectedDate, selectedTime
            );

            if (success) {
                reminderId = getLatestReminderId();
            }

        } else {

            success = dbHelper.updateReminder(
                    reminderId, title, description,
                    selectedDate, selectedTime
            );
        }

        if (success) {

            if (reminderId != -1) {

                cancelAlarm(reminderId);

                scheduleReminder(
                        reminderId,
                        title,
                        description,
                        alarmTime
                );
            }

            Toast.makeText(this,
                    isEditing ? "Reminder Updated" : "Reminder Added",
                    Toast.LENGTH_SHORT).show();

            clearFields();
            loadReminders();

        } else {

            Toast.makeText(this, "Operation failed",
                    Toast.LENGTH_SHORT).show();
        }
    }

    private int getLatestReminderId() {

        Cursor cursor = dbHelper.getAllReminders();

        if (cursor != null) {

            if (cursor.moveToFirst()) {
                int id = cursor.getInt(0);
                cursor.close();
                return id;
            }

            cursor.close();
        }

        return -1;
    }

    private void scheduleReminder(
            int id,
            String title,
            String description,
            long alarmTime) {

        AlarmManager alarmManager =
                (AlarmManager) getSystemService(ALARM_SERVICE);

        if (alarmManager == null) return;

        Intent intent = new Intent(this, ReminderReceiver.class);

        intent.putExtra("reminder_id", id);
        intent.putExtra("reminder_title", title);
        intent.putExtra("reminder_description", description);

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                this,
                id,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT |
                        PendingIntent.FLAG_IMMUTABLE
        );

        try {

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {

                if (alarmManager.canScheduleExactAlarms()) {

                    alarmManager.setExactAndAllowWhileIdle(
                            AlarmManager.RTC_WAKEUP,
                            alarmTime,
                            pendingIntent
                    );

                } else {

                    alarmManager.setAndAllowWhileIdle(
                            AlarmManager.RTC_WAKEUP,
                            alarmTime,
                            pendingIntent
                    );

                    Toast.makeText(this,
                            "For exact reminders, allow Alarms & reminders in Settings.",
                            Toast.LENGTH_LONG).show();
                }

            } else {

                alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        alarmTime,
                        pendingIntent
                );
            }

        } catch (SecurityException e) {

            Toast.makeText(this,
                    "Alarm permission is required.",
                    Toast.LENGTH_LONG).show();
        }
    }

    private void cancelAlarm(int id) {

        Intent intent = new Intent(this, ReminderReceiver.class);

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                this,
                id,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT |
                        PendingIntent.FLAG_IMMUTABLE
        );

        AlarmManager alarmManager =
                (AlarmManager) getSystemService(ALARM_SERVICE);

        if (alarmManager != null) {
            alarmManager.cancel(pendingIntent);
        }

        pendingIntent.cancel();
    }

    private void clearFields() {

        reminderTitle.setText("");
        reminderDescription.setText("");

        selectedDate = "";
        selectedTime = "";

        btnSelectDate.setText("Select Date");
        btnSelectTime.setText("Select Time");

        editingId = -1;

        btnAddReminder.setText("Add Reminder");
    }

    private void loadReminders() {

        remindersContainer.removeAllViews();

        Cursor cursor = dbHelper.getAllReminders();

        if (cursor == null) return;

        if (cursor.getCount() == 0) {

            TextView emptyText = new TextView(this);
            emptyText.setText("No reminders added yet.");
            emptyText.setTextColor(0xFF604681);
            emptyText.setTextSize(16);
            emptyText.setPadding(12, 20, 12, 20);

            remindersContainer.addView(emptyText);
        }

        while (cursor.moveToNext()) {

            int id = cursor.getInt(0);
            String title = cursor.getString(1);
            String description = cursor.getString(2);
            String date = cursor.getString(3);
            String time = cursor.getString(4);

            addReminderCard(id, title, description, date, time);
        }

        cursor.close();
    }

    private void addReminderCard(
            int id,
            String title,
            String description,
            String date,
            String time) {

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(18, 16, 18, 16);
        card.setBackgroundColor(0xFFEDE4FA);

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        cardParams.setMargins(0, 0, 0, 16);
        card.setLayoutParams(cardParams);

        TextView titleText = new TextView(this);
        titleText.setText(title);
        titleText.setTextSize(18);
        titleText.setTextColor(0xFF604681);
        titleText.setTypeface(null, 1);
        card.addView(titleText);

        TextView descriptionText = new TextView(this);
        descriptionText.setText(description);
        descriptionText.setTextSize(14);
        descriptionText.setTextColor(0xFF604681);
        card.addView(descriptionText);

        TextView dateTimeText = new TextView(this);
        dateTimeText.setText("Date: " + date + "   Time: " + time);
        dateTimeText.setTextSize(14);
        dateTimeText.setTextColor(0xFF8064A2);
        card.addView(dateTimeText);

        LinearLayout buttons = new LinearLayout(this);
        buttons.setOrientation(LinearLayout.HORIZONTAL);

        Button editButton = new Button(this);
        editButton.setText("Edit");

        Button deleteButton = new Button(this);
        deleteButton.setText("Delete");

        buttons.addView(editButton);
        buttons.addView(deleteButton);

        card.addView(buttons);

        editButton.setOnClickListener(v -> {

            editingId = id;

            reminderTitle.setText(title);
            reminderDescription.setText(description);

            selectedDate = date;
            selectedTime = time;

            btnSelectDate.setText(date);
            btnSelectTime.setText(time);

            btnAddReminder.setText("Update Reminder");
        });

        deleteButton.setOnClickListener(v -> {

            new AlertDialog.Builder(this)
                    .setTitle("Delete Reminder")
                    .setMessage("Are you sure you want to delete this reminder?")
                    .setPositiveButton("Delete", (dialog, which) -> {

                        cancelAlarm(id);
                        dbHelper.deleteReminder(id);

                        Toast.makeText(this,
                                "Reminder Deleted",
                                Toast.LENGTH_SHORT).show();

                        loadReminders();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });

        remindersContainer.addView(card);
    }
}