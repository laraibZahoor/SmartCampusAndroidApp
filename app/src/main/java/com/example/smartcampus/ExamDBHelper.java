package com.example.smartcampus;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class ExamDBHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "Examination.db";
    private static final int DB_VERSION = 3;

    private Context context;

    public ExamDBHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
        this.context = context;
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        db.execSQL("CREATE TABLE exams (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "subject TEXT, exam_type TEXT, exam_date TEXT, " +
                "exam_time TEXT, room TEXT, marks TEXT)");

        db.execSQL("CREATE TABLE preparation_topics (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "subject TEXT, topics TEXT)");

        db.execSQL("CREATE TABLE exam_questions (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "student_name TEXT, subject TEXT, question TEXT, " +
                "reply TEXT DEFAULT '', teacher_id INTEGER DEFAULT -1, " +
                "reply_teacher_id INTEGER DEFAULT -1, " +
                "reply_teacher_name TEXT DEFAULT '', " +
                "teacher_reply_name TEXT DEFAULT '')");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE exam_questions ADD COLUMN teacher_id INTEGER DEFAULT -1");
            db.execSQL("ALTER TABLE exam_questions ADD COLUMN reply_teacher_id INTEGER DEFAULT -1");
            db.execSQL("ALTER TABLE exam_questions ADD COLUMN reply_teacher_name TEXT DEFAULT ''");
        }

        if (oldVersion < 3) {
            db.execSQL("ALTER TABLE exam_questions ADD COLUMN teacher_reply_name TEXT DEFAULT ''");
        }
    }

    public boolean addExam(String subject, String type, String date,
                           String time, String room, String marks) {

        ContentValues values = new ContentValues();
        values.put("subject", subject);
        values.put("exam_type", type);
        values.put("exam_date", date);
        values.put("exam_time", time);
        values.put("room", room);
        values.put("marks", marks);

        return getWritableDatabase().insert("exams", null, values) != -1;
    }

    public Cursor getAllExams() {
        return getReadableDatabase().rawQuery(
                "SELECT * FROM exams ORDER BY id DESC", null);
    }

    public boolean deleteExam(int id) {
        return getWritableDatabase().delete(
                "exams", "id=?", new String[]{String.valueOf(id)}) > 0;
    }

    public boolean updateExam(int id, String subject, String type,
                              String date, String time, String room,
                              String marks) {

        ContentValues values = new ContentValues();
        values.put("subject", subject);
        values.put("exam_type", type);
        values.put("exam_date", date);
        values.put("exam_time", time);
        values.put("room", room);
        values.put("marks", marks);

        return getWritableDatabase().update(
                "exams", values, "id=?",
                new String[]{String.valueOf(id)}) > 0;
    }

    public boolean addTopics(String subject, String topics) {

        ContentValues values = new ContentValues();
        values.put("subject", subject);
        values.put("topics", topics);

        return getWritableDatabase().insert(
                "preparation_topics", null, values) != -1;
    }

    public Cursor getAllTopics() {
        return getReadableDatabase().rawQuery(
                "SELECT * FROM preparation_topics ORDER BY id DESC", null);
    }

    public boolean deleteTopics(int id) {
        return getWritableDatabase().delete(
                "preparation_topics", "id=?",
                new String[]{String.valueOf(id)}) > 0;
    }

    public int getAssignedTeacherId(String subject) {

        SubjectDBHelper subjectDB = new SubjectDBHelper(context);
        Cursor cursor = null;
        int teacherId = -1;

        try {
            cursor = subjectDB.getAllSubjects();

            if (cursor != null) {
                while (cursor.moveToNext()) {
                    String savedSubject = cursor.getString(1);

                    if (savedSubject != null &&
                            savedSubject.trim().equalsIgnoreCase(subject.trim())) {
                        teacherId = cursor.getInt(3);
                        break;
                    }
                }
            }
        } finally {
            if (cursor != null) cursor.close();
            subjectDB.close();
        }

        return teacherId;
    }

    public boolean sendQuestion(String student, String subject, String question) {

        int assignedTeacherId = getAssignedTeacherId(subject);

        if (assignedTeacherId == -1) return false;

        ContentValues values = new ContentValues();
        values.put("student_name", student);
        values.put("subject", subject);
        values.put("question", question);
        values.put("teacher_id", assignedTeacherId);

        return getWritableDatabase().insert(
                "exam_questions", null, values) != -1;
    }

    public Cursor getAllQuestions() {
        return getReadableDatabase().rawQuery(
                "SELECT * FROM exam_questions ORDER BY id DESC", null);
    }

    public Cursor getQuestionsForTeacher(int teacherId) {
        return getReadableDatabase().rawQuery(
                "SELECT * FROM exam_questions WHERE teacher_id=? ORDER BY id DESC",
                new String[]{String.valueOf(teacherId)});
    }

    public boolean replyQuestion(int questionId, int teacherId,
                                 String teacherName, String reply) {

        ContentValues values = new ContentValues();
        values.put("reply", reply);
        values.put("reply_teacher_id", teacherId);
        values.put("reply_teacher_name", teacherName);
        values.put("teacher_reply_name", teacherName);

        return getWritableDatabase().update(
                "exam_questions", values,
                "id=? AND teacher_id=?",
                new String[]{String.valueOf(questionId),
                        String.valueOf(teacherId)}) > 0;
    }

    public Cursor getQuestionsBySubject(String subject) {
        return getReadableDatabase().rawQuery(
                "SELECT * FROM exam_questions WHERE subject=? ORDER BY id DESC",
                new String[]{subject});
    }

    // STUDENT: delete only when entered name matches the saved name
    public boolean deleteStudentQuestion(int questionId, String studentName) {

        return getWritableDatabase().delete(
                "exam_questions",
                "id=? AND LOWER(TRIM(student_name))=LOWER(TRIM(?))",
                new String[]{String.valueOf(questionId), studentName}) > 0;
    }

    // TEACHER: delete only a question assigned to their teacher ID
    public boolean deleteTeacherQuestion(int questionId, int teacherId) {

        return getWritableDatabase().delete(
                "exam_questions",
                "id=? AND teacher_id=?",
                new String[]{String.valueOf(questionId),
                        String.valueOf(teacherId)}) > 0;
    }
}