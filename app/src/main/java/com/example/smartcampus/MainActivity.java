package com.example.smartcampus;

import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

public class MainActivity extends AppCompatActivity {

    private LinearLayout navHome;
    private LinearLayout navAttendance;
    private LinearLayout navStudy;
    private LinearLayout navAlerts;
    private LinearLayout navProfile;

    private int purple;
    private int lightPurple;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        purple = ContextCompat.getColor(this, R.color.primary);
        lightPurple = ContextCompat.getColor(this, R.color.light_purple);

        setContentView(R.layout.activity_main);

        navHome = findViewById(R.id.navHome);
        navAttendance = findViewById(R.id.navAttendance);
        navStudy = findViewById(R.id.navStudy);
        navAlerts = findViewById(R.id.navAlerts);
        navProfile = findViewById(R.id.navProfile);

        if (savedInstanceState == null) {
            loadFragment(new DashboardFragment());
        }

        selectNavigation(navHome);

        navHome.setOnClickListener(v -> {
            loadFragment(new DashboardFragment());
            selectNavigation(navHome);
        });

        navAttendance.setOnClickListener(v -> {
            startActivity(new Intent(
                    MainActivity.this,
                    AttendanceActivity.class
            ));
        });

        navStudy.setOnClickListener(v -> {
            startActivity(new Intent(
                    MainActivity.this,
                    NotesActivity.class
            ));
        });

        navAlerts.setOnClickListener(v -> {
            startActivity(new Intent(
                    MainActivity.this,
                    RemindersActivity.class
            ));
        });

        navProfile.setOnClickListener(v -> {
            startActivity(new Intent(
                    MainActivity.this,
                    ProfileActivity.class
            ));
        });

        // Dashboard Back Button: Open Login Screen
        getOnBackPressedDispatcher().addCallback(
                this,
                new OnBackPressedCallback(true) {
                    @Override
                    public void handleOnBackPressed() {

                        Intent intent = new Intent(
                                MainActivity.this,
                                LoginActivity.class
                        );

                        intent.addFlags(
                                Intent.FLAG_ACTIVITY_CLEAR_TOP |
                                        Intent.FLAG_ACTIVITY_SINGLE_TOP
                        );

                        startActivity(intent);
                        finish();
                    }
                }
        );
    }

    private void selectNavigation(LinearLayout selected) {

        LinearLayout[] navigationItems = {
                navHome,
                navAttendance,
                navStudy,
                navAlerts,
                navProfile
        };

        for (LinearLayout item : navigationItems) {

            boolean isSelected = item == selected;

            GradientDrawable background = new GradientDrawable();

            background.setColor(
                    isSelected
                            ? lightPurple
                            : android.graphics.Color.TRANSPARENT
            );

            background.setCornerRadius(dp(18));
            item.setBackground(background);

            for (int i = 0; i < item.getChildCount(); i++) {

                View child = item.getChildAt(i);

                if (child instanceof ImageView) {
                    ((ImageView) child).setColorFilter(purple);
                }

                if (child instanceof TextView) {

                    TextView text = (TextView) child;

                    text.setTextColor(purple);

                    text.setTypeface(
                            null,
                            isSelected
                                    ? android.graphics.Typeface.BOLD
                                    : android.graphics.Typeface.NORMAL
                    );
                }
            }
        }
    }

    private void loadFragment(Fragment fragment) {

        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commit();
    }

    private int dp(int value) {
        return (int) (value *
                getResources().getDisplayMetrics().density);
    }
}