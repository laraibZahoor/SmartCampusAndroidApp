package com.example.smartcampus;

import android.app.AlertDialog;
import android.database.Cursor;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.HashMap;

public class SubjectManagementActivity extends AppCompatActivity {

    EditText etName, etCode, etSearch;
    Spinner spinnerTeacher;
    Button btnSave, btnBack;
    LinearLayout subjectList;

    SubjectDBHelper subjectDB;
    TeacherDBHelper teacherDB;

    ArrayList<Integer> teacherIds = new ArrayList<>();
    ArrayList<String> teacherNames = new ArrayList<>();

    int selectedId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_subject_management);

        subjectDB = new SubjectDBHelper(this);
        teacherDB = new TeacherDBHelper(this);

        etName = findViewById(R.id.etSubjectName);
        etCode = findViewById(R.id.etSubjectCode);
        etSearch = findViewById(R.id.etSearchSubject);

        spinnerTeacher = findViewById(R.id.spinnerTeacher);

        btnSave = findViewById(R.id.btnSaveSubject);
        btnBack = findViewById(R.id.btnBack);

        subjectList = findViewById(R.id.subjectListContainer);

        btnBack.setOnClickListener(v -> finish());

        btnSave.setOnClickListener(v -> saveSubject());

        etSearch.addTextChangedListener(
                new android.text.TextWatcher() {

                    @Override
                    public void beforeTextChanged(
                            CharSequence s, int start,
                            int count, int after) {
                    }

                    @Override
                    public void onTextChanged(
                            CharSequence s, int start,
                            int before, int count) {

                        loadSubjects(s.toString());
                    }

                    @Override
                    public void afterTextChanged(
                            android.text.Editable s) {
                    }
                });

        loadTeachers();
        loadSubjects("");
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadTeachers();
        loadSubjects(etSearch == null
                ? "" : etSearch.getText().toString());
    }

    private void loadTeachers() {

        teacherIds.clear();
        teacherNames.clear();

        teacherIds.add(-1);
        teacherNames.add("Select Teacher");

        Cursor cursor = teacherDB.getAllTeachers();

        if (cursor != null) {

            while (cursor.moveToNext()) {

                teacherIds.add(cursor.getInt(0));

                String name = cursor.getString(1);
                String code = cursor.getString(2);

                teacherNames.add(name + " (" + code + ")");
            }

            cursor.close();
        }

        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_item,
                        teacherNames
                );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerTeacher.setAdapter(adapter);
    }

    private void saveSubject() {

        String name = etName.getText().toString().trim();
        String code = etCode.getText().toString().trim();

        if (name.isEmpty() || code.isEmpty()) {

            Toast.makeText(this,
                    "Enter subject name and code",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        int position = spinnerTeacher.getSelectedItemPosition();

        if (position < 0 || position >= teacherIds.size()
                || teacherIds.get(position) == -1) {

            Toast.makeText(this,
                    "Please add and select a teacher first",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        int teacherId = teacherIds.get(position);

        boolean result;

        if (selectedId == -1) {

            result = subjectDB.addSubject(
                    name, code, teacherId
            );

        } else {

            result = subjectDB.updateSubject(
                    selectedId, name, code, teacherId
            );
        }

        if (result) {

            Toast.makeText(this,
                    selectedId == -1
                            ? "Subject Added"
                            : "Subject Updated",
                    Toast.LENGTH_SHORT).show();

            clearFields();
            loadSubjects(etSearch.getText().toString());

        } else {

            Toast.makeText(this,
                    "Subject code already exists or save failed",
                    Toast.LENGTH_LONG).show();
        }
    }

    private void loadSubjects(String keyword) {

        subjectList.removeAllViews();

        HashMap<Integer, String> teacherMap =
                new HashMap<>();

        Cursor teachers = teacherDB.getAllTeachers();

        if (teachers != null) {

            while (teachers.moveToNext()) {
                teacherMap.put(
                        teachers.getInt(0),
                        teachers.getString(1)
                );
            }

            teachers.close();
        }

        Cursor cursor = keyword.trim().isEmpty()
                ? subjectDB.getAllSubjects()
                : subjectDB.searchSubjects(keyword.trim());

        if (cursor == null) return;

        if (cursor.getCount() == 0) {

            TextView empty = new TextView(this);
            empty.setText("No subjects found");
            empty.setTextSize(16);
            empty.setPadding(12, 20, 12, 20);

            subjectList.addView(empty);
        }

        while (cursor.moveToNext()) {

            int id = cursor.getInt(0);
            String name = cursor.getString(1);
            String code = cursor.getString(2);
            int teacherId = cursor.getInt(3);

            String teacherName =
                    teacherMap.containsKey(teacherId)
                            ? teacherMap.get(teacherId)
                            : "Teacher not found";

            addSubjectCard(
                    id, name, code, teacherId, teacherName
            );
        }

        cursor.close();
    }

    private void addSubjectCard(
            int id,
            String name,
            String code,
            int teacherId,
            String teacherName) {

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(16, 16, 16, 16);
        card.setBackgroundColor(0xFFEDE4FA);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        -1, -2
                );

        params.setMargins(0, 8, 0, 12);

        subjectList.addView(card, params);

        TextView details = new TextView(this);

        details.setText(
                "Subject: " + name +
                        "\nSubject Code: " + code +
                        "\nAssigned Teacher: " + teacherName
        );

        details.setTextColor(0xFF604681);
        details.setTextSize(16);

        card.addView(details);

        LinearLayout buttons = new LinearLayout(this);
        buttons.setGravity(Gravity.CENTER_VERTICAL);
        card.addView(buttons);

        Button edit = new Button(this);
        edit.setText("Edit");
        buttons.addView(edit);

        Button delete = new Button(this);
        delete.setText("Delete");
        buttons.addView(delete);

        edit.setOnClickListener(v -> {

            selectedId = id;

            etName.setText(name);
            etCode.setText(code);

            int position = teacherIds.indexOf(teacherId);

            if (position >= 0) {
                spinnerTeacher.setSelection(position);
            }

            btnSave.setText("Update Subject");
        });

        delete.setOnClickListener(v ->

                new AlertDialog.Builder(this)
                        .setTitle("Delete Subject")
                        .setMessage(
                                "Are you sure you want to delete this subject?"
                        )
                        .setPositiveButton("Delete",
                                (dialog, which) -> {

                                    subjectDB.deleteSubject(id);

                                    if (selectedId == id) {
                                        clearFields();
                                    }

                                    loadSubjects(
                                            etSearch.getText().toString()
                                    );

                                    Toast.makeText(this,
                                            "Subject Deleted",
                                            Toast.LENGTH_SHORT).show();
                                })
                        .setNegativeButton("Cancel", null)
                        .show()
        );
    }

    private void clearFields() {

        selectedId = -1;

        etName.setText("");
        etCode.setText("");

        spinnerTeacher.setSelection(0);

        btnSave.setText("Add Subject");
    }
}