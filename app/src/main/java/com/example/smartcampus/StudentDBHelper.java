package com.example.smartcampus;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class StudentDBHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "StudentRecords.db";
    private static final int DB_VERSION = 3;

    public StudentDBHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        db.execSQL(
                "CREATE TABLE students (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "name TEXT NOT NULL, " +
                        "roll TEXT, " +
                        "email TEXT, " +
                        "department TEXT)"
        );
    }

    @Override
    public void onUpgrade(SQLiteDatabase db,
                          int oldVersion, int newVersion) {

        ensureRollColumn(db);
    }

    private void ensureRollColumn(SQLiteDatabase db) {

        boolean columnExists = false;

        Cursor cursor = db.rawQuery(
                "PRAGMA table_info(students)",
                null
        );

        try {
            int nameIndex = cursor.getColumnIndex("name");

            while (cursor.moveToNext()) {
                String columnName = cursor.getString(nameIndex);

                if ("roll".equalsIgnoreCase(columnName)) {
                    columnExists = true;
                    break;
                }
            }
        } finally {
            cursor.close();
        }

        if (!columnExists) {
            db.execSQL(
                    "ALTER TABLE students ADD COLUMN roll TEXT"
            );
        }
    }

    public boolean addStudent(String name, String roll,
                              String email, String department) {

        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("roll", roll);
        values.put("email", email);
        values.put("department", department);

        return getWritableDatabase().insert(
                "students", null, values
        ) != -1;
    }

    public Cursor getAllStudents() {

        return getReadableDatabase().rawQuery(
                "SELECT id, name, roll, email, department " +
                        "FROM students ORDER BY id DESC",
                null
        );
    }

    public boolean updateStudent(int id, String name,
                                 String roll, String email,
                                 String department) {

        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("roll", roll);
        values.put("email", email);
        values.put("department", department);

        return getWritableDatabase().update(
                "students",
                values,
                "id=?",
                new String[]{String.valueOf(id)}
        ) > 0;
    }

    public boolean deleteStudent(int id) {

        return getWritableDatabase().delete(
                "students",
                "id=?",
                new String[]{String.valueOf(id)}
        ) > 0;
    }

    public Cursor searchStudents(String keyword) {

        return getReadableDatabase().rawQuery(
                "SELECT id, name, roll, email, department " +
                        "FROM students " +
                        "WHERE name LIKE ? OR roll LIKE ? " +
                        "ORDER BY id DESC",
                new String[]{
                        "%" + keyword + "%",
                        "%" + keyword + "%"
                }
        );
    }
}