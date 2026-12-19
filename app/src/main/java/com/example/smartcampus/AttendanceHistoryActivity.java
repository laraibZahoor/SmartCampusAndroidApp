package com.example.smartcampus;

import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class AttendanceHistoryActivity extends AppCompatActivity {

    LinearLayout historyContainer;

    StudentDBHelper studentDB;
    AttendanceDBHelper attendanceDB;

    int purple = Color.rgb(128, 100, 162);
    int green = Color.rgb(30, 130, 70);
    int red = Color.rgb(190, 65, 65);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_attendance_history);

        historyContainer = findViewById(R.id.historyContainer);

        studentDB = new StudentDBHelper(this);
        attendanceDB = new AttendanceDBHelper(this);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        loadHistory();
    }

    private void loadHistory() {

        historyContainer.removeAllViews();

        android.database.Cursor cursor =
                studentDB.getAllStudents();

        if (cursor == null) {
            return;
        }

        if (cursor.getCount() == 0) {

            TextView empty = new TextView(this);
            empty.setText("No student records available.");
            empty.setTextSize(16);
            empty.setTextColor(Color.DKGRAY);
            empty.setPadding(15, 20, 15, 20);

            historyContainer.addView(empty);

            cursor.close();
            return;
        }

        while (cursor.moveToNext()) {

            int studentId = cursor.getInt(0);
            String studentName = cursor.getString(1);
            String roll = cursor.getString(2);

            addStudentHistory(studentId, studentName, roll);
        }

        cursor.close();
    }

    private void addStudentHistory(
            int studentId,
            String studentName,
            String roll) {

        int present = attendanceDB.getPresentDays(studentId);
        int absent = attendanceDB.getAbsentDays(studentId);

        int total = present + absent;

        double percentage =
                attendanceDB.getAttendancePercentage(studentId);

        LinearLayout card = new LinearLayout(this);

        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(20, 20, 20, 20);
        card.setBackgroundColor(Color.WHITE);

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );

        cardParams.setMargins(0, 0, 0, 18);

        card.setLayoutParams(cardParams);

        TextView name = new TextView(this);

        name.setText(studentName);
        name.setTextSize(20);
        name.setTypeface(null, Typeface.BOLD);
        name.setTextColor(purple);

        TextView rollText = new TextView(this);

        rollText.setText("Roll No: " + roll);
        rollText.setTextSize(14);
        rollText.setTextColor(Color.DKGRAY);

        TextView totalText = new TextView(this);

        totalText.setText("Total Working Attendance Records: " + total);
        totalText.setTextSize(15);
        totalText.setTextColor(Color.DKGRAY);

        TextView presentText = new TextView(this);

        presentText.setText("Present Days: " + present);
        presentText.setTextSize(15);
        presentText.setTextColor(green);

        TextView absentText = new TextView(this);

        absentText.setText("Absent Days: " + absent);
        absentText.setTextSize(15);
        absentText.setTextColor(red);

        TextView percentageText = new TextView(this);

        percentageText.setText(
                String.format(
                        Locale.US,
                        "Attendance Percentage: %.2f%%",
                        percentage
                )
        );

        percentageText.setTextSize(17);
        percentageText.setTypeface(null, Typeface.BOLD);

        if (percentage < 75) {
            percentageText.setTextColor(red);
        } else {
            percentageText.setTextColor(green);
        }

        card.addView(name);
        card.addView(rollText);
        card.addView(totalText);
        card.addView(presentText);
        card.addView(absentText);
        card.addView(percentageText);

        if (percentage < 75) {

            TextView warning = new TextView(this);

            warning.setText(
                    "WARNING: Attendance is below 75%!"
            );

            warning.setTextColor(red);
            warning.setTextSize(14);
            warning.setTypeface(null, Typeface.BOLD);
            warning.setPadding(0, 12, 0, 0);

            card.addView(warning);
        } else {

            TextView safe = new TextView(this);

            safe.setText(
                    "Attendance requirement achieved."
            );

            safe.setTextColor(green);
            safe.setTextSize(14);
            safe.setPadding(0, 12, 0, 0);

            card.addView(safe);
        }

        historyContainer.addView(card);
    }
}