package com.example.smartcampus;

import android.content.Context;
import android.util.Log;

public class SmartCampusAI {

    private static ANNModel annModel;

    public static void initialize(Context context) {

        try {
            if (annModel == null) {
                annModel = new ANNModel(
                        context.getApplicationContext()
                );
            }
        } catch (Exception e) {
            annModel = null;
            Log.e("SmartCampusAI",
                    "ANN model loading failed", e);
        }
    }

    public static String getResponse(String question) {

        String q = question.toLowerCase();

        // Existing database response preserved
        if (q.contains("database") ||
                q.contains("sqlite") ||
                q.contains("save data")) {

            return "SmartCampus stores its records using a local database.";
        }

        // ANN prediction
        if (annModel != null) {

            String intent = annModel.predictIntent(question);

            switch (intent) {

                case "student_management":
                    return "You can manage student records in Student Management.";

                case "attendance":
                    return "You can mark and check attendance in the Attendance section.";

                case "timetable":
                    return "You can view your class schedule in the Timetable section.";

                case "assignments":
                    return "You can check and manage assignments in the Assignments section.";

                case "study_notes":
                    return "You can find learning material in Study Notes.";

                case "reminders":
                    return "You can manage alerts and reminders in Reminders.";

                case "subjects":
                    return "You can view subjects in Subject Management.";

                case "examinations":
                    return "You can check examination information in the Examination section.";
            }
        }

        // Original fallback responses preserved
        if (q.contains("student") || q.contains("registration"))
            return "You can manage student records in Student Management.";

        if (q.contains("attendance") || q.contains("present") || q.contains("absent"))
            return "You can mark and check attendance in the Attendance section.";

        if (q.contains("timetable") || q.contains("schedule") || q.contains("class time"))
            return "You can view your class schedule in the Timetable section.";

        if (q.contains("assignment") || q.contains("homework"))
            return "You can check and manage assignments in the Assignments section.";

        if (q.contains("note") || q.contains("study material"))
            return "You can find learning material in Study Notes.";

        if (q.contains("reminder") || q.contains("notification"))
            return "You can manage alerts and reminders in Reminders.";

        if (q.contains("subject") || q.contains("course"))
            return "You can view subjects in Subject Management.";

        if (q.contains("exam") || q.contains("result") || q.contains("marks"))
            return "You can check examination information in the Examination section.";

        return "Sorry, I could not understand. Please ask about Students, Attendance, Timetable, Assignments, Notes, Reminders, Subjects, Database or Examination.";
    }

    public static void close() {
        if (annModel != null) {
            annModel.close();
            annModel = null;
        }
    }
}