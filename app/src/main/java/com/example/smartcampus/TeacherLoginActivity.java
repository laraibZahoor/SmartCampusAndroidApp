package com.example.smartcampus;

import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class TeacherLoginActivity extends AppCompatActivity {

    EditText etEmail, etPassword;
    Button btnLogin, btnSetup;
    TextView tvBack;

    TeacherDBHelper teacherDB;
    SharedPreferences preferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_teacher_login);

        teacherDB = new TeacherDBHelper(this);

        preferences = getSharedPreferences(
                "SmartCampusData", MODE_PRIVATE);

        etEmail = findViewById(R.id.etTeacherLoginEmail);
        etPassword = findViewById(R.id.etTeacherLoginPassword);
        btnLogin = findViewById(R.id.btnTeacherLogin);
        btnSetup = findViewById(R.id.btnTeacherSetup);
        tvBack = findViewById(R.id.tvBackToStudentLogin);

        btnLogin.setOnClickListener(v -> loginTeacher());

        btnSetup.setOnClickListener(v -> {
            startActivity(new Intent(
                    this, TeacherSetupActivity.class));
        });

        tvBack.setOnClickListener(v -> finish());
    }

    private void loginTeacher() {

        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this,
                    "Enter email and password",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        Cursor cursor = teacherDB.loginTeacher(email, password);

        if (cursor != null && cursor.moveToFirst()) {

            int teacherId = cursor.getInt(0);
            String teacherName = cursor.getString(1);
            String teacherCode = cursor.getString(2);

            cursor.close();

            preferences.edit()
                    .putString("user_role", "teacher")
                    .putInt("teacher_id", teacherId)
                    .putString("teacher_name", teacherName)
                    .putString("teacher_code", teacherCode)
                    .putString("teacher_email", email)
                    .apply();

            Toast.makeText(this,
                    "Teacher Login Successful",
                    Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(
                    this, MainActivity.class);

            intent.putExtra("user_role", "teacher");
            startActivity(intent);
            finish();

        } else {

            if (cursor != null) cursor.close();

            Toast.makeText(this,
                    "Invalid teacher email or password",
                    Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (teacherDB != null) {
            teacherDB.close();
        }
    }
}