package com.example.smartcampus;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class AttendanceDBHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "AttendanceRecords.db";
    private static final int DB_VERSION = 1;

    public AttendanceDBHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        db.execSQL("CREATE TABLE attendance (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "student_id INTEGER NOT NULL, " +
                "attendance_date TEXT NOT NULL, " +
                "status TEXT NOT NULL, " +
                "UNIQUE(student_id, attendance_date))");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db,
                          int oldVersion, int newVersion) {
    }

    // Save Attendance
    public boolean saveAttendance(int studentId,
                                  String date,
                                  String status) {

        ContentValues values = new ContentValues();

        values.put("student_id", studentId);
        values.put("attendance_date", date);
        values.put("status", status);

        long result = getWritableDatabase().insertWithOnConflict(
                "attendance",
                null,
                values,
                SQLiteDatabase.CONFLICT_REPLACE
        );

        return result != -1;
    }

    // Edit Attendance
    public boolean editAttendance(int studentId,
                                  String date,
                                  String status) {

        ContentValues values = new ContentValues();
        values.put("status", status);

        int result = getWritableDatabase().update(
                "attendance",
                values,
                "student_id=? AND attendance_date=?",
                new String[]{
                        String.valueOf(studentId),
                        date
                }
        );

        return result > 0;
    }

    // Delete Attendance
    public boolean deleteAttendance(int studentId,
                                    String date) {

        int result = getWritableDatabase().delete(
                "attendance",
                "student_id=? AND attendance_date=?",
                new String[]{
                        String.valueOf(studentId),
                        date
                }
        );

        return result > 0;
    }

    // Get Attendance Status
    public String getAttendanceStatus(int studentId,
                                      String date) {

        Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT status FROM attendance " +
                        "WHERE student_id=? AND attendance_date=?",
                new String[]{
                        String.valueOf(studentId),
                        date
                }
        );

        String status = null;

        if (cursor.moveToFirst()) {
            status = cursor.getString(0);
        }

        cursor.close();

        return status;
    }

    // Get All Attendance
    public Cursor getAllAttendance() {

        return getReadableDatabase().rawQuery(
                "SELECT * FROM attendance ORDER BY attendance_date DESC",
                null
        );
    }

    // Get Student Attendance
    public Cursor getStudentAttendance(int studentId) {

        return getReadableDatabase().rawQuery(
                "SELECT * FROM attendance WHERE student_id=? " +
                        "ORDER BY attendance_date DESC",
                new String[]{
                        String.valueOf(studentId)
                }
        );
    }

    // Count Present and Absent Days (Weekends Excluded)
    private int getCount(int studentId, String status) {

        Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT COUNT(*) FROM attendance " +
                        "WHERE student_id=? AND status=? " +
                        "AND CAST(strftime('%w', attendance_date) " +
                        "AS INTEGER) NOT IN (0,6)",
                new String[]{
                        String.valueOf(studentId),
                        status
                }
        );

        int count = 0;

        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }

        cursor.close();

        return count;
    }

    // Present Days
    public int getPresentDays(int studentId) {
        return getCount(studentId, "Present");
    }

    // Absent Days
    public int getAbsentDays(int studentId) {
        return getCount(studentId, "Absent");
    }

    // Total Working Days (Weekends Excluded)
    public int getTotalWorkingDays(int studentId) {

        Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT COUNT(*) FROM attendance " +
                        "WHERE student_id=? " +
                        "AND CAST(strftime('%w', attendance_date) " +
                        "AS INTEGER) NOT IN (0,6)",
                new String[]{
                        String.valueOf(studentId)
                }
        );

        int count = 0;

        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }

        cursor.close();

        return count;
    }

    // Attendance Percentage
    public double getAttendancePercentage(int studentId) {

        int present = getPresentDays(studentId);
        int absent = getAbsentDays(studentId);

        int total = present + absent;

        if (total == 0) {
            return 0;
        }

        return (present * 100.0) / total;
    }
}