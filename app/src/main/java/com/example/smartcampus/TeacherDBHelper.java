package com.example.smartcampus;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.security.MessageDigest;

public class TeacherDBHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "Teachers.db";
    private static final int DB_VERSION = 2;

    public TeacherDBHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(
                "CREATE TABLE teachers (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "name TEXT NOT NULL, " +
                        "teacher_code TEXT UNIQUE, " +
                        "email TEXT, " +
                        "department TEXT, " +
                        "password_hash TEXT)"
        );
    }

    @Override
    public void onUpgrade(SQLiteDatabase db,
                          int oldVersion, int newVersion) {

        if (oldVersion < 2) {
            db.execSQL(
                    "ALTER TABLE teachers ADD COLUMN password_hash TEXT"
            );
        }
    }

    public boolean addTeacher(String name, String code,
                              String email, String department) {

        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("teacher_code", code);
        values.put("email", email);
        values.put("department", department);

        return getWritableDatabase().insert(
                "teachers", null, values) != -1;
    }

    public Cursor getAllTeachers() {
        return getReadableDatabase().rawQuery(
                "SELECT * FROM teachers ORDER BY id DESC",
                null);
    }

    public Cursor searchTeachers(String keyword) {
        return getReadableDatabase().rawQuery(
                "SELECT * FROM teachers WHERE name LIKE ? " +
                        "OR teacher_code LIKE ? OR department LIKE ?",
                new String[]{
                        "%" + keyword + "%",
                        "%" + keyword + "%",
                        "%" + keyword + "%"
                });
    }

    public boolean updateTeacher(int id, String name,
                                 String code, String email,
                                 String department) {

        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("teacher_code", code);
        values.put("email", email);
        values.put("department", department);

        return getWritableDatabase().update(
                "teachers", values, "id=?",
                new String[]{String.valueOf(id)}) > 0;
    }

    public boolean deleteTeacher(int id) {
        return getWritableDatabase().delete(
                "teachers", "id=?",
                new String[]{String.valueOf(id)}) > 0;
    }

    private String hashPassword(String password) {
        try {
            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] bytes = digest.digest(
                    password.getBytes("UTF-8"));

            StringBuilder result = new StringBuilder();

            for (byte b : bytes) {
                result.append(String.format("%02x", b));
            }

            return result.toString();

        } catch (Exception e) {
            return null;
        }
    }

    public boolean verifyTeacherForSetup(
            String email, String code) {

        Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT id FROM teachers " +
                        "WHERE email=? AND teacher_code=?",
                new String[]{email, code});

        boolean exists = cursor.moveToFirst();
        cursor.close();

        return exists;
    }

    public boolean setTeacherPassword(
            String email, String code, String password) {

        String hashedPassword = hashPassword(password);

        if (hashedPassword == null) return false;

        ContentValues values = new ContentValues();
        values.put("password_hash", hashedPassword);

        return getWritableDatabase().update(
                "teachers",
                values,
                "email=? AND teacher_code=? " +
                        "AND (password_hash IS NULL OR password_hash='')",
                new String[]{email, code}
        ) > 0;
    }

    public Cursor loginTeacher(String email, String password) {

        String hashedPassword = hashPassword(password);

        return getReadableDatabase().rawQuery(
                "SELECT id, name, teacher_code, email, department " +
                        "FROM teachers WHERE email=? AND password_hash=?",
                new String[]{email, hashedPassword});
    }

    public boolean isTeacherPasswordSet(String email) {

        Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT id FROM teachers WHERE email=? " +
                        "AND password_hash IS NOT NULL " +
                        "AND password_hash!=''",
                new String[]{email});

        boolean exists = cursor.moveToFirst();
        cursor.close();

        return exists;
    }
}