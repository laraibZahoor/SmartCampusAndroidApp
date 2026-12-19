package com.example.smartcampus;

import android.app.AlertDialog;
import android.os.Bundle;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class TimetableActivity extends AppCompatActivity {

    TimetableDBHelper dbHelper;

    Spinner spDay;

    EditText etSubject, etTeacher, etRoom;
    EditText etStart, etEnd;

    LinearLayout timetableListContainer;

    Button btnSaveTimetable, btnBack;

    int editingClassId = -1;

    String[] days = {
            "Monday", "Tuesday", "Wednesday",
            "Thursday", "Friday"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_timetable);

        dbHelper = new TimetableDBHelper(this);

        spDay = findViewById(R.id.spTimetableDay);

        etSubject = findViewById(R.id.etTimetableSubject);
        etTeacher = findViewById(R.id.etTimetableTeacher);
        etRoom = findViewById(R.id.etTimetableRoom);
        etStart = findViewById(R.id.etTimetableStart);
        etEnd = findViewById(R.id.etTimetableEnd);

        timetableListContainer =
                findViewById(R.id.timetableListContainer);

        btnSaveTimetable = findViewById(R.id.btnSaveTimetable);
        btnBack = findViewById(R.id.btnTimetableBack);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                days
        );

        spDay.setAdapter(adapter);

        spDay.setOnItemSelectedListener(
                new android.widget.AdapterView.OnItemSelectedListener() {

                    @Override
                    public void onItemSelected(
                            android.widget.AdapterView<?> parent,
                            android.view.View view,
                            int position,
                            long id) {

                        loadTimetable();
                    }

                    @Override
                    public void onNothingSelected(
                            android.widget.AdapterView<?> parent) {
                    }
                });

        btnSaveTimetable.setOnClickListener(v -> saveClass());

        btnBack.setOnClickListener(v -> finish());

        loadTimetable();
    }

    private void saveClass() {

        String day = spDay.getSelectedItem().toString();
        String subject = etSubject.getText().toString().trim();
        String teacher = etTeacher.getText().toString().trim();
        String room = etRoom.getText().toString().trim();
        String start = etStart.getText().toString().trim();
        String end = etEnd.getText().toString().trim();

        if (subject.isEmpty() || teacher.isEmpty()
                || room.isEmpty() || start.isEmpty()
                || end.isEmpty()) {

            Toast.makeText(this,
                    "Please fill all class details",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        boolean result;

        if (editingClassId != -1) {

            result = dbHelper.updateClass(
                    editingClassId,
                    day,
                    subject,
                    teacher,
                    room,
                    start,
                    end
            );

        } else {

            result = dbHelper.addClass(
                    day,
                    subject,
                    teacher,
                    room,
                    start,
                    end
            );
        }

        if (result) {

            if (editingClassId != -1) {
                Toast.makeText(this,
                        "Class updated successfully",
                        Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this,
                        "Class saved successfully",
                        Toast.LENGTH_SHORT).show();
            }

            clearForm();
            loadTimetable();

        } else {

            Toast.makeText(this,
                    "Unable to save class",
                    Toast.LENGTH_SHORT).show();
        }
    }

    private void loadTimetable() {

        timetableListContainer.removeAllViews();

        String day = spDay.getSelectedItem().toString();

        TextView dayHeading = new TextView(this);
        dayHeading.setText(day + " Timetable");
        dayHeading.setTextSize(20);
        dayHeading.setTypeface(null, Typeface.BOLD);
        dayHeading.setTextColor(Color.rgb(118, 82, 155));
        dayHeading.setPadding(10, 15, 10, 15);

        timetableListContainer.addView(dayHeading);

        Cursor cursor = dbHelper.getTimetable(day);

        if (cursor != null && cursor.moveToFirst()) {

            do {
                int id = cursor.getInt(
                        cursor.getColumnIndexOrThrow("id"));

                String subject = cursor.getString(
                        cursor.getColumnIndexOrThrow("subject"));

                String teacher = cursor.getString(
                        cursor.getColumnIndexOrThrow("teacher"));

                String room = cursor.getString(
                        cursor.getColumnIndexOrThrow("room"));

                String start = cursor.getString(
                        cursor.getColumnIndexOrThrow("start_time"));

                String end = cursor.getString(
                        cursor.getColumnIndexOrThrow("end_time"));

                addClassCard(id, subject, teacher,
                        room, start, end);

            } while (cursor.moveToNext());

            cursor.close();

        } else {

            TextView empty = new TextView(this);
            empty.setText("No classes added for " + day + ".");
            empty.setTextColor(Color.GRAY);
            empty.setPadding(10, 15, 10, 15);

            timetableListContainer.addView(empty);

            if (cursor != null) {
                cursor.close();
            }
        }
    }

    private void addClassCard(int id, String subject,
                              String teacher, String room,
                              String start, String end) {

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(16, 14, 16, 14);

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.WHITE);
        bg.setCornerRadius(18);
        bg.setStroke(2, Color.rgb(220, 205, 240));

        card.setBackground(bg);

        TextView title = new TextView(this);
        title.setText(subject);
        title.setTextSize(18);
        title.setTypeface(null, Typeface.BOLD);
        title.setTextColor(Color.rgb(118, 82, 155));

        TextView details = new TextView(this);
        details.setText(
                "Teacher: " + teacher +
                        "\nRoom: " + room +
                        "\nTime: " + start + " - " + end
        );

        details.setTextSize(14);
        details.setTextColor(Color.DKGRAY);
        details.setPadding(0, 8, 0, 8);

        Button editButton = new Button(this);
        editButton.setText("Edit Class");
        editButton.setTextColor(Color.WHITE);
        editButton.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(
                        Color.rgb(149, 117, 205))
        );

        editButton.setOnClickListener(v -> {

            editingClassId = id;

            int dayPosition = spDay.getSelectedItemPosition();
            spDay.setSelection(dayPosition);

            etSubject.setText(subject);
            etTeacher.setText(teacher);
            etRoom.setText(room);
            etStart.setText(start);
            etEnd.setText(end);

            btnSaveTimetable.setText("Update Class");

            Toast.makeText(this,
                    "Edit details and press Update Class",
                    Toast.LENGTH_SHORT).show();

            etSubject.requestFocus();
        });

        Button deleteButton = new Button(this);
        deleteButton.setText("Delete Class");
        deleteButton.setTextColor(Color.WHITE);
        deleteButton.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(
                        Color.rgb(149, 117, 205))
        );

        deleteButton.setOnClickListener(v -> {

            new AlertDialog.Builder(this)
                    .setTitle("Delete Class")
                    .setMessage("Do you want to delete this class?")
                    .setPositiveButton("Delete", (dialog, which) -> {

                        if (dbHelper.deleteClass(id)) {

                            if (editingClassId == id) {
                                clearForm();
                            }

                            Toast.makeText(this,
                                    "Class deleted",
                                    Toast.LENGTH_SHORT).show();

                            loadTimetable();
                        }
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });

        card.addView(title);
        card.addView(details);
        card.addView(editButton);
        card.addView(deleteButton);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );

        params.setMargins(0, 8, 0, 12);

        timetableListContainer.addView(card, params);
    }

    private void clearForm() {

        editingClassId = -1;

        etSubject.setText("");
        etTeacher.setText("");
        etRoom.setText("");
        etStart.setText("");
        etEnd.setText("");

        btnSaveTimetable.setText("Save Class");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (dbHelper != null) {
            dbHelper.close();
        }
    }
}