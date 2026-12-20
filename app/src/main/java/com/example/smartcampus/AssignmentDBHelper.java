package com.example.smartcampus;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class AssignmentDBHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "Assignments.db";
    private static final int DB_VERSION = 3;

    public AssignmentDBHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        db.execSQL("CREATE TABLE assignments (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "title TEXT NOT NULL, " +
                "subject TEXT DEFAULT '', " +
                "description TEXT, " +
                "due_date TEXT, " +
                "due_time TEXT, " +
                "status TEXT)");

        createExtraTables(db);
    }

    private void createExtraTables(SQLiteDatabase db) {

        db.execSQL("CREATE TABLE IF NOT EXISTS assignment_submissions (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "assignment_id INTEGER, " +
                "student_name TEXT, " +
                "subject TEXT DEFAULT '', " +
                "file_name TEXT, " +
                "file_uri TEXT, " +
                "submitted_at TEXT DEFAULT CURRENT_TIMESTAMP, " +
                "status TEXT DEFAULT 'Submitted', " +
                "marks TEXT, " +
                "feedback TEXT)");

        db.execSQL("CREATE TABLE IF NOT EXISTS class_messages (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "sender_name TEXT, " +
                "message TEXT, " +
                "sent_at TEXT DEFAULT CURRENT_TIMESTAMP)");

        db.execSQL("CREATE TABLE IF NOT EXISTS announcements (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "teacher_name TEXT, " +
                "title TEXT, " +
                "message TEXT, " +
                "created_at TEXT DEFAULT CURRENT_TIMESTAMP)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db,
                          int oldVersion, int newVersion) {

        createExtraTables(db);

        addColumnIfMissing(
                db, "assignments", "subject",
                "ALTER TABLE assignments ADD COLUMN subject TEXT DEFAULT ''");

        addColumnIfMissing(
                db, "assignment_submissions", "subject",
                "ALTER TABLE assignment_submissions ADD COLUMN subject TEXT DEFAULT ''");

        db.execSQL("UPDATE assignment_submissions SET subject = " +
                "(SELECT subject FROM assignments " +
                "WHERE assignments.id = assignment_submissions.assignment_id) " +
                "WHERE subject IS NULL OR subject = ''");
    }

    private void addColumnIfMissing(SQLiteDatabase db,
                                    String table,
                                    String column,
                                    String sql) {

        Cursor cursor = db.rawQuery(
                "PRAGMA table_info(" + table + ")", null);

        boolean exists = false;

        while (cursor.moveToNext()) {

            if (column.equalsIgnoreCase(
                    cursor.getString(
                            cursor.getColumnIndexOrThrow("name")))) {

                exists = true;
                break;
            }
        }

        cursor.close();

        if (!exists) {
            db.execSQL(sql);
        }
    }

    // ADD ASSIGNMENT

    public boolean addAssignment(String title, String description,
                                 String date, String time, String status) {

        return addAssignment(title, "", description, date, time, status);
    }

    public boolean addAssignment(String title, String subject,
                                 String description, String date,
                                 String time, String status) {

        ContentValues values = new ContentValues();

        values.put("title", title);
        values.put("subject", subject);
        values.put("description", description);
        values.put("due_date", date);
        values.put("due_time", time);
        values.put("status", status);

        return getWritableDatabase().insert(
                "assignments", null, values) != -1;
    }

    // GET LAST ASSIGNMENT ID

    public int getLastInsertedAssignmentId() {

        Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT MAX(id) FROM assignments", null);

        int id = -1;

        if (cursor.moveToFirst() && !cursor.isNull(0)) {
            id = cursor.getInt(0);
        }

        cursor.close();

        return id;
    }

    // GET ALL ASSIGNMENTS

    public Cursor getAllAssignments() {

        return getReadableDatabase().rawQuery(
                "SELECT * FROM assignments ORDER BY id DESC",
                null);
    }

    // SEARCH ASSIGNMENTS

    public Cursor searchAssignments(String keyword) {

        return getReadableDatabase().rawQuery(
                "SELECT * FROM assignments WHERE title LIKE ? " +
                        "OR description LIKE ? OR subject LIKE ? ORDER BY id DESC",
                new String[]{
                        "%" + keyword + "%",
                        "%" + keyword + "%",
                        "%" + keyword + "%"
                });
    }

    // UPDATE ASSIGNMENT

    public boolean updateAssignment(int id, String title,
                                    String description, String date,
                                    String time, String status) {

        return updateAssignment(
                id, title, "", description, date, time, status);
    }

    public boolean updateAssignment(int id, String title,
                                    String subject, String description,
                                    String date, String time, String status) {

        ContentValues values = new ContentValues();

        values.put("title", title);
        values.put("subject", subject);
        values.put("description", description);
        values.put("due_date", date);
        values.put("due_time", time);
        values.put("status", status);

        return getWritableDatabase().update(
                "assignments", values, "id=?",
                new String[]{String.valueOf(id)}) > 0;
    }

    // DELETE ASSIGNMENT

    public boolean deleteAssignment(int id) {

        SQLiteDatabase db = getWritableDatabase();

        db.delete(
                "assignment_submissions",
                "assignment_id=?",
                new String[]{String.valueOf(id)});

        return db.delete(
                "assignments",
                "id=?",
                new String[]{String.valueOf(id)}) > 0;
    }

    // MARK COMPLETED

    public boolean markAssignmentCompleted(int assignmentId,
                                           String studentName) {

        Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT subject FROM assignments WHERE id=?",
                new String[]{String.valueOf(assignmentId)});

        String subject = "";

        if (cursor.moveToFirst()) {
            subject = cursor.getString(0);
        }

        cursor.close();

        return markAssignmentCompleted(
                assignmentId, studentName, subject);
    }

    public boolean markAssignmentCompleted(int assignmentId,
                                           String studentName,
                                           String subject) {

        SQLiteDatabase db = getWritableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT id FROM assignment_submissions " +
                        "WHERE assignment_id=? AND student_name=?",
                new String[]{
                        String.valueOf(assignmentId),
                        studentName
                });

        ContentValues values = new ContentValues();

        values.put("assignment_id", assignmentId);
        values.put("student_name", studentName);
        values.put("subject", subject);
        values.put("file_name", "No Attachment");
        values.put("file_uri", "");
        values.put("status", "Completed");

        boolean result;

        if (cursor.moveToFirst()) {

            int id = cursor.getInt(0);

            cursor.close();

            result = db.update(
                    "assignment_submissions",
                    values,
                    "id=?",
                    new String[]{String.valueOf(id)}) > 0;

        } else {

            cursor.close();

            result = db.insert(
                    "assignment_submissions",
                    null, values) != -1;
        }

        return result;
    }

    // GET STUDENT RECORDS

    public Cursor getStudentAssignmentRecords(String studentName) {

        return getReadableDatabase().rawQuery(
                "SELECT * FROM assignment_submissions " +
                        "WHERE student_name=? ORDER BY id DESC",
                new String[]{studentName});
    }

    // SUBMIT ASSIGNMENT

    public boolean submitAssignment(int assignmentId,
                                    String studentName,
                                    String fileName,
                                    String fileUri) {

        ContentValues values = new ContentValues();

        values.put("assignment_id", assignmentId);
        values.put("student_name", studentName);
        values.put("file_name", fileName);
        values.put("file_uri", fileUri);
        values.put("status", "Submitted");

        return getWritableDatabase().insert(
                "assignment_submissions", null, values) != -1;
    }

    // DELETE ONLY OWN PENDING SUBMISSION

    public boolean deletePendingSubmission(int id,
                                           String studentName) {

        SQLiteDatabase db = getWritableDatabase();

        int deleted = db.delete(
                "assignment_submissions",
                "id=? AND student_name=? AND status='Submitted' " +
                        "AND (marks IS NULL OR marks='') " +
                        "AND (feedback IS NULL OR feedback='')",
                new String[]{
                        String.valueOf(id),
                        studentName
                }
        );

        return deleted > 0;
    }

    // GET ALL SUBMISSIONS

    public Cursor getAllSubmissions() {

        return getReadableDatabase().rawQuery(
                "SELECT * FROM assignment_submissions ORDER BY id DESC",
                null);
    }

    // GET SUBMISSIONS FOR ONE ASSIGNMENT

    public Cursor getSubmissionsForAssignment(int assignmentId) {

        return getReadableDatabase().rawQuery(
                "SELECT * FROM assignment_submissions " +
                        "WHERE assignment_id=? ORDER BY id DESC",
                new String[]{String.valueOf(assignmentId)});
    }

    // TEACHER FEEDBACK

    public boolean updateSubmissionFeedback(int id,
                                            String marks,
                                            String feedback) {

        ContentValues values = new ContentValues();

        values.put("marks", marks);
        values.put("feedback", feedback);
        values.put("status", "Checked");

        return getWritableDatabase().update(
                "assignment_submissions",
                values,
                "id=?",
                new String[]{String.valueOf(id)}) > 0;
    }

    // SEND CLASS MESSAGE

    public boolean sendMessage(String senderName, String message) {

        ContentValues values = new ContentValues();

        values.put("sender_name", senderName);
        values.put("message", message);

        return getWritableDatabase().insert(
                "class_messages", null, values) != -1;
    }

    // GET CLASS MESSAGES

    public Cursor getAllMessages() {

        return getReadableDatabase().rawQuery(
                "SELECT * FROM class_messages ORDER BY id ASC",
                null);
    }

    // ADD ANNOUNCEMENT

    public boolean addAnnouncement(String teacherName,
                                   String title, String message) {

        ContentValues values = new ContentValues();

        values.put("teacher_name", teacherName);
        values.put("title", title);
        values.put("message", message);

        return getWritableDatabase().insert(
                "announcements", null, values) != -1;
    }

    // GET ANNOUNCEMENTS

    public Cursor getAllAnnouncements() {

        return getReadableDatabase().rawQuery(
                "SELECT * FROM announcements ORDER BY id DESC",
                null);
    }
}
