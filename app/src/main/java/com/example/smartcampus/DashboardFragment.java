package com.example.smartcampus;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class DashboardFragment extends Fragment {

    private TextView welcomeText;
    private TextView totalStudentsText;
    private TextView totalTeachersText;
    private TextView totalSubjectsText;

    private DatabaseHelper databaseHelper;

    public DashboardFragment() {
        // Required empty constructor
    }

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(
                R.layout.fragment_dashboard,
                container,
                false
        );

        welcomeText = view.findViewById(R.id.welcomeText);
        totalStudentsText = view.findViewById(R.id.totalStudentsText);
        totalTeachersText = view.findViewById(R.id.totalTeachersText);
        totalSubjectsText = view.findViewById(R.id.totalSubjectsText);

        databaseHelper = new DatabaseHelper(requireContext());

        // Dashboard Back Button - Return to Login
        view.findViewById(R.id.dashboardBack)
                .setOnClickListener(v -> returnToLogin());

        // Welcome Message
        String email = requireActivity()
                .getIntent()
                .getStringExtra("student_email");

        if (email != null) {

            String studentName = databaseHelper.getStudentName(email);

            if (studentName != null && !studentName.isEmpty()) {
                welcomeText.setText("Welcome, " + studentName);
            }
        }

        // Dashboard Counts
        updateDashboardCounts();

        // Student Management
        view.findViewById(R.id.studentsCard).setOnClickListener(v ->
                startActivity(new Intent(requireActivity(),
                        StudentManagementActivity.class)));

        // Teacher Management
        view.findViewById(R.id.teachersCard).setOnClickListener(v ->
                startActivity(new Intent(requireActivity(),
                        TeacherManagementActivity.class)));

        // Subject Management
        view.findViewById(R.id.subjectsCard).setOnClickListener(v ->
                startActivity(new Intent(requireActivity(),
                        SubjectManagementActivity.class)));

        // Attendance
        view.findViewById(R.id.attendanceCard).setOnClickListener(v ->
                startActivity(new Intent(requireActivity(),
                        AttendanceActivity.class)));

        // Assignments
        view.findViewById(R.id.assignmentsCard).setOnClickListener(v ->
                startActivity(new Intent(requireActivity(),
                        AssignmentsActivity.class)));

        // Examinations
        view.findViewById(R.id.examsCard).setOnClickListener(v ->
                startActivity(new Intent(requireActivity(),
                        ExamsActivity.class)));

        // Timetable
        view.findViewById(R.id.timetableCard).setOnClickListener(v ->
                startActivity(new Intent(requireActivity(),
                        TimetableActivity.class)));

        // Study Notes
        view.findViewById(R.id.notesCard).setOnClickListener(v ->
                startActivity(new Intent(requireActivity(),
                        NotesActivity.class)));

        // Reminders & Notifications
        view.findViewById(R.id.remindersCard).setOnClickListener(v ->
                startActivity(new Intent(requireActivity(),
                        RemindersActivity.class)));

        // AI Assistant
        view.findViewById(R.id.aiAssistantCard).setOnClickListener(v ->
                startActivity(new Intent(requireActivity(),
                        AIAssistantActivity.class)));

        return view;
    }

    private void returnToLogin() {

        Intent intent = new Intent(
                requireActivity(),
                LoginActivity.class
        );

        intent.addFlags(
                Intent.FLAG_ACTIVITY_CLEAR_TOP |
                        Intent.FLAG_ACTIVITY_SINGLE_TOP
        );

        startActivity(intent);
        requireActivity().finish();
    }

    @Override
    public void onResume() {
        super.onResume();

        if (totalStudentsText != null) {
            updateDashboardCounts();
        }
    }

    private void updateDashboardCounts() {

        if (!isAdded()) return;

        // Students Count
        StudentDBHelper studentDBHelper =
                new StudentDBHelper(requireContext());

        Cursor studentCursor = studentDBHelper.getAllStudents();

        int studentCount = studentCursor.getCount();

        studentCursor.close();
        studentDBHelper.close();

        // Teachers Count
        TeacherDBHelper teacherDBHelper =
                new TeacherDBHelper(requireContext());

        Cursor teacherCursor = teacherDBHelper.getAllTeachers();

        int teacherCount = teacherCursor.getCount();

        teacherCursor.close();
        teacherDBHelper.close();

        // Subjects Count
        SubjectDBHelper subjectDBHelper =
                new SubjectDBHelper(requireContext());

        Cursor subjectCursor = subjectDBHelper.getAllSubjects();

        int subjectCount = subjectCursor.getCount();

        subjectCursor.close();
        subjectDBHelper.close();

        // Display Counts
        totalStudentsText.setText(String.valueOf(studentCount));
        totalTeachersText.setText(String.valueOf(teacherCount));
        totalSubjectsText.setText(String.valueOf(subjectCount));
    }
}