package com.example.smartcampus;

import android.app.AlertDialog;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class ExamsActivity extends AppCompatActivity {

    EditText etSubject, etDate, etTime, etRoom, etMarks;
    EditText etPreparationSubject, etTopics;
    EditText etStudentName, etQuestion, etQuestionSubject;
    EditText etTeacherReplyName, etTeacherReplySubject;

    Spinner spExamType;

    Button btnBack, btnSaveExam, btnSaveTopics;
    Button btnSendQuestion, btnToggleTeacherPanel;
    Button btnLoadTeacherQuestions;

    LinearLayout examListContainer;
    LinearLayout topicsListContainer;
    LinearLayout questionsListContainer;
    LinearLayout teacherQuestionsListContainer;
    LinearLayout teacherReplyPanel;

    ExamDBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_exams);

        dbHelper = new ExamDBHelper(this);

        etSubject = findViewById(R.id.etExamSubject);
        etDate = findViewById(R.id.etExamDate);
        etTime = findViewById(R.id.etExamTime);
        etRoom = findViewById(R.id.etExamRoom);
        etMarks = findViewById(R.id.etExamMarks);

        spExamType = findViewById(R.id.spExamType);

        etPreparationSubject = findViewById(R.id.etPreparationSubject);
        etTopics = findViewById(R.id.etPreparationTopics);

        etStudentName = findViewById(R.id.etQuestionStudent);
        etQuestionSubject = findViewById(R.id.etQuestionSubject);
        etQuestion = findViewById(R.id.etQuestion);

        etTeacherReplyName = findViewById(R.id.etTeacherReplyName);
        etTeacherReplySubject = findViewById(R.id.etTeacherReplySubject);

        btnBack = findViewById(R.id.btnExamBack);
        btnSaveExam = findViewById(R.id.btnSaveExam);
        btnSaveTopics = findViewById(R.id.btnSaveTopics);
        btnSendQuestion = findViewById(R.id.btnSendQuestion);
        btnToggleTeacherPanel = findViewById(R.id.btnToggleTeacherPanel);
        btnLoadTeacherQuestions = findViewById(R.id.btnLoadTeacherQuestions);

        examListContainer = findViewById(R.id.examListContainer);
        topicsListContainer = findViewById(R.id.topicsListContainer);
        questionsListContainer = findViewById(R.id.questionsListContainer);
        teacherQuestionsListContainer =
                findViewById(R.id.teacherQuestionsListContainer);
        teacherReplyPanel = findViewById(R.id.teacherReplyPanel);

        String[] examTypes = {
                "Mid Term",
                "Final Term",
                "Quiz",
                "Assignment",
                "Practical"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                examTypes
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spExamType.setAdapter(adapter);

        btnBack.setOnClickListener(v -> finish());
        btnSaveExam.setOnClickListener(v -> saveExam());
        btnSaveTopics.setOnClickListener(v -> saveTopics());
        btnSendQuestion.setOnClickListener(v -> sendQuestion());

        btnToggleTeacherPanel.setOnClickListener(v -> {
            if (teacherReplyPanel.getVisibility() == View.VISIBLE) {
                teacherReplyPanel.setVisibility(View.GONE);
            } else {
                teacherReplyPanel.setVisibility(View.VISIBLE);
            }
        });

        btnLoadTeacherQuestions.setOnClickListener(
                v -> loadTeacherQuestions()
        );

        loadExams();
        loadTopics();
        loadQuestions();
    }

    // SAVE EXAM
    private void saveExam() {

        String subject = etSubject.getText().toString().trim();
        String type = spExamType.getSelectedItem().toString();
        String date = etDate.getText().toString().trim();
        String time = etTime.getText().toString().trim();
        String room = etRoom.getText().toString().trim();
        String marks = etMarks.getText().toString().trim();

        if (subject.isEmpty() || date.isEmpty() || time.isEmpty()) {
            Toast.makeText(this,
                    "Please enter subject, date and time",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("subject", subject);
        values.put("exam_type", type);
        values.put("exam_date", date);
        values.put("exam_time", time);
        values.put("room", room);
        values.put("marks", marks);

        long result = db.insert("exams", null, values);

        if (result != -1) {
            Toast.makeText(this,
                    "Exam saved successfully",
                    Toast.LENGTH_SHORT).show();
            clearExamFields();
            loadExams();
        } else {
            Toast.makeText(this,
                    "Unable to save exam",
                    Toast.LENGTH_SHORT).show();
        }
    }

    // LOAD EXAMS
    private void loadExams() {

        examListContainer.removeAllViews();

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM exams ORDER BY id DESC",
                null
        );

        if (cursor.getCount() == 0) {
            addEmptyMessage(examListContainer, "No exams added yet");
        }

        while (cursor.moveToNext()) {

            int id = cursor.getInt(
                    cursor.getColumnIndexOrThrow("id")
            );

            String subject = cursor.getString(
                    cursor.getColumnIndexOrThrow("subject")
            );
            String type = cursor.getString(
                    cursor.getColumnIndexOrThrow("exam_type")
            );
            String date = cursor.getString(
                    cursor.getColumnIndexOrThrow("exam_date")
            );
            String time = cursor.getString(
                    cursor.getColumnIndexOrThrow("exam_time")
            );
            String room = cursor.getString(
                    cursor.getColumnIndexOrThrow("room")
            );
            String marks = cursor.getString(
                    cursor.getColumnIndexOrThrow("marks")
            );

            LinearLayout card = createCard();

            TextView details = createText(
                    "Subject: " + subject +
                            "\nExam: " + type +
                            "\nDate: " + date +
                            "\nTime: " + time +
                            "\nRoom: " + room +
                            "\nMarks: " + marks
            );

            card.addView(details);

            Button deleteButton = createButton("Delete");

            deleteButton.setOnClickListener(v ->
                    new AlertDialog.Builder(this)
                            .setTitle("Delete Exam")
                            .setMessage("Are you sure you want to delete this exam?")
                            .setPositiveButton("Delete", (dialog, which) -> {
                                db.delete(
                                        "exams",
                                        "id=?",
                                        new String[]{String.valueOf(id)}
                                );
                                loadExams();
                                Toast.makeText(this,
                                        "Exam deleted",
                                        Toast.LENGTH_SHORT).show();
                            })
                            .setNegativeButton("Cancel", null)
                            .show()
            );

            card.addView(deleteButton);
            examListContainer.addView(card);
        }

        cursor.close();
    }

    // SAVE PREPARATION TOPICS
    private void saveTopics() {

        String subject = etPreparationSubject.getText().toString().trim();
        String topics = etTopics.getText().toString().trim();

        if (subject.isEmpty() || topics.isEmpty()) {
            Toast.makeText(this,
                    "Enter subject and preparation topics",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("subject", subject);
        values.put("topics", topics);

        long result = db.insert("preparation_topics", null, values);

        if (result != -1) {
            Toast.makeText(this,
                    "Preparation topics saved",
                    Toast.LENGTH_SHORT).show();

            etPreparationSubject.setText("");
            etTopics.setText("");
            loadTopics();
        } else {
            Toast.makeText(this,
                    "Unable to save topics",
                    Toast.LENGTH_SHORT).show();
        }
    }

    // LOAD PREPARATION TOPICS
    private void loadTopics() {

        topicsListContainer.removeAllViews();

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM preparation_topics ORDER BY id DESC",
                null
        );

        if (cursor.getCount() == 0) {
            addEmptyMessage(
                    topicsListContainer,
                    "No preparation topics added yet"
            );
        }

        while (cursor.moveToNext()) {

            int id = cursor.getInt(
                    cursor.getColumnIndexOrThrow("id")
            );

            String subject = cursor.getString(
                    cursor.getColumnIndexOrThrow("subject")
            );
            String topics = cursor.getString(
                    cursor.getColumnIndexOrThrow("topics")
            );

            LinearLayout card = createCard();

            TextView details = createText(
                    "Subject: " + subject +
                            "\nPreparation Topics:\n" + topics
            );

            card.addView(details);

            Button deleteButton = createButton("Delete");

            deleteButton.setOnClickListener(v ->
                    new AlertDialog.Builder(this)
                            .setTitle("Delete Topics")
                            .setMessage("Delete these preparation topics?")
                            .setPositiveButton("Delete", (dialog, which) -> {
                                db.delete(
                                        "preparation_topics",
                                        "id=?",
                                        new String[]{String.valueOf(id)}
                                );
                                loadTopics();
                            })
                            .setNegativeButton("Cancel", null)
                            .show()
            );

            card.addView(deleteButton);
            topicsListContainer.addView(card);
        }

        cursor.close();
    }

    // SEND STUDENT QUESTION
    private void sendQuestion() {

        String student = etStudentName.getText().toString().trim();
        String subject = etQuestionSubject.getText().toString().trim();
        String question = etQuestion.getText().toString().trim();

        if (student.isEmpty() || subject.isEmpty() || question.isEmpty()) {
            Toast.makeText(this,
                    "Please fill all question fields",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        boolean sent = dbHelper.sendQuestion(student, subject, question);

        if (sent) {
            Toast.makeText(this,
                    "Question sent to assigned teacher",
                    Toast.LENGTH_SHORT).show();

            etStudentName.setText("");
            etQuestionSubject.setText("");
            etQuestion.setText("");

            loadQuestions();
        } else {
            Toast.makeText(this,
                    "No teacher assigned to this subject",
                    Toast.LENGTH_LONG).show();
        }
    }

    // LOAD ALL STUDENT QUESTIONS AND REPLIES
    private void loadQuestions() {

        questionsListContainer.removeAllViews();

        Cursor cursor = dbHelper.getAllQuestions();

        if (cursor == null) {
            addEmptyMessage(questionsListContainer, "Unable to load questions");
            return;
        }

        if (cursor.getCount() == 0) {
            addEmptyMessage(questionsListContainer, "No questions asked yet");
        }

        while (cursor.moveToNext()) {

            int questionId = cursor.getInt(
                    cursor.getColumnIndexOrThrow("id")
            );

            String student = cursor.getString(
                    cursor.getColumnIndexOrThrow("student_name")
            );
            String subject = cursor.getString(
                    cursor.getColumnIndexOrThrow("subject")
            );
            String question = cursor.getString(
                    cursor.getColumnIndexOrThrow("question")
            );
            String reply = cursor.getString(
                    cursor.getColumnIndexOrThrow("reply")
            );

            LinearLayout card = createCard();

            TextView details = createText(
                    "Student: " + student +
                            "\nSubject: " + subject +
                            "\nQuestion: " + question +
                            "\n\nTeacher Reply: " +
                            (reply == null || reply.isEmpty()
                                    ? "Waiting for teacher reply"
                                    : reply)
            );

            card.addView(details);

            Button deleteButton = createDeleteButton();

            deleteButton.setOnClickListener(v ->
                    showStudentDeleteDialog(questionId)
            );

            card.addView(deleteButton);
            questionsListContainer.addView(card);
        }

        cursor.close();
    }

    // STUDENT DELETE CONFIRMATION
    private void showStudentDeleteDialog(int questionId) {

        EditText nameInput = new EditText(this);
        nameInput.setHint("Enter your question name");
        nameInput.setSingleLine(true);

        new AlertDialog.Builder(this)
                .setTitle("Delete Your Question")
                .setMessage("Enter the same student name used when sending this question.")
                .setView(nameInput)
                .setPositiveButton("Continue", (dialog, which) -> {

                    String studentName = nameInput.getText()
                            .toString().trim();

                    if (studentName.isEmpty()) {
                        Toast.makeText(this,
                                "Please enter your name",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }

                    new AlertDialog.Builder(this)
                            .setTitle("Confirm Delete")
                            .setMessage("Delete this question and its teacher reply?")
                            .setPositiveButton("Delete", (d, w) -> {

                                boolean deleted =
                                        dbHelper.deleteStudentQuestion(
                                                questionId, studentName);

                                if (deleted) {
                                    Toast.makeText(this,
                                            "Question deleted",
                                            Toast.LENGTH_SHORT).show();
                                } else {
                                    Toast.makeText(this,
                                            "Name does not match. Question not deleted.",
                                            Toast.LENGTH_LONG).show();
                                }

                                loadQuestions();
                            })
                            .setNegativeButton("Cancel", null)
                            .show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
    // LOAD QUESTIONS FOR ASSIGNED TEACHER
    private void loadTeacherQuestions() {

        teacherQuestionsListContainer.removeAllViews();

        String subject = etTeacherReplySubject.getText()
                .toString().trim();

        if (subject.isEmpty()) {
            addEmptyMessage(
                    teacherQuestionsListContainer,
                    "Enter your assigned subject first"
            );
            return;
        }

        int teacherId = dbHelper.getAssignedTeacherId(subject);

        if (teacherId == -1) {
            addEmptyMessage(
                    teacherQuestionsListContainer,
                    "No teacher assigned to this subject"
            );
            return;
        }

        Cursor cursor = dbHelper.getQuestionsForTeacher(teacherId);

        if (cursor == null) {
            addEmptyMessage(
                    teacherQuestionsListContainer,
                    "Unable to load questions"
            );
            return;
        }

        boolean found = false;

        while (cursor.moveToNext()) {

            String questionSubject = cursor.getString(
                    cursor.getColumnIndexOrThrow("subject")
            );

            if (!questionSubject.equalsIgnoreCase(subject)) {
                continue;
            }

            found = true;

            int questionId = cursor.getInt(
                    cursor.getColumnIndexOrThrow("id")
            );

            String student = cursor.getString(
                    cursor.getColumnIndexOrThrow("student_name")
            );

            String question = cursor.getString(
                    cursor.getColumnIndexOrThrow("question")
            );

            String reply = cursor.getString(
                    cursor.getColumnIndexOrThrow("reply")
            );

            LinearLayout card = createCard();

            TextView details = createText(
                    "Student: " + student +
                            "\nSubject: " + questionSubject +
                            "\nQuestion: " + question +
                            "\nCurrent Reply: " +
                            (reply == null || reply.isEmpty()
                                    ? "Not replied yet"
                                    : reply)
            );

            card.addView(details);

            Button replyButton = createButton("Reply");

            replyButton.setOnClickListener(v ->
                    showReplyDialog(
                            questionId,
                            teacherId,
                            student,
                            questionSubject,
                            question
                    )
            );

            card.addView(replyButton);

            Button deleteButton = createDeleteButton();

            deleteButton.setOnClickListener(v ->
                    new AlertDialog.Builder(this)
                            .setTitle("Delete Question")
                            .setMessage(
                                    "Are you sure you want to delete this question and its reply?"
                            )
                            .setPositiveButton("Delete", (dialog, which) -> {

                                boolean deleted =
                                        dbHelper.deleteTeacherQuestion(
                                                questionId, teacherId);

                                if (deleted) {
                                    Toast.makeText(this,
                                            "Question deleted successfully",
                                            Toast.LENGTH_SHORT).show();
                                } else {
                                    Toast.makeText(this,
                                            "Unable to delete question",
                                            Toast.LENGTH_SHORT).show();
                                }

                                loadTeacherQuestions();
                                loadQuestions();
                            })
                            .setNegativeButton("Cancel", null)
                            .show()
            );

            card.addView(deleteButton);
            teacherQuestionsListContainer.addView(card);
        }

        cursor.close();

        if (!found) {
            addEmptyMessage(
                    teacherQuestionsListContainer,
                    "No questions found for this subject"
            );
        }
    }

    // TEACHER REPLY DIALOG
    private void showReplyDialog(
            int questionId,
            int teacherId,
            String student,
            String subject,
            String question) {

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(35, 20, 35, 10);

        TextView questionText = createText(
                "Student: " + student +
                        "\nSubject: " + subject +
                        "\nQuestion: " + question
        );

        layout.addView(questionText);

        EditText teacherNameInput = new EditText(this);
        teacherNameInput.setHint("Teacher Name");
        teacherNameInput.setSingleLine(true);

        String teacherName = etTeacherReplyName.getText()
                .toString().trim();

        if (!teacherName.isEmpty()) {
            teacherNameInput.setText(teacherName);
        }

        layout.addView(teacherNameInput);

        EditText replyInput = new EditText(this);
        replyInput.setHint("Write your reply");
        replyInput.setMinLines(3);
        replyInput.setGravity(Gravity.TOP);
        layout.addView(replyInput);

        new AlertDialog.Builder(this)
                .setTitle("Teacher Reply")
                .setView(layout)
                .setPositiveButton("Send Reply", (dialog, which) -> {

                    String name = teacherNameInput.getText()
                            .toString().trim();

                    String reply = replyInput.getText()
                            .toString().trim();

                    if (name.isEmpty() || reply.isEmpty()) {
                        Toast.makeText(this,
                                "Enter teacher name and reply",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }

                    boolean success = dbHelper.replyQuestion(
                            questionId,
                            teacherId,
                            name,
                            reply
                    );

                    if (success) {
                        Toast.makeText(this,
                                "Reply sent successfully",
                                Toast.LENGTH_SHORT).show();

                        loadTeacherQuestions();
                        loadQuestions();

                    } else {
                        Toast.makeText(this,
                                "Unable to send reply",
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // CREATE CARD
    private LinearLayout createCard() {

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(25, 22, 25, 22);

        GradientDrawable background = new GradientDrawable();
        background.setColor(Color.WHITE);
        background.setCornerRadius(22);
        background.setStroke(2, Color.rgb(220, 210, 245));

        card.setBackground(background);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );

        params.setMargins(0, 10, 0, 10);
        card.setLayoutParams(params);

        return card;
    }

    // CREATE TEXT
    private TextView createText(String value) {

        TextView textView = new TextView(this);

        textView.setText(value);
        textView.setTextSize(15);
        textView.setTextColor(Color.rgb(55, 45, 75));
        textView.setPadding(5, 5, 5, 15);

        return textView;
    }

    // CREATE NORMAL PURPLE BUTTON
    private Button createButton(String value) {

        Button button = new Button(this);

        button.setText(value);
        button.setTextColor(Color.WHITE);
        button.setTextSize(13);
        button.setAllCaps(false);
        button.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(
                        Color.rgb(145, 115, 190)
                )
        );

        return button;
    }

    // CREATE RED DELETE BUTTON
    private Button createDeleteButton() {

        Button button = createButton("Delete");

        button.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(
                        Color.rgb(220, 65, 65)
                )
        );

        return button;
    }

    // EMPTY MESSAGE
    private void addEmptyMessage(
            LinearLayout container,
            String message) {

        TextView textView = createText(message);

        textView.setGravity(Gravity.CENTER);
        textView.setTextColor(Color.GRAY);
        textView.setPadding(15, 25, 15, 25);

        container.addView(textView);
    }

    // CLEAR EXAM FIELDS
    private void clearExamFields() {

        etSubject.setText("");
        etDate.setText("");
        etTime.setText("");
        etRoom.setText("");
        etMarks.setText("");

        spExamType.setSelection(0);
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (dbHelper != null) {
            loadExams();
            loadTopics();
            loadQuestions();
        }
    }

    @Override
    protected void onDestroy() {
        if (dbHelper != null) {
            dbHelper.close();
        }

        super.onDestroy();
    }
}