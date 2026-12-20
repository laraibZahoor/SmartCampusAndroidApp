package com.example.smartcampus;
import android.os.Bundle;
import android.content.Context;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.app.AlertDialog;
import android.util.Log;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class StudentManagementActivity extends AppCompatActivity {

    EditText etName, etRoll, etEmail, etDepartment, etSearch;
    Button btnAdd, btnBack;
    LinearLayout studentList;
    StudentDBHelper dbHelper;

    int selectedStudentId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setSoftInputMode(
                WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
        );

        setContentView(R.layout.activity_student_management);

        dbHelper = new StudentDBHelper(this);

        btnBack = findViewById(R.id.btnBack);
        etName = findViewById(R.id.etStudentName);
        etRoll = findViewById(R.id.etStudentRoll);
        etEmail = findViewById(R.id.etStudentEmail);
        etDepartment = findViewById(R.id.etStudentDepartment);
        etSearch = findViewById(R.id.etSearchStudent);
        btnAdd = findViewById(R.id.btnAddStudent);
        studentList = findViewById(R.id.studentListContainer);

        btnBack.setOnClickListener(v -> finish());

        btnAdd.setOnClickListener(v -> saveStudent());

        etSearch.addTextChangedListener(new android.text.TextWatcher() {

            @Override
            public void beforeTextChanged(
                    CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(
                    CharSequence s, int start, int before, int count) {

                loadStudents(s.toString());
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {
            }
        });

        loadStudents("");
    }

    private void saveStudent() {

        String name = etName.getText().toString().trim();
        String roll = etRoll.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String department = etDepartment.getText().toString().trim();

        if (name.isEmpty() || roll.isEmpty()
                || email.isEmpty() || department.isEmpty()) {

            Toast.makeText(this,
                    "Please fill all fields",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Enter valid email");
            return;
        }

        try {

            boolean result;

            if (selectedStudentId == -1) {

                result = dbHelper.addStudent(
                        name, roll, email, department
                );

            } else {

                result = dbHelper.updateStudent(
                        selectedStudentId,
                        name, roll, email, department
                );
            }

            if (result) {

                Toast.makeText(this,
                        selectedStudentId == -1
                                ? "Student Added Successfully"
                                : "Student Updated Successfully",
                        Toast.LENGTH_SHORT).show();

                hideKeyboard();
                clearFields();

                etSearch.setText("");
                loadStudents("");

            } else {

                Toast.makeText(this,
                        "Student could not be saved",
                        Toast.LENGTH_LONG).show();
            }

        } catch (Exception e) {

            Log.e("STUDENT_DATABASE", "Save failed", e);

            Toast.makeText(this,
                    "Database Error: " + e.getMessage(),
                    Toast.LENGTH_LONG).show();
        }
    }

    private void loadStudents(String keyword) {

        studentList.removeAllViews();

        Cursor cursor = null;

        try {

            cursor = dbHelper.getAllStudents();

            if (cursor == null) {
                showEmptyMessage("Unable to load student records");
                return;
            }

            String search = keyword.trim().toLowerCase(Locale.ROOT);

            int found = 0;

            while (cursor.moveToNext()) {

                int id = cursor.getInt(0);

                String name = cursor.getString(1);
                String roll = cursor.getString(2);
                String email = cursor.getString(3);
                String department = cursor.getString(4);

                if (name == null) name = "";
                if (roll == null) roll = "";
                if (email == null) email = "";
                if (department == null) department = "";

                boolean matches = search.isEmpty()
                        || name.toLowerCase(Locale.ROOT).contains(search)
                        || roll.toLowerCase(Locale.ROOT).contains(search)
                        || email.toLowerCase(Locale.ROOT).contains(search)
                        || department.toLowerCase(Locale.ROOT).contains(search);

                if (matches) {

                    addStudentCard(
                            id, name, roll, email, department
                    );

                    found++;
                }
            }

            if (found == 0) {
                showEmptyMessage("No student records found");
            }

        } catch (Exception e) {

            Log.e("STUDENT_DATABASE", "Loading failed", e);

            showEmptyMessage("Unable to load records");

        } finally {

            if (cursor != null) {
                cursor.close();
            }
        }
    }

    private void showEmptyMessage(String message) {

        TextView empty = new TextView(this);
        empty.setText(message);
        empty.setTextColor(Color.GRAY);
        empty.setTextSize(15);
        empty.setGravity(Gravity.CENTER);
        empty.setPadding(10, 25, 10, 25);

        studentList.addView(empty);
    }

    private void addStudentCard(
            int id, String name, String roll,
            String email, String department) {

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(18, 16, 18, 16);

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.WHITE);
        bg.setCornerRadius(18);
        bg.setStroke(1, Color.rgb(230, 220, 240));

        card.setBackground(bg);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        params.setMargins(0, 0, 0, 14);
        card.setLayoutParams(params);

        TextView details = new TextView(this);

        details.setText(
                name +
                        "\nRoll No: " + roll +
                        "\nEmail: " + email +
                        "\nDepartment: " + department
        );

        details.setTextColor(Color.rgb(65, 48, 85));
        details.setTextSize(15);
        details.setTypeface(null, Typeface.BOLD);

        card.addView(details);

        LinearLayout actions = new LinearLayout(this);

        Button edit = new Button(this);
        edit.setText("Edit");
        edit.setTextColor(Color.WHITE);
        edit.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(
                        Color.rgb(121, 82, 170)
                )
        );

        Button delete = new Button(this);
        delete.setText("Delete");
        delete.setTextColor(Color.WHITE);
        delete.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(
                        Color.rgb(170, 80, 100)
                )
        );

        actions.addView(edit,
                new LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1
                )
        );

        actions.addView(delete,
                new LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1
                )
        );

        card.addView(actions);
        studentList.addView(card);

        edit.setOnClickListener(v -> {

            selectedStudentId = id;

            etName.setText(name);
            etRoll.setText(roll);
            etEmail.setText(email);
            etDepartment.setText(department);

            btnAdd.setText("Update Student");

            etName.requestFocus();

            ((InputMethodManager) getSystemService(
                    Context.INPUT_METHOD_SERVICE
            )).showSoftInput(
                    etName,
                    InputMethodManager.SHOW_IMPLICIT
            );
        });

        delete.setOnClickListener(v -> {

            new AlertDialog.Builder(this)
                    .setTitle("Delete Student")
                    .setMessage(
                            "Are you sure you want to delete " + name + "?"
                    )
                    .setPositiveButton("Delete", (dialog, which) -> {

                        try {

                            boolean deleted = dbHelper.deleteStudent(id);

                            if (deleted) {

                                clearFields();

                                loadStudents(
                                        etSearch.getText().toString()
                                );

                                Toast.makeText(this,
                                        "Student Deleted",
                                        Toast.LENGTH_SHORT).show();

                            } else {

                                Toast.makeText(this,
                                        "Delete failed",
                                        Toast.LENGTH_SHORT).show();
                            }

                        } catch (Exception e) {

                            Log.e("STUDENT_DATABASE",
                                    "Delete failed", e);

                            Toast.makeText(this,
                                    "Delete Error: " + e.getMessage(),
                                    Toast.LENGTH_LONG).show();
                        }
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });
    }

    private void clearFields() {

        etName.setText("");
        etRoll.setText("");
        etEmail.setText("");
        etDepartment.setText("");

        selectedStudentId = -1;
        btnAdd.setText("Add Student");
    }

    private void hideKeyboard() {

        InputMethodManager imm =
                (InputMethodManager) getSystemService(
                        Context.INPUT_METHOD_SERVICE
                );

        if (getCurrentFocus() != null) {

            imm.hideSoftInputFromWindow(
                    getCurrentFocus().getWindowToken(),
                    0
            );
        }
    }
}
