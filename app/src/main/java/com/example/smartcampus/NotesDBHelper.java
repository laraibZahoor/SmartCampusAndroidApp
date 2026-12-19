package com.example.smartcampus;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class NotesDBHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "StudyNotes.db";
    private static final int DB_VERSION = 1;

    public NotesDBHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        db.execSQL("CREATE TABLE notes (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "title TEXT, " +
                "subject TEXT, " +
                "content TEXT, " +
                "created_at TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db,
                          int oldVersion, int newVersion) {
        // Keep existing notes safe.
    }

    public boolean addNote(String title, String subject,
                           String content, String date) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("title", title);
        values.put("subject", subject);
        values.put("content", content);
        values.put("created_at", date);

        return db.insert("notes", null, values) != -1;
    }

    public Cursor getAllNotes() {

        SQLiteDatabase db = getReadableDatabase();

        return db.rawQuery(
                "SELECT * FROM notes ORDER BY id DESC",
                null
        );
    }

    public boolean updateNote(int id, String title,
                              String subject, String content,
                              String date) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("title", title);
        values.put("subject", subject);
        values.put("content", content);
        values.put("created_at", date);

        return db.update("notes", values, "id=?",
                new String[]{String.valueOf(id)}) > 0;
    }

    public boolean deleteNote(int id) {

        SQLiteDatabase db = getWritableDatabase();

        return db.delete("notes", "id=?",
                new String[]{String.valueOf(id)}) > 0;
    }
}