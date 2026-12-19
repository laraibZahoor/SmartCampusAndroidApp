package com.example.smartcampus;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.content.ContextCompat;

public class ProfileActivity extends AppCompatActivity {

    private int purple;
    private int lavender;
    private int cardColor;
    private int secondaryText;
    private int borderColor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        loadColors();

        ScrollView scrollView = new ScrollView(this);
        scrollView.setFillViewport(true);
        scrollView.setBackgroundColor(lavender);

        LinearLayout mainLayout = new LinearLayout(this);
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setPadding(dp(18), dp(18), dp(18), dp(25));
        mainLayout.setBackgroundColor(lavender);

        scrollView.addView(mainLayout);

        TextView backButton = new TextView(this);
        backButton.setText("‹   Back");
        backButton.setTextSize(17);
        backButton.setTextColor(purple);
        backButton.setTypeface(null, Typeface.BOLD);
        backButton.setPadding(dp(5), dp(10), dp(5), dp(15));
        backButton.setOnClickListener(v -> finish());
        mainLayout.addView(backButton);

        TextView heading = new TextView(this);
        heading.setText("My Profile");
        heading.setTextSize(27);
        heading.setTextColor(purple);
        heading.setTypeface(null, Typeface.BOLD);
        heading.setPadding(0, dp(10), 0, dp(6));
        mainLayout.addView(heading);

        TextView subtitle = new TextView(this);
        subtitle.setText("Manage your student activities");
        subtitle.setTextSize(14);
        subtitle.setTextColor(secondaryText);
        subtitle.setPadding(0, 0, 0, dp(20));
        mainLayout.addView(subtitle);

        addProfileCard(mainLayout,
                "Student Information",
                "View your student details");

        addProfileCard(mainLayout,
                "My Attendance",
                "Check your attendance records");

        addProfileCard(mainLayout,
                "My Assignments",
                "View your assignments and tasks");

        addProfileCard(mainLayout,
                "My Results",
                "View your examination results");

        addProfileCard(mainLayout,
                "Settings",
                "Manage app settings");

        addProfileCard(mainLayout,
                "Logout",
                "Return to the login screen");

        setContentView(scrollView);
    }

    private void loadColors() {
        purple = ContextCompat.getColor(this, R.color.primary);
        lavender = ContextCompat.getColor(this, R.color.background);
        cardColor = ContextCompat.getColor(this, R.color.card_background);
        secondaryText = ContextCompat.getColor(this, R.color.text_secondary);
        borderColor = ContextCompat.getColor(this, R.color.light_purple);
    }

    private void addProfileCard(
            LinearLayout parent,
            String title,
            String description) {

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(18), dp(15), dp(18), dp(15));

        GradientDrawable background = new GradientDrawable();
        background.setColor(cardColor);
        background.setCornerRadius(dp(15));
        background.setStroke(dp(1), borderColor);

        card.setBackground(background);
        card.setElevation(dp(3));

        TextView titleText = new TextView(this);
        titleText.setText(title);
        titleText.setTextSize(17);
        titleText.setTextColor(purple);
        titleText.setTypeface(null, Typeface.BOLD);

        TextView descriptionText = new TextView(this);
        descriptionText.setText(description);
        descriptionText.setTextSize(13);
        descriptionText.setTextColor(secondaryText);
        descriptionText.setPadding(0, dp(6), 0, 0);

        card.addView(titleText);
        card.addView(descriptionText);

        card.setOnClickListener(v -> {
            switch (title) {

                case "Student Information":
                    openScreen(StudentManagementActivity.class);
                    break;

                case "My Attendance":
                    openScreen(AttendanceActivity.class);
                    break;

                case "My Assignments":
                    openScreen(StudentAssignmentsActivity.class);
                    break;

                case "My Results":
                    openScreen(ExamsActivity.class);
                    break;

                case "Settings":
                    showSettings();
                    break;

                case "Logout":
                    showLogoutDialog();
                    break;
            }
        });

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dp(85));

        params.setMargins(0, 0, 0, dp(13));
        parent.addView(card, params);
    }

    private void openScreen(Class<?> activityClass) {
        Intent intent = new Intent(this, activityClass);
        startActivity(intent);
    }

    private void showSettings() {

        String[] options = {
                "My Account",
                "Appearance",
                "Notifications",
                "About App"
        };

        new AlertDialog.Builder(this)
                .setTitle("Settings")
                .setItems(options, (dialog, which) -> {

                    switch (which) {

                        case 0:
                            openScreen(StudentManagementActivity.class);
                            break;

                        case 1:
                            showAppearanceSettings();
                            break;

                        case 2:
                            showNotificationSettings();
                            break;

                        case 3:
                            showAboutApp();
                            break;
                    }
                })
                .setNegativeButton("Close", null)
                .show();
    }

    private void showAppearanceSettings() {

        SharedPreferences preferences =
                getSharedPreferences(
                        "smart_campus_settings",
                        MODE_PRIVATE);

        String savedMode =
                preferences.getString("appearance_mode", "system");

        int selected = 2;

        if (savedMode.equals("light")) {
            selected = 0;
        } else if (savedMode.equals("dark")) {
            selected = 1;
        }

        String[] modes = {
                "Light Mode",
                "Dark Mode",
                "System Default"
        };

        new AlertDialog.Builder(this)
                .setTitle("Choose Appearance")
                .setSingleChoiceItems(
                        modes,
                        selected,
                        (dialog, which) -> {

                            String mode;
                            int nightMode;

                            if (which == 0) {

                                mode = "light";

                                nightMode =
                                        AppCompatDelegate.MODE_NIGHT_NO;

                            } else if (which == 1) {

                                mode = "dark";

                                nightMode =
                                        AppCompatDelegate.MODE_NIGHT_YES;

                            } else {

                                mode = "system";

                                nightMode =
                                        AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM;
                            }

                            // Save selection first
                            preferences.edit()
                                    .putString("appearance_mode", mode)
                                    .apply();

                            dialog.dismiss();

                            // Apply selected appearance
                            AppCompatDelegate.setDefaultNightMode(
                                    nightMode);

                            Toast.makeText(
                                    ProfileActivity.this,
                                    "Appearance updated",
                                    Toast.LENGTH_SHORT
                            ).show();
                        })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showNotificationSettings() {

        SharedPreferences preferences =
                getSharedPreferences(
                        "smart_campus_settings",
                        MODE_PRIVATE);

        boolean isEnabled =
                preferences.getBoolean(
                        "notifications_enabled",
                        true);

        String[] choices = {"ON", "OFF"};

        new AlertDialog.Builder(this)
                .setTitle("Notifications")
                .setSingleChoiceItems(
                        choices,
                        isEnabled ? 0 : 1,
                        (dialog, which) -> {

                            boolean enabled = (which == 0);

                            preferences.edit()
                                    .putBoolean(
                                            "notifications_enabled",
                                            enabled)
                                    .apply();

                            Toast.makeText(
                                    this,
                                    enabled
                                            ? "Notifications preference: ON"
                                            : "Notifications preference: OFF",
                                    Toast.LENGTH_SHORT
                            ).show();

                            dialog.dismiss();
                        })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showAboutApp() {

        new AlertDialog.Builder(this)
                .setTitle("About Smart Campus")
                .setMessage(
                        "Smart Campus\n\n" +
                                "A Student Management Application\n\n" +
                                "Developed using Android Studio.")
                .setPositiveButton("OK", null)
                .show();
    }

    private void showLogoutDialog() {

        new AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
                .setPositiveButton("Yes", (dialog, which) -> {

                    Intent intent = new Intent(
                            ProfileActivity.this,
                            LoginActivity.class);

                    intent.setFlags(
                            Intent.FLAG_ACTIVITY_NEW_TASK |
                                    Intent.FLAG_ACTIVITY_CLEAR_TASK);

                    startActivity(intent);
                    finish();
                })
                .setNegativeButton("No", (dialog, which) ->
                        dialog.dismiss())
                .show();
    }

    private int dp(int value) {
        return (int) (value *
                getResources().getDisplayMetrics().density);
    }
}