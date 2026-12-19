package com.example.smartcampus;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.content.ContentValues;
import android.database.Cursor;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;

public class AssignmentsActivity extends Activity {

    EditText etTitle, etDescription, etDate, etTime;
    EditText etSearch, etStudentName;
    Button btnSave, btnSubmit;
    Spinner spinnerAssignment;
    LinearLayout assignmentList, studentRecordList;

    AssignmentDBHelper dbHelper;
    StudentDBHelper studentDB;

    int editingAssignmentId = -1;

    ArrayList<Integer> assignmentIds = new ArrayList<>();
    ArrayList<String> assignmentTitles = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_assignments);

        dbHelper = new AssignmentDBHelper(this);
        studentDB = new StudentDBHelper(this);

        etTitle = findViewById(R.id.etAssignmentTitle);
        etDescription = findViewById(R.id.etAssignmentDescription);
        etDate = findViewById(R.id.etDueDate);
        etTime = findViewById(R.id.etDueTime);

        etSearch = findViewById(R.id.etSearchAssignment);
        etStudentName = findViewById(R.id.etStudentSubmissionName);

        btnSave = findViewById(R.id.btnSaveAssignment);
        btnSubmit = findViewById(R.id.btnSubmitAssignment);

        spinnerAssignment = findViewById(R.id.spinnerSubmitAssignment);

        assignmentList = findViewById(R.id.assignmentListContainer);
        studentRecordList = findViewById(R.id.mySubmissionList);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        btnSave.setOnClickListener(v -> saveAssignment());
        btnSubmit.setOnClickListener(v -> markCompleted());

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start,
                                          int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start,
                                      int before, int count) {
                loadAssignments(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        loadAssignments("");
        loadAssignmentSpinner();
        loadStudentRecords();
    }

    private boolean isRegisteredStudent(String studentName) {

        Cursor cursor = studentDB.getReadableDatabase().rawQuery(
                "SELECT id FROM students WHERE TRIM(name) = TRIM(?) COLLATE NOCASE",
                new String[]{studentName.trim()}
        );

        boolean exists = cursor.moveToFirst();
        cursor.close();

        return exists;
    }

    private void saveAssignment() {

        String title = etTitle.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String date = etDate.getText().toString().trim();
        String time = etTime.getText().toString().trim();

        if (title.isEmpty() || description.isEmpty()
                || date.isEmpty() || time.isEmpty()) {

            Toast.makeText(this, "Please fill all fields",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (editingAssignmentId == -1) {

            dbHelper.addAssignment(
                    title, description, date, time, "Pending"
            );

            Toast.makeText(this, "Assignment added",
                    Toast.LENGTH_SHORT).show();

        } else {

            dbHelper.updateAssignment(
                    editingAssignmentId,
                    title, description, date, time, "Pending"
            );

            editingAssignmentId = -1;
            btnSave.setText("Add Assignment");

            Toast.makeText(this, "Assignment updated",
                    Toast.LENGTH_SHORT).show();
        }

        clearFields();
        loadAssignments("");
        loadAssignmentSpinner();
    }

    private void loadAssignments(String searchText) {

        assignmentList.removeAllViews();

        Cursor cursor = dbHelper.getAllAssignments();

        while (cursor.moveToNext()) {

            int id = cursor.getInt(0);
            String title = cursor.getString(1);
            String description = cursor.getString(2);
            String date = cursor.getString(3);
            String time = cursor.getString(4);
            String status = cursor.getString(5);

            if (!title.toLowerCase().contains(
                    searchText.toLowerCase())) {
                continue;
            }

            addAssignmentCard(
                    id, title, description, date, time, status
            );
        }

        cursor.close();
    }

    private void addAssignmentCard(
            int id, String title, String description,
            String date, String time, String status) {

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(25, 20, 25, 20);
        card.setBackgroundColor(0xFFF0E9FF);

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        cardParams.setMargins(0, 8, 0, 12);
        card.setLayoutParams(cardParams);

        TextView details = new TextView(this);
        details.setText(
                "Assignment: " + title +
                        "\nDescription: " + description +
                        "\nDue Date: " + date +
                        "\nDue Time: " + time +
                        "\nStatus: " + status
        );
        details.setTextSize(16);
        details.setTextColor(0xFF30234A);

        card.addView(details);

        Button editButton = new Button(this);
        editButton.setText("Edit");

        editButton.setOnClickListener(v -> {

            editingAssignmentId = id;

            etTitle.setText(title);
            etDescription.setText(description);
            etDate.setText(date);
            etTime.setText(time);

            btnSave.setText("Update Assignment");
        });

        card.addView(editButton);

        Button deleteButton = new Button(this);
        deleteButton.setText("Delete");

        deleteButton.setOnClickListener(v -> {

            new AlertDialog.Builder(this)
                    .setTitle("Delete Assignment")
                    .setMessage("Are you sure you want to delete this assignment?")
                    .setPositiveButton("Delete", (dialog, which) -> {

                        dbHelper.deleteAssignment(id);

                        loadAssignments(etSearch.getText().toString());
                        loadAssignmentSpinner();
                        loadStudentRecords();

                        Toast.makeText(this, "Assignment deleted",
                                Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });

        card.addView(deleteButton);
        assignmentList.addView(card);
    }

    private void loadAssignmentSpinner() {

        assignmentIds.clear();
        assignmentTitles.clear();

        Cursor cursor = dbHelper.getAllAssignments();

        while (cursor.moveToNext()) {
            assignmentIds.add(cursor.getInt(0));
            assignmentTitles.add(cursor.getString(1));
        }

        cursor.close();

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                assignmentTitles
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerAssignment.setAdapter(adapter);
    }

    private void markCompleted() {

        String studentName = etStudentName.getText().toString().trim();

        if (studentName.isEmpty()) {
            etStudentName.setError("Enter student name");
            return;
        }

        if (!isRegisteredStudent(studentName)) {
            Toast.makeText(this,
                    "Student is not registered. Register student first.",
                    Toast.LENGTH_LONG).show();
            return;
        }

        int position = spinnerAssignment.getSelectedItemPosition();

        if (position < 0 || position >= assignmentIds.size()) {
            Toast.makeText(this, "Please add an assignment first",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        int assignmentId = assignmentIds.get(position);

        dbHelper.markAssignmentCompleted(assignmentId, studentName);

        etStudentName.setText("");

        Toast.makeText(this, "Task marked as Completed",
                Toast.LENGTH_SHORT).show();

        loadStudentRecords();
    }

    private void loadStudentRecords() {

        studentRecordList.removeAllViews();

        Cursor cursor = dbHelper.getAllSubmissions();

        while (cursor.moveToNext()) {

            int recordId = cursor.getInt(
                    cursor.getColumnIndexOrThrow("id"));

            int assignmentId = cursor.getInt(
                    cursor.getColumnIndexOrThrow("assignment_id"));

            String studentName = cursor.getString(
                    cursor.getColumnIndexOrThrow("student_name"));

            String status = cursor.getString(
                    cursor.getColumnIndexOrThrow("status"));

            String marks = cursor.getString(
                    cursor.getColumnIndexOrThrow("marks"));

            String feedback = cursor.getString(
                    cursor.getColumnIndexOrThrow("feedback"));

            String assignmentTitle = "Assignment";

            Cursor assignments = dbHelper.getAllAssignments();

            while (assignments.moveToNext()) {

                if (assignments.getInt(0) == assignmentId) {
                    assignmentTitle = assignments.getString(1);
                    break;
                }
            }

            assignments.close();

            addCompletionRecord(
                    recordId,
                    assignmentId,
                    studentName,
                    assignmentTitle,
                    status,
                    marks,
                    feedback
            );
        }

        cursor.close();
    }
    private void addCompletionRecord(
            int recordId,
            int assignmentId,
            String studentName,
            String assignmentTitle,
            String status,
            String marks,
            String feedback) {

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(22, 18, 22, 18);
        card.setBackgroundColor(0xFFF0E9FF);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        params.setMargins(0, 8, 0, 12);
        card.setLayoutParams(params);

        TextView details = new TextView(this);

        details.setText(
                "Student: " + studentName +
                        "\nAssignment: " + assignmentTitle +
                        "\nStatus: " + status +
                        "\nMarks: " + (marks == null || marks.isEmpty()
                        ? "Not added" : marks) +
                        "\nFeedback: " + (feedback == null || feedback.isEmpty()
                        ? "No feedback" : feedback)
        );

        details.setTextSize(16);
        details.setTextColor(0xFF30234A);

        card.addView(details);

        if ("Submitted".equalsIgnoreCase(status)
                || "Checked".equalsIgnoreCase(status)) {

            Button checkButton = new Button(this);
            checkButton.setText("Check / Add Marks");

            checkButton.setOnClickListener(v ->
                    showMarksDialog(recordId, marks, feedback)
            );

            card.addView(checkButton);
        }

        Button editButton = new Button(this);
        editButton.setText("Edit");

        editButton.setOnClickListener(v ->
                showEditCompletionDialog(
                        recordId, assignmentId, studentName
                )
        );

        card.addView(editButton);

        Button deleteButton = new Button(this);
        deleteButton.setText("Delete");

        deleteButton.setOnClickListener(v -> {

            new AlertDialog.Builder(this)
                    .setTitle("Delete Record")
                    .setMessage("Delete this completion record?")
                    .setPositiveButton("Delete", (dialog, which) -> {

                        dbHelper.getWritableDatabase().delete(
                                "assignment_submissions",
                                "id=?",
                                new String[]{String.valueOf(recordId)}
                        );

                        loadStudentRecords();

                        Toast.makeText(this, "Record deleted",
                                Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });

        card.addView(deleteButton);

        studentRecordList.addView(card);
    }

    private void showMarksDialog(
            int recordId,
            String oldMarks,
            String oldFeedback) {

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(30, 20, 30, 10);

        TextView marksLabel = new TextView(this);
        marksLabel.setText("Marks");

        EditText etMarks = new EditText(this);
        etMarks.setHint("Enter marks (e.g. 18/20)");

        if (oldMarks != null) {
            etMarks.setText(oldMarks);
        }

        TextView feedbackLabel = new TextView(this);
        feedbackLabel.setText("Feedback");

        EditText etFeedback = new EditText(this);
        etFeedback.setHint("Enter feedback");
        etFeedback.setMinLines(2);

        if (oldFeedback != null) {
            etFeedback.setText(oldFeedback);
        }

        layout.addView(marksLabel);
        layout.addView(etMarks);
        layout.addView(feedbackLabel);
        layout.addView(etFeedback);

        new AlertDialog.Builder(this)
                .setTitle("Check Assignment")
                .setView(layout)
                .setPositiveButton("Save Result", (dialog, which) -> {

                    String marks = etMarks.getText().toString().trim();
                    String feedback = etFeedback.getText().toString().trim();

                    if (marks.isEmpty()) {
                        Toast.makeText(this,
                                "Please enter marks",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }

                    dbHelper.updateSubmissionFeedback(
                            recordId,
                            marks,
                            feedback
                    );

                    Toast.makeText(this,
                            "Marks and feedback saved",
                            Toast.LENGTH_SHORT).show();

                    loadStudentRecords();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showEditCompletionDialog(
            int recordId,
            int oldAssignmentId,
            String oldStudentName) {

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(30, 20, 30, 10);

        Spinner studentSpinner = new Spinner(this);
        Spinner assignmentEditSpinner = new Spinner(this);

        ArrayList<String> studentNames = new ArrayList<>();
        ArrayList<Integer> studentIds = new ArrayList<>();

        Cursor students = studentDB.getAllStudents();

        while (students.moveToNext()) {
            studentIds.add(students.getInt(0));
            studentNames.add(students.getString(1));
        }

        students.close();

        ArrayAdapter<String> studentAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                studentNames
        );

        studentAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        studentSpinner.setAdapter(studentAdapter);

        int studentPosition = studentNames.indexOf(oldStudentName);

        if (studentPosition >= 0) {
            studentSpinner.setSelection(studentPosition);
        }

        ArrayList<Integer> editAssignmentIds = new ArrayList<>();
        ArrayList<String> editAssignmentTitles = new ArrayList<>();

        Cursor assignments = dbHelper.getAllAssignments();

        while (assignments.moveToNext()) {
            editAssignmentIds.add(assignments.getInt(0));
            editAssignmentTitles.add(assignments.getString(1));
        }

        assignments.close();

        ArrayAdapter<String> assignmentAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                editAssignmentTitles
        );

        assignmentAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        assignmentEditSpinner.setAdapter(assignmentAdapter);

        int assignmentPosition =
                editAssignmentIds.indexOf(oldAssignmentId);

        if (assignmentPosition >= 0) {
            assignmentEditSpinner.setSelection(assignmentPosition);
        }

        TextView studentLabel = new TextView(this);
        studentLabel.setText("Select Student");

        TextView assignmentLabel = new TextView(this);
        assignmentLabel.setText("Select Assignment");

        layout.addView(studentLabel);
        layout.addView(studentSpinner);
        layout.addView(assignmentLabel);
        layout.addView(assignmentEditSpinner);

        new AlertDialog.Builder(this)
                .setTitle("Edit Completion Record")
                .setView(layout)
                .setPositiveButton("Update", (dialog, which) -> {

                    int selectedStudent =
                            studentSpinner.getSelectedItemPosition();

                    int selectedAssignment =
                            assignmentEditSpinner.getSelectedItemPosition();

                    if (selectedStudent < 0 || selectedAssignment < 0) {
                        Toast.makeText(this,
                                "Select student and assignment",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }

                    String newStudentName =
                            studentNames.get(selectedStudent);

                    int newAssignmentId =
                            editAssignmentIds.get(selectedAssignment);

                    ContentValues values = new ContentValues();

                    values.put("student_name", newStudentName);
                    values.put("assignment_id", newAssignmentId);

                    dbHelper.getWritableDatabase().update(
                            "assignment_submissions",
                            values,
                            "id=?",
                            new String[]{String.valueOf(recordId)}
                    );

                    loadStudentRecords();

                    Toast.makeText(this, "Record updated",
                            Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void clearFields() {

        etTitle.setText("");
        etDescription.setText("");
        etDate.setText("");
        etTime.setText("");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (dbHelper != null) {
            dbHelper.close();
        }

        if (studentDB != null) {
            studentDB.close();
        }
    }
}