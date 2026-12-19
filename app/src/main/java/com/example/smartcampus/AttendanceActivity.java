package com.example.smartcampus;

import android.os.Bundle;
import android.content.Intent;
import android.app.AlertDialog;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;
import java.util.Date;

public class AttendanceActivity extends AppCompatActivity {

    LinearLayout attendanceContainer;
    LinearLayout calendarContainer;

    StudentDBHelper studentDB;
    AttendanceDBHelper attendanceDB;

    TextView todayDate;
    TextView monthTitle;

    Calendar selectedMonth;

    String selectedDate;
    String realToday;

    int purple = Color.rgb(128, 100, 162);
    int green = Color.rgb(30, 130, 70);
    int red = Color.rgb(190, 65, 65);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_attendance);

        attendanceContainer = findViewById(R.id.attendanceContainer);
        calendarContainer = findViewById(R.id.calendarContainer);
        todayDate = findViewById(R.id.todayDate);

        studentDB = new StudentDBHelper(this);
        attendanceDB = new AttendanceDBHelper(this);

        realToday = new SimpleDateFormat(
                "yyyy-MM-dd", Locale.US).format(new Date());

        selectedDate = realToday;
        selectedMonth = Calendar.getInstance();

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        findViewById(R.id.btnAttendanceHistory).setOnClickListener(v -> {
            Intent intent = new Intent(
                    AttendanceActivity.this,
                    AttendanceHistoryActivity.class
            );
            startActivity(intent);
        });

        createCalendar();
        updateDateText();
        loadStudents();
    }

    // Check Saturday and Sunday
    private boolean isHoliday(String dateString) {

        try {
            SimpleDateFormat sdf =
                    new SimpleDateFormat("yyyy-MM-dd", Locale.US);

            sdf.setLenient(false);

            Date date = sdf.parse(dateString);

            Calendar cal = Calendar.getInstance();
            cal.setTime(date);

            int day = cal.get(Calendar.DAY_OF_WEEK);

            return day == Calendar.SATURDAY ||
                    day == Calendar.SUNDAY;

        } catch (Exception e) {
            return false;
        }
    }

    // Update selected date
    private void updateDateText() {

        if (isHoliday(selectedDate)) {

            todayDate.setText(
                    "Attendance Date: " + selectedDate + " (Holiday)"
            );

            todayDate.setTextColor(red);

        } else {

            todayDate.setText(
                    "Attendance Date: " + selectedDate
            );

            todayDate.setTextColor(purple);
        }
    }

    // Create Calendar
    private void createCalendar() {

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER);
        header.setOrientation(LinearLayout.HORIZONTAL);

        Button previous = new Button(this);
        previous.setText("<");

        monthTitle = new TextView(this);
        monthTitle.setTextSize(17);
        monthTitle.setTextColor(purple);
        monthTitle.setTypeface(null, Typeface.BOLD);
        monthTitle.setGravity(Gravity.CENTER);

        monthTitle.setLayoutParams(
                new LinearLayout.LayoutParams(
                        0,
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        1
                )
        );

        Button next = new Button(this);
        next.setText(">");

        header.addView(previous);
        header.addView(monthTitle);
        header.addView(next);

        calendarContainer.addView(header);

        previous.setOnClickListener(v -> {
            selectedMonth.add(Calendar.MONTH, -1);
            drawCalendar();
        });

        next.setOnClickListener(v -> {

            Calendar current = Calendar.getInstance();

            boolean canGoNext =
                    selectedMonth.get(Calendar.YEAR) <
                            current.get(Calendar.YEAR)
                            || (selectedMonth.get(Calendar.YEAR) ==
                            current.get(Calendar.YEAR)
                            && selectedMonth.get(Calendar.MONTH) <
                            current.get(Calendar.MONTH));

            if (canGoNext) {

                selectedMonth.add(Calendar.MONTH, 1);
                drawCalendar();

            } else {

                Toast.makeText(this,
                        "Future months are not available",
                        Toast.LENGTH_SHORT).show();
            }
        });

        drawCalendar();
    }

    // Draw Calendar
    private void drawCalendar() {

        while (calendarContainer.getChildCount() > 1) {
            calendarContainer.removeViewAt(1);
        }

        monthTitle.setText(
                new SimpleDateFormat(
                        "MMMM yyyy", Locale.getDefault()
                ).format(selectedMonth.getTime())
        );

        String[] weekdays = {
                "Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"
        };

        LinearLayout weekHeader = new LinearLayout(this);

        for (String day : weekdays) {

            TextView text = new TextView(this);

            text.setText(day);
            text.setTextSize(11);
            text.setGravity(Gravity.CENTER);
            text.setTypeface(null, Typeface.BOLD);

            text.setTextColor(
                    day.equals("Sat") || day.equals("Sun")
                            ? red : Color.DKGRAY
            );

            weekHeader.addView(
                    text,
                    new LinearLayout.LayoutParams(0, 40, 1)
            );
        }

        calendarContainer.addView(weekHeader);

        Calendar calendar = (Calendar) selectedMonth.clone();
        calendar.set(Calendar.DAY_OF_MONTH, 1);

        int firstDay =
                calendar.get(Calendar.DAY_OF_WEEK) - 2;

        if (firstDay < 0) {
            firstDay = 6;
        }

        int daysInMonth =
                calendar.getActualMaximum(Calendar.DAY_OF_MONTH);

        LinearLayout row = new LinearLayout(this);

        for (int i = 0; i < firstDay; i++) {

            row.addView(
                    new TextView(this),
                    new LinearLayout.LayoutParams(0, 48, 1)
            );
        }

        for (int day = 1; day <= daysInMonth; day++) {

            String dateString = String.format(
                    Locale.US,
                    "%04d-%02d-%02d",
                    selectedMonth.get(Calendar.YEAR),
                    selectedMonth.get(Calendar.MONTH) + 1,
                    day
            );

            TextView date = new TextView(this);

            date.setText(String.valueOf(day));
            date.setTextSize(14);
            date.setGravity(Gravity.CENTER);

            boolean holiday = isHoliday(dateString);

            String status = getDayStatus(dateString);

            if (holiday) {

                date.setBackgroundColor(
                        Color.rgb(255, 230, 230)
                );

                date.setTextColor(red);

            } else if ("Present".equals(status)) {

                date.setBackgroundColor(
                        Color.rgb(215, 240, 220)
                );

                date.setTextColor(green);

            } else if ("Absent".equals(status)) {

                date.setBackgroundColor(
                        Color.rgb(255, 225, 225)
                );

                date.setTextColor(red);

            } else {

                date.setTextColor(Color.DKGRAY);
            }

            if (dateString.equals(selectedDate)) {

                date.setBackgroundColor(purple);
                date.setTextColor(Color.WHITE);
            }

            date.setOnClickListener(v -> {

                if (dateString.compareTo(realToday) > 0) {

                    Toast.makeText(this,
                            "Future date attendance is not allowed",
                            Toast.LENGTH_SHORT).show();

                    return;
                }

                selectedDate = dateString;

                updateDateText();
                drawCalendar();
                loadStudents();
            });

            row.addView(
                    date,
                    new LinearLayout.LayoutParams(0, 48, 1)
            );

            if ((firstDay + day) % 7 == 0) {

                calendarContainer.addView(row);
                row = new LinearLayout(this);
            }
        }

        if (row.getChildCount() > 0) {

            while (row.getChildCount() < 7) {

                row.addView(
                        new TextView(this),
                        new LinearLayout.LayoutParams(0, 48, 1)
                );
            }

            calendarContainer.addView(row);
        }
    }

    // Get date status
    private String getDayStatus(String date) {

        if (isHoliday(date)) {
            return "Holiday";
        }

        Cursor cursor = attendanceDB.getAllAttendance();

        boolean foundPresent = false;
        boolean foundAbsent = false;

        if (cursor != null) {

            while (cursor.moveToNext()) {

                String savedDate = cursor.getString(
                        cursor.getColumnIndexOrThrow("attendance_date")
                );

                String status = cursor.getString(
                        cursor.getColumnIndexOrThrow("status")
                );

                if (date.equals(savedDate)) {

                    if ("Present".equals(status)) {
                        foundPresent = true;
                    }

                    if ("Absent".equals(status)) {
                        foundAbsent = true;
                    }
                }
            }

            cursor.close();
        }

        if (foundPresent && !foundAbsent) {
            return "Present";
        }

        if (foundAbsent && !foundPresent) {
            return "Absent";
        }

        return "None";
    }

    // Load Students
    private void loadStudents() {

        attendanceContainer.removeAllViews();

        if (isHoliday(selectedDate)) {

            TextView holidayText = new TextView(this);

            holidayText.setText(
                    "Holiday\n" +
                            "Saturday and Sunday are off days.\n" +
                            "Attendance cannot be marked."
            );

            holidayText.setTextSize(17);
            holidayText.setGravity(Gravity.CENTER);
            holidayText.setTextColor(red);
            holidayText.setPadding(15, 30, 15, 30);

            attendanceContainer.addView(holidayText);

            return;
        }

        Cursor cursor = studentDB.getAllStudents();

        if (cursor == null) {
            return;
        }

        if (cursor.getCount() == 0) {

            TextView empty = new TextView(this);

            empty.setText("No students available.");
            empty.setTextSize(16);

            attendanceContainer.addView(empty);

            cursor.close();
            return;
        }

        while (cursor.moveToNext()) {

            int id = cursor.getInt(0);
            String name = cursor.getString(1);
            String roll = cursor.getString(2);

            addStudentAttendance(id, name, roll);
        }

        cursor.close();
    }

    // Student Attendance Card
    private void addStudentAttendance(
            int id, String name, String roll) {

        LinearLayout card = new LinearLayout(this);

        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(18, 18, 18, 18);
        card.setBackgroundColor(Color.WHITE);

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );

        cardParams.setMargins(0, 0, 0, 16);
        card.setLayoutParams(cardParams);

        TextView studentName = new TextView(this);

        studentName.setText(name);
        studentName.setTextSize(19);
        studentName.setTypeface(null, Typeface.BOLD);
        studentName.setTextColor(purple);

        TextView studentRoll = new TextView(this);

        studentRoll.setText("Roll No: " + roll);
        studentRoll.setTextSize(14);
        studentRoll.setTextColor(Color.DKGRAY);

        TextView statusText = new TextView(this);

        statusText.setTextSize(14);
        statusText.setPadding(0, 12, 0, 12);

        LinearLayout buttons = new LinearLayout(this);

        String savedStatus =
                attendanceDB.getAttendanceStatus(id, selectedDate);

        if (savedStatus == null) {

            statusText.setText("Status: Not Marked");

            Button present = new Button(this);
            present.setText("Present");

            Button absent = new Button(this);
            absent.setText("Absent");

            buttons.addView(
                    present,
                    new LinearLayout.LayoutParams(
                            0,
                            ViewGroup.LayoutParams.WRAP_CONTENT,
                            1
                    )
            );

            buttons.addView(
                    absent,
                    new LinearLayout.LayoutParams(
                            0,
                            ViewGroup.LayoutParams.WRAP_CONTENT,
                            1
                    )
            );

            present.setOnClickListener(v ->
                    confirmAndSave(id, "Present")
            );

            absent.setOnClickListener(v ->
                    confirmAndSave(id, "Absent")
            );

        } else {

            statusText.setText("Status: " + savedStatus);
            statusText.setTypeface(null, Typeface.BOLD);

            statusText.setTextColor(
                    "Present".equals(savedStatus) ? green : red
            );

            Button edit = new Button(this);
            edit.setText("Edit");

            Button delete = new Button(this);
            delete.setText("Delete");

            buttons.addView(
                    edit,
                    new LinearLayout.LayoutParams(
                            0,
                            ViewGroup.LayoutParams.WRAP_CONTENT,
                            1
                    )
            );

            buttons.addView(
                    delete,
                    new LinearLayout.LayoutParams(
                            0,
                            ViewGroup.LayoutParams.WRAP_CONTENT,
                            1
                    )
            );

            edit.setOnClickListener(v ->
                    showEditDialog(id)
            );

            delete.setOnClickListener(v ->
                    confirmDelete(id)
            );
        }

        card.addView(studentName);
        card.addView(studentRoll);
        card.addView(statusText);
        card.addView(buttons);

        attendanceContainer.addView(card);
    }

    // Save Attendance
    private void confirmAndSave(int studentId, String status) {

        new AlertDialog.Builder(this)

                .setTitle("Confirm Attendance")

                .setMessage(
                        "Mark attendance as " + status +
                                " for " + selectedDate + "?"
                )

                .setPositiveButton("Confirm", (dialog, which) -> {

                    boolean saved = attendanceDB.saveAttendance(
                            studentId,
                            selectedDate,
                            status
                    );

                    if (saved) {

                        Toast.makeText(this,
                                "Attendance saved successfully",
                                Toast.LENGTH_SHORT).show();

                        drawCalendar();
                        loadStudents();

                    } else {

                        Toast.makeText(this,
                                "Unable to save attendance",
                                Toast.LENGTH_SHORT).show();
                    }
                })

                .setNegativeButton("Cancel", null)
                .show();
    }

    // Edit Attendance
    private void showEditDialog(int studentId) {

        String[] options = {
                "Present",
                "Absent"
        };

        new AlertDialog.Builder(this)

                .setTitle("Edit Attendance")

                .setItems(options, (dialog, which) -> {

                    String newStatus = options[which];

                    new AlertDialog.Builder(this)

                            .setTitle("Confirm Edit")

                            .setMessage(
                                    "Change attendance to " +
                                            newStatus + "?"
                            )

                            .setPositiveButton("Update", (d, w) -> {

                                boolean updated =
                                        attendanceDB.editAttendance(
                                                studentId,
                                                selectedDate,
                                                newStatus
                                        );

                                if (updated) {

                                    Toast.makeText(this,
                                            "Attendance updated",
                                            Toast.LENGTH_SHORT).show();

                                    drawCalendar();
                                    loadStudents();

                                } else {

                                    Toast.makeText(this,
                                            "Update failed",
                                            Toast.LENGTH_SHORT).show();
                                }
                            })

                            .setNegativeButton("Cancel", null)
                            .show();
                })

                .setNegativeButton("Cancel", null)
                .show();
    }

    // Delete Attendance
    private void confirmDelete(int studentId) {

        new AlertDialog.Builder(this)

                .setTitle("Delete Attendance")

                .setMessage(
                        "Are you sure you want to delete this attendance record?"
                )

                .setPositiveButton("Delete", (dialog, which) -> {

                    boolean deleted = attendanceDB.deleteAttendance(
                            studentId,
                            selectedDate
                    );

                    if (deleted) {

                        Toast.makeText(this,
                                "Attendance deleted successfully",
                                Toast.LENGTH_SHORT).show();

                        drawCalendar();
                        loadStudents();

                    } else {

                        Toast.makeText(this,
                                "Unable to delete attendance",
                                Toast.LENGTH_SHORT).show();
                    }
                })

                .setNegativeButton("Cancel", null)
                .show();
    }
}