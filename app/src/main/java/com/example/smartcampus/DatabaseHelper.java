package com.example.smartcampus;

import android.content.Context;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Base64;

import java.security.MessageDigest;
import java.security.SecureRandom;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "SmartCampus.db";
    private static final int DATABASE_VERSION = 1;

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        String query = "CREATE TABLE students (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT NOT NULL, " +
                "email TEXT UNIQUE NOT NULL, " +
                "salt TEXT NOT NULL, " +
                "password_hash TEXT NOT NULL)";

        db.execSQL(query);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db,
                          int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS students");
        onCreate(db);
    }

    private String hashPassword(String password, String salt) {
        try {
            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            String combined = salt + password;
            byte[] hash = digest.digest(
                    combined.getBytes("UTF-8"));

            return Base64.encodeToString(hash, Base64.NO_WRAP);

        } catch (Exception e) {
            return null;
        }
    }

    private String generateSalt() {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);

        return Base64.encodeToString(salt, Base64.NO_WRAP);
    }

    public boolean registerStudent(String name,
                                   String email,
                                   String password) {

        SQLiteDatabase db = getWritableDatabase();

        String salt = generateSalt();
        String passwordHash = hashPassword(password, salt);

        if (passwordHash == null) return false;

        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("email", email.toLowerCase().trim());
        values.put("salt", salt);
        values.put("password_hash", passwordHash);

        long result = db.insert("students", null, values);

        return result != -1;
    }

    public boolean loginStudent(String email,
                                String password) {

        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.query(
                "students",
                new String[]{"salt", "password_hash"},
                "email = ?",
                new String[]{email.toLowerCase().trim()},
                null, null, null
        );

        boolean success = false;

        if (cursor.moveToFirst()) {
            String salt = cursor.getString(0);
            String savedHash = cursor.getString(1);

            String enteredHash = hashPassword(password, salt);

            success = savedHash.equals(enteredHash);
        }

        cursor.close();
        return success;
    }

    public String getStudentName(String email) {

        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.query(
                "students",
                new String[]{"name"},
                "email = ?",
                new String[]{email.toLowerCase().trim()},
                null, null, null
        );

        String name = "";

        if (cursor.moveToFirst()) {
            name = cursor.getString(0);
        }

        cursor.close();
        return name;
    }
}