package com.example.smartcampus;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class NotesActivity extends AppCompatActivity {

    EditText etTitle, etSubject, etContent;
    Button btnSave, btnBack;
    LinearLayout notesContainer;

    NotesDBHelper dbHelper;
    int editingNoteId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notes);

        dbHelper = new NotesDBHelper(this);

        etTitle = findViewById(R.id.etNoteTitle);
        etSubject = findViewById(R.id.etNoteSubject);
        etContent = findViewById(R.id.etNoteContent);

        btnSave = findViewById(R.id.btnSaveNote);
        btnBack = findViewById(R.id.btnNotesBack);

        notesContainer = findViewById(R.id.notesListContainer);

        btnBack.setOnClickListener(v -> finish());

        btnSave.setOnClickListener(v -> saveNote());

        loadNotes();
    }

    private void saveNote() {

        String title = etTitle.getText().toString().trim();
        String subject = etSubject.getText().toString().trim();
        String content = etContent.getText().toString().trim();

        if (title.isEmpty() || subject.isEmpty() || content.isEmpty()) {
            Toast.makeText(this,
                    "Please fill all fields",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        String date = new SimpleDateFormat(
                "dd-MM-yyyy",
                Locale.getDefault()
        ).format(new Date());

        boolean success;

        if (editingNoteId == -1) {
            success = dbHelper.addNote(title, subject, content, date);
        } else {
            success = dbHelper.updateNote(
                    editingNoteId, title, subject, content, date
            );
        }

        if (success) {
            Toast.makeText(this,
                    editingNoteId == -1 ? "Note Saved" : "Note Updated",
                    Toast.LENGTH_SHORT).show();

            clearForm();
            loadNotes();
        } else {
            Toast.makeText(this,
                    "Unable to save note",
                    Toast.LENGTH_SHORT).show();
        }
    }

    private void loadNotes() {

        notesContainer.removeAllViews();

        android.database.Cursor cursor = dbHelper.getAllNotes();

        if (cursor == null) return;

        if (cursor.getCount() == 0) {
            TextView empty = new TextView(this);
            empty.setText("No notes added yet.");
            empty.setTextSize(16);
            empty.setTextColor(0xFF777777);
            empty.setPadding(10, 20, 10, 20);
            notesContainer.addView(empty);
        }

        while (cursor.moveToNext()) {

            int id = cursor.getInt(0);
            String title = cursor.getString(1);
            String subject = cursor.getString(2);
            String content = cursor.getString(3);
            String date = cursor.getString(4);

            addNoteCard(id, title, subject, content, date);
        }

        cursor.close();
    }

    private void addNoteCard(
            int id,
            String title,
            String subject,
            String content,
            String date) {

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(16, 16, 16, 16);
        card.setBackgroundColor(0xFFEFE7F8);

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        cardParams.setMargins(0, 8, 0, 12);
        card.setLayoutParams(cardParams);

        TextView titleView = new TextView(this);
        titleView.setText(title);
        titleView.setTextSize(19);
        titleView.setTextColor(0xFF5E4385);
        titleView.setTypeface(null, 1);

        TextView subjectView = new TextView(this);
        subjectView.setText("Subject: " + subject);
        subjectView.setTextSize(14);
        subjectView.setTextColor(0xFF76599A);

        TextView contentView = new TextView(this);
        contentView.setText(content);
        contentView.setTextSize(15);
        contentView.setTextColor(0xFF333333);
        contentView.setPadding(0, 8, 0, 8);

        TextView dateView = new TextView(this);
        dateView.setText("Date: " + date);
        dateView.setTextSize(12);
        dateView.setTextColor(0xFF777777);

        LinearLayout buttons = new LinearLayout(this);
        buttons.setOrientation(LinearLayout.HORIZONTAL);
        buttons.setGravity(Gravity.END);

        Button editButton = new Button(this);
        editButton.setText("Edit");

        Button deleteButton = new Button(this);
        deleteButton.setText("Delete");

        editButton.setOnClickListener(v -> {

            editingNoteId = id;

            etTitle.setText(title);
            etSubject.setText(subject);
            etContent.setText(content);

            btnSave.setText("Update Note");
        });

        deleteButton.setOnClickListener(v -> {

            new AlertDialog.Builder(this)
                    .setTitle("Delete Note")
                    .setMessage("Are you sure you want to delete this note?")
                    .setPositiveButton("Delete", (dialog, which) -> {

                        if (dbHelper.deleteNote(id)) {
                            Toast.makeText(this,
                                    "Note Deleted",
                                    Toast.LENGTH_SHORT).show();

                            clearForm();
                            loadNotes();
                        }
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });

        buttons.addView(editButton);
        buttons.addView(deleteButton);

        card.addView(titleView);
        card.addView(subjectView);
        card.addView(contentView);
        card.addView(dateView);
        card.addView(buttons);

        notesContainer.addView(card);
    }

    private void clearForm() {

        etTitle.setText("");
        etSubject.setText("");
        etContent.setText("");

        editingNoteId = -1;
        btnSave.setText("Save Note");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (dbHelper != null) {
            dbHelper.close();
        }
    }
}