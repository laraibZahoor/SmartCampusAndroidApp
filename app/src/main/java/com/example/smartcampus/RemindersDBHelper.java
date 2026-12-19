package com.example.smartcampus;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class RemindersDBHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "SmartCampusReminders.db";
    private static final int DB_VERSION = 1;

    public RemindersDBHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        String query = "CREATE TABLE reminders (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "title TEXT NOT NULL, " +
                "description TEXT, " +
                "reminder_date TEXT, " +
                "reminder_time TEXT)";

        db.execSQL(query);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Existing reminders are preserved.
    }

    public boolean addReminder(String title, String description,
                               String date, String time) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("title", title);
        values.put("description", description);
        values.put("reminder_date", date);
        values.put("reminder_time", time);

        long result = db.insert("reminders", null, values);

        return result != -1;
    }

    public Cursor getAllReminders() {

        SQLiteDatabase db = this.getReadableDatabase();

        return db.rawQuery(
                "SELECT * FROM reminders ORDER BY id DESC",
                null
        );
    }

    public boolean updateReminder(int id, String title,
                                  String description,
                                  String date, String time) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("title", title);
        values.put("description", description);
        values.put("reminder_date", date);
        values.put("reminder_time", time);

        int result = db.update(
                "reminders",
                values,
                "id=?",
                new String[]{String.valueOf(id)}
        );

        return result > 0;
    }

    public boolean deleteReminder(int id) {

        SQLiteDatabase db = this.getWritableDatabase();

        int result = db.delete(
                "reminders",
                "id=?",
                new String[]{String.valueOf(id)}
        );

        return result > 0;
    }
}