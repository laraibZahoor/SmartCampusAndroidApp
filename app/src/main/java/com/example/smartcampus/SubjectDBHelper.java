package com.example.smartcampus;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class SubjectDBHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "Subjects.db";
    private static final int DB_VERSION = 1;

    public SubjectDBHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        db.execSQL("CREATE TABLE subjects (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "subject_name TEXT NOT NULL, " +
                "subject_code TEXT UNIQUE, " +
                "teacher_id INTEGER NOT NULL)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db,
                          int oldVersion, int newVersion) {
    }

    public boolean addSubject(String name, String code,
                              int teacherId) {

        ContentValues values = new ContentValues();
        values.put("subject_name", name);
        values.put("subject_code", code);
        values.put("teacher_id", teacherId);

        return getWritableDatabase().insert(
                "subjects", null, values) != -1;
    }

    public Cursor getAllSubjects() {

        return getReadableDatabase().rawQuery(
                "SELECT * FROM subjects ORDER BY id DESC",
                null);
    }

    public Cursor searchSubjects(String keyword) {

        return getReadableDatabase().rawQuery(
                "SELECT * FROM subjects WHERE subject_name LIKE ? " +
                        "OR subject_code LIKE ? ORDER BY id DESC",
                new String[]{
                        "%" + keyword + "%",
                        "%" + keyword + "%"
                });
    }

    public boolean updateSubject(int id, String name,
                                 String code, int teacherId) {

        ContentValues values = new ContentValues();
        values.put("subject_name", name);
        values.put("subject_code", code);
        values.put("teacher_id", teacherId);

        return getWritableDatabase().update(
                "subjects", values, "id=?",
                new String[]{String.valueOf(id)}) > 0;
    }

    public boolean deleteSubject(int id) {

        return getWritableDatabase().delete(
                "subjects", "id=?",
                new String[]{String.valueOf(id)}) > 0;
    }
}
