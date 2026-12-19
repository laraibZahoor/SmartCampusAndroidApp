package com.example.smartcampus;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import android.database.Cursor;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;

public class TeacherManagementActivity extends AppCompatActivity {

    TeacherDBHelper teacherDB;

    EditText etName, etCode, etEmail, etDepartment, etSearch;
    Button btnSave;
    LinearLayout teacherListContainer;

    int selectedTeacherId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_teacher_management);

        teacherDB = new TeacherDBHelper(this);

        etName = findViewById(R.id.etTeacherName);
        etCode = findViewById(R.id.etTeacherCode);
        etEmail = findViewById(R.id.etTeacherEmail);
        etDepartment = findViewById(R.id.etTeacherDepartment);
        etSearch = findViewById(R.id.etSearchTeacher);

        btnSave = findViewById(R.id.btnSaveTeacher);
        teacherListContainer = findViewById(R.id.teacherListContainer);

        Button btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        btnSave.setOnClickListener(v -> saveTeacher());

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start,
                                          int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start,
                                      int before, int count) {
                loadTeachers(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        loadTeachers("");
    }

    private void saveTeacher() {

        String name = etName.getText().toString().trim();
        String code = etCode.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String department = etDepartment.getText().toString().trim();

        if (name.isEmpty() || code.isEmpty()) {
            Toast.makeText(this,
                    "Enter teacher name and ID",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        boolean result;

        if (selectedTeacherId == -1) {
            result = teacherDB.addTeacher(
                    name, code, email, department);
        } else {
            result = teacherDB.updateTeacher(
                    selectedTeacherId,
                    name, code, email, department);
        }

        if (result) {
            Toast.makeText(this,
                    selectedTeacherId == -1
                            ? "Teacher Added Successfully"
                            : "Teacher Updated Successfully",
                    Toast.LENGTH_SHORT).show();

            clearFields();
            loadTeachers("");
        } else {
            Toast.makeText(this,
                    "Teacher ID already exists or operation failed",
                    Toast.LENGTH_LONG).show();
        }
    }

    private void loadTeachers(String keyword) {

        teacherListContainer.removeAllViews();

        Cursor cursor;

        if (keyword == null || keyword.trim().isEmpty()) {
            cursor = teacherDB.getAllTeachers();
        } else {
            cursor = teacherDB.searchTeachers(keyword);
        }

        if (cursor == null) return;

        if (cursor.getCount() == 0) {
            TextView empty = new TextView(this);
            empty.setText("No teachers found");
            empty.setTextSize(16);
            empty.setTextColor(Color.GRAY);
            empty.setPadding(10, 20, 10, 20);
            teacherListContainer.addView(empty);
        }

        while (cursor.moveToNext()) {

            int id = cursor.getInt(0);
            String name = cursor.getString(1);
            String code = cursor.getString(2);
            String email = cursor.getString(3);
            String department = cursor.getString(4);

            addTeacherCard(id, name, code, email, department);
        }

        cursor.close();
    }

    private void addTeacherCard(int id, String name,
                                String code, String email,
                                String department) {

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(18, 16, 18, 16);

        GradientDrawable background = new GradientDrawable();
        background.setColor(Color.WHITE);
        background.setCornerRadius(22);
        background.setStroke(2, Color.rgb(225, 215, 240));
        card.setBackground(background);

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT);

        cardParams.setMargins(0, 8, 0, 12);
        teacherListContainer.addView(card, cardParams);

        TextView title = new TextView(this);
        title.setText(name);
        title.setTextSize(19);
        title.setTypeface(null, Typeface.BOLD);
        title.setTextColor(Color.rgb(96, 70, 129));
        card.addView(title);

        addInfo(card, "Teacher ID: " + code);
        addInfo(card, "Email: " + email);
        addInfo(card, "Department: " + department);

        LinearLayout buttons = new LinearLayout(this);
        buttons.setOrientation(LinearLayout.HORIZONTAL);
        buttons.setPadding(0, 12, 0, 0);
        card.addView(buttons);

        Button edit = new Button(this);
        edit.setText("Edit");
        edit.setTextColor(Color.WHITE);
        edit.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(
                        Color.rgb(128, 100, 162)));

        Button delete = new Button(this);
        delete.setText("Delete");
        delete.setTextColor(Color.WHITE);
        delete.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(
                        Color.rgb(190, 85, 110)));

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(0,
                        LinearLayout.LayoutParams.WRAP_CONTENT, 1);

        params.setMargins(4, 0, 4, 0);

        buttons.addView(edit, params);
        buttons.addView(delete, params);

        edit.setOnClickListener(v -> {

            selectedTeacherId = id;

            etName.setText(name);
            etCode.setText(code);
            etEmail.setText(email);
            etDepartment.setText(department);

            btnSave.setText("Update Teacher");
            etName.requestFocus();
        });

        delete.setOnClickListener(v -> {

            new AlertDialog.Builder(this)
                    .setTitle("Delete Teacher")
                    .setMessage("Are you sure you want to delete " + name + "?")
                    .setPositiveButton("Delete", (dialog, which) -> {

                        boolean deleted = teacherDB.deleteTeacher(id);

                        if (deleted) {
                            Toast.makeText(this,
                                    "Teacher Deleted",
                                    Toast.LENGTH_SHORT).show();

                            loadTeachers(etSearch.getText().toString());
                            clearFields();
                        }
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });
    }

    private void addInfo(LinearLayout card, String value) {

        TextView text = new TextView(this);
        text.setText(value);
        text.setTextSize(14);
        text.setTextColor(Color.DKGRAY);
        text.setPadding(0, 6, 0, 0);

        card.addView(text);
    }

    private void clearFields() {

        etName.setText("");
        etCode.setText("");
        etEmail.setText("");
        etDepartment.setText("");

        selectedTeacherId = -1;
        btnSave.setText("Add Teacher");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (teacherDB != null) {
            teacherDB.close();
        }
    }
}