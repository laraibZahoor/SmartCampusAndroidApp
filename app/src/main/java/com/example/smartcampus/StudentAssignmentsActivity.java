package com.example.smartcampus;

import android.app.AlertDialog;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class StudentAssignmentsActivity extends AppCompatActivity {

    EditText etStudentName;
    Spinner spinnerAssignment;

    Button btnBack, btnChooseFile, btnSubmit;

    TextView tvSelectedFile;

    LinearLayout assignmentList, submissionList;

    AssignmentDBHelper dbHelper;

    ArrayList<Integer> assignmentIds = new ArrayList<>();

    Uri selectedFileUri = null;
    String selectedFileName = "";

    ActivityResultLauncher<String[]> filePickerLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_student_assignments);

        filePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.OpenDocument(),
                uri -> {

                    if (uri != null) {

                        selectedFileUri = uri;
                        selectedFileName = getFileName(uri);

                        try {
                            getContentResolver().takePersistableUriPermission(
                                    uri,
                                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                            );
                        } catch (Exception ignored) {
                        }

                        tvSelectedFile.setText(
                                "Selected File: " + selectedFileName
                        );

                        Toast.makeText(
                                this,
                                "File selected successfully",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                }
        );

        dbHelper = new AssignmentDBHelper(this);

        btnBack = findViewById(R.id.btnBack);
        btnChooseFile = findViewById(R.id.btnChooseFile);
        btnSubmit = findViewById(R.id.btnSubmitAssignment);

        etStudentName = findViewById(R.id.etStudentSubmissionName);

        spinnerAssignment =
                findViewById(R.id.spinnerSubmitAssignment);

        tvSelectedFile = findViewById(R.id.tvSelectedFile);

        assignmentList =
                findViewById(R.id.studentAssignmentList);

        submissionList =
                findViewById(R.id.mySubmissionList);

        btnBack.setOnClickListener(v -> finish());

        btnChooseFile.setOnClickListener(v -> openFilePicker());

        btnSubmit.setOnClickListener(v -> submitAssignment());

        loadAssignments();

        handleSharedFile(getIntent());
    }

    // OPEN FILE PICKER

    private void openFilePicker() {

        String[] mimeTypes = {
                "application/pdf",
                "application/msword",
                "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                "image/*"
        };

        filePickerLauncher.launch(mimeTypes);
    }

    // RECEIVE SHARED FILE

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);

        setIntent(intent);

        handleSharedFile(intent);
    }

    private void handleSharedFile(Intent intent) {

        if (intent == null ||
                !Intent.ACTION_SEND.equals(intent.getAction())) {
            return;
        }

        Uri uri = intent.getParcelableExtra(Intent.EXTRA_STREAM);

        if (uri != null) {

            selectedFileUri = uri;
            selectedFileName = getFileName(uri);

            tvSelectedFile.setText(
                    "Selected File: " + selectedFileName
            );
        }
    }

    // GET FILE NAME

    private String getFileName(Uri uri) {

        String name = "Assignment File";

        Cursor cursor = null;

        try {

            cursor = getContentResolver().query(
                    uri,
                    null,
                    null,
                    null,
                    null
            );

            if (cursor != null && cursor.moveToFirst()) {

                int index = cursor.getColumnIndex(
                        OpenableColumns.DISPLAY_NAME
                );

                if (index >= 0) {

                    String value = cursor.getString(index);

                    if (value != null) {
                        name = value;
                    }
                }
            }

        } catch (Exception ignored) {

        } finally {

            if (cursor != null) {
                cursor.close();
            }
        }

        return name;
    }

    // LOAD ASSIGNMENTS

    private void loadAssignments() {

        assignmentList.removeAllViews();

        assignmentIds.clear();

        ArrayList<String> titles = new ArrayList<>();

        Cursor cursor = dbHelper.getAllAssignments();

        if (cursor != null) {

            while (cursor.moveToNext()) {

                int id = cursor.getInt(0);

                String title = cursor.getString(1);
                String description = cursor.getString(2);
                String date = cursor.getString(3);
                String time = cursor.getString(4);

                if (description == null) description = "";
                if (date == null) date = "";
                if (time == null) time = "";

                assignmentIds.add(id);
                titles.add(title);

                addAssignmentCard(
                        title,
                        description,
                        date,
                        time
                );
            }

            cursor.close();
        }

        if (titles.isEmpty()) {

            titles.add("No assignments available");

            addMessage(
                    assignmentList,
                    "No assignments posted yet."
            );
        }

        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_item,
                        titles
                );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerAssignment.setAdapter(adapter);

        loadMySubmissions();
    }

    // ASSIGNMENT CARD

    private void addAssignmentCard(
            String title,
            String description,
            String date,
            String time) {

        LinearLayout card = createCard();

        TextView details = new TextView(this);

        details.setText(
                title +
                        "\n\nDescription: " + description +
                        "\nDue Date: " + date +
                        "\nDue Time: " + time
        );

        details.setTextColor(Color.rgb(65, 48, 85));
        details.setTextSize(15);
        details.setTypeface(null, Typeface.BOLD);

        card.addView(details);

        assignmentList.addView(card);
    }

    // SUBMIT ASSIGNMENT

    private void submitAssignment() {

        String studentName =
                etStudentName.getText().toString().trim();

        if (studentName.isEmpty()) {

            etStudentName.setError("Enter student name");
            return;
        }

        if (assignmentIds.isEmpty()) {

            Toast.makeText(
                    this,
                    "No assignment available",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        if (selectedFileUri == null) {

            Toast.makeText(
                    this,
                    "Please attach a file",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        int position =
                spinnerAssignment.getSelectedItemPosition();

        if (position < 0 ||
                position >= assignmentIds.size()) {

            Toast.makeText(
                    this,
                    "Select an assignment",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        int assignmentId = assignmentIds.get(position);

        boolean result = dbHelper.submitAssignment(
                assignmentId,
                studentName,
                selectedFileName,
                selectedFileUri.toString()
        );

        if (result) {

            Toast.makeText(
                    this,
                    "Assignment Submitted Successfully",
                    Toast.LENGTH_LONG
            ).show();

            selectedFileUri = null;
            selectedFileName = "";

            tvSelectedFile.setText("No file selected");

            loadMySubmissions();

        } else {

            Toast.makeText(
                    this,
                    "Submission failed",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    // LOAD MY SUBMISSIONS

    private void loadMySubmissions() {

        submissionList.removeAllViews();

        String studentName =
                etStudentName.getText().toString().trim();

        if (studentName.isEmpty()) {

            addMessage(
                    submissionList,
                    "Enter your name to view submissions."
            );

            return;
        }

        Cursor cursor = dbHelper.getAllSubmissions();

        int count = 0;

        if (cursor != null) {

            while (cursor.moveToNext()) {

                int submissionId = cursor.getInt(0);

                String name = cursor.getString(2);

                if (name != null &&
                        name.equalsIgnoreCase(studentName)) {

                    String fileName = cursor.getString(3);
                    String fileUri = cursor.getString(4);
                    String date = cursor.getString(5);
                    String status = cursor.getString(6);
                    String marks = cursor.getString(7);
                    String feedback = cursor.getString(8);

                    addSubmissionCard(
                            submissionId,
                            studentName,
                            fileName,
                            fileUri,
                            date,
                            status,
                            marks,
                            feedback
                    );

                    count++;
                }
            }

            cursor.close();
        }

        if (count == 0) {

            addMessage(
                    submissionList,
                    "No submissions found."
            );
        }
    }

    // SUBMISSION CARD

    private void addSubmissionCard(
            int submissionId,
            String studentName,
            String fileName,
            String fileUri,
            String date,
            String status,
            String marks,
            String feedback) {

        LinearLayout card = createCard();

        TextView details = new TextView(this);

        details.setText(
                "File: " + fileName +
                        "\nSubmitted: " + date +
                        "\nStatus: " + status +
                        "\nMarks: " +
                        (marks == null ? "Not checked" : marks) +
                        "\nFeedback: " +
                        (feedback == null ? "No feedback" : feedback)
        );

        details.setTextColor(Color.rgb(65, 48, 85));
        details.setTextSize(14);

        card.addView(details);

        Button open = new Button(this);

        open.setText("Open Submitted File");
        open.setTextColor(Color.WHITE);

        open.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(
                        Color.rgb(121, 82, 170)
                )
        );

        card.addView(open);

        open.setOnClickListener(v -> {

            try {

                Uri uri = Uri.parse(fileUri);

                Intent intent = new Intent(Intent.ACTION_VIEW);

                intent.setDataAndType(
                        uri,
                        getMimeType(fileName)
                );

                intent.addFlags(
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                );

                startActivity(
                        Intent.createChooser(
                                intent,
                                "Open Assignment File"
                        )
                );

            } catch (Exception e) {

                Toast.makeText(
                        this,
                        "Unable to open file",
                        Toast.LENGTH_SHORT
                ).show();
            }
        });

        // DELETE ONLY PENDING SUBMISSIONS

        boolean canDelete =
                "Submitted".equalsIgnoreCase(status) &&
                        (marks == null || marks.trim().isEmpty()) &&
                        (feedback == null || feedback.trim().isEmpty());

        if (canDelete) {

            Button delete = new Button(this);

            delete.setText("Delete Submission");
            delete.setTextColor(Color.WHITE);

            delete.setBackgroundTintList(
                    android.content.res.ColorStateList.valueOf(
                            Color.rgb(190, 65, 75)
                    )
            );

            card.addView(delete);

            delete.setOnClickListener(v -> {

                new AlertDialog.Builder(this)
                        .setTitle("Delete Submission")
                        .setMessage(
                                "Are you sure you want to delete this submission?"
                        )
                        .setPositiveButton("Yes", (dialog, which) -> {

                            boolean result =
                                    dbHelper.deletePendingSubmission(
                                            submissionId,
                                            studentName
                                    );

                            if (result) {

                                Toast.makeText(
                                        this,
                                        "Submission deleted successfully",
                                        Toast.LENGTH_SHORT
                                ).show();

                                loadMySubmissions();

                            } else {

                                Toast.makeText(
                                        this,
                                        "Unable to delete this submission",
                                        Toast.LENGTH_SHORT
                                ).show();
                            }
                        })
                        .setNegativeButton("Cancel", (dialog, which) ->
                                dialog.dismiss())
                        .show();
            });
        }

        submissionList.addView(card);
    }

    // FILE TYPE

    private String getMimeType(String fileName) {

        String name = fileName.toLowerCase();

        if (name.endsWith(".pdf")) {
            return "application/pdf";
        }

        if (name.endsWith(".doc")) {
            return "application/msword";
        }

        if (name.endsWith(".docx")) {
            return "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
        }

        if (name.endsWith(".png")) {
            return "image/png";
        }

        if (name.endsWith(".jpg") ||
                name.endsWith(".jpeg")) {
            return "image/jpeg";
        }

        return "/";
    }

    // CREATE CARD

    private LinearLayout createCard() {

        LinearLayout card = new LinearLayout(this);

        card.setOrientation(LinearLayout.VERTICAL);

        card.setPadding(18, 18, 18, 18);

        GradientDrawable background =
                new GradientDrawable();

        background.setColor(Color.WHITE);
        background.setCornerRadius(20);

        background.setStroke(
                2,
                Color.rgb(225, 215, 240)
        );

        card.setBackground(background);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );

        params.setMargins(0, 0, 0, 15);

        card.setLayoutParams(params);

        return card;
    }

    // EMPTY MESSAGE

    private void addMessage(
            LinearLayout layout,
            String message) {

        TextView text = new TextView(this);

        text.setText(message);
        text.setTextColor(Color.GRAY);
        text.setTextSize(14);
        text.setGravity(Gravity.CENTER);

        text.setPadding(15, 25, 15, 25);

        layout.addView(text);
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (dbHelper != null && etStudentName != null) {
            loadAssignments();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (dbHelper != null) {
            dbHelper.close();
        }
    }
}