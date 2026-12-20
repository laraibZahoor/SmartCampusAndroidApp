package com.example.smartcampus;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class TimetableDBHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "Timetable.db";
    private static final int DB_VERSION = 1;

    public TimetableDBHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        db.execSQL("CREATE TABLE timetable (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "day TEXT, " +
                "subject TEXT, " +
                "teacher TEXT, " +
                "room TEXT, " +
                "start_time TEXT, " +
                "end_time TEXT)");

        db.execSQL("CREATE TABLE tutorials (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "date TEXT, " +
                "subject TEXT, " +
                "teacher TEXT, " +
                "start_time TEXT, " +
                "end_time TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS timetable");
        db.execSQL("DROP TABLE IF EXISTS tutorials");
        onCreate(db);
    }

    public boolean addClass(String day, String subject,
                            String teacher, String room,
                            String startTime, String endTime) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("day", day);
        values.put("subject", subject);
        values.put("teacher", teacher);
        values.put("room", room);
        values.put("start_time", startTime);
        values.put("end_time", endTime);

        long result = db.insert("timetable", null, values);
        return result != -1;
    }

    public Cursor getTimetable(String day) {

        SQLiteDatabase db = this.getReadableDatabase();

        return db.rawQuery(
                "SELECT * FROM timetable WHERE day=? ORDER BY start_time",
                new String[]{day}
        );
    }

    public boolean updateClass(int id, String day, String subject,
                               String teacher, String room,
                               String startTime, String endTime) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("day", day);
        values.put("subject", subject);
        values.put("teacher", teacher);
        values.put("room", room);
        values.put("start_time", startTime);
        values.put("end_time", endTime);

        return db.update("timetable", values, "id=?",
                new String[]{String.valueOf(id)}) > 0;
    }

    public boolean deleteClass(int id) {

        SQLiteDatabase db = this.getWritableDatabase();

        return db.delete("timetable", "id=?",
                new String[]{String.valueOf(id)}) > 0;
    }

    public boolean addTutorial(String date, String subject,
                               String teacher, String startTime,
                               String endTime) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("date", date);
        values.put("subject", subject);
        values.put("teacher", teacher);
        values.put("start_time", startTime);
        values.put("end_time", endTime);

        return db.insert("tutorials", null, values) != -1;
    }

    public Cursor getTutorials() {

        SQLiteDatabase db = this.getReadableDatabase();

        return db.rawQuery(
                "SELECT * FROM tutorials ORDER BY date",
                null
        );
    }

    public boolean deleteTutorial(int id) {

        SQLiteDatabase db = this.getWritableDatabase();

        return db.delete("tutorials", "id=?",
                new String[]{String.valueOf(id)}) > 0;
    }
}
