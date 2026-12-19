package com.example.smartcampus;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import android.content.Intent;

import androidx.appcompat.app.AppCompatActivity;

public class TeacherSetupActivity extends AppCompatActivity {

    EditText etTeacherEmail, etTeacherCode;
    EditText etNewPassword, etConfirmPassword;
    Button btnCreateTeacherPassword;

    TeacherDBHelper teacherDB;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_teacher_setup);

        teacherDB = new TeacherDBHelper(this);

        etTeacherEmail = findViewById(R.id.etTeacherEmail);
        etTeacherCode = findViewById(R.id.etTeacherCode);
        etNewPassword = findViewById(R.id.etNewPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        btnCreateTeacherPassword =
                findViewById(R.id.btnCreateTeacherPassword);

        btnCreateTeacherPassword.setOnClickListener(v ->
                createTeacherAccount());
    }

    private void createTeacherAccount() {

        String email = etTeacherEmail.getText().toString().trim();
        String code = etTeacherCode.getText().toString().trim();
        String password = etNewPassword.getText().toString().trim();
        String confirm = etConfirmPassword.getText().toString().trim();

        if (email.isEmpty() || code.isEmpty() ||
                password.isEmpty() || confirm.isEmpty()) {
            Toast.makeText(this,
                    "Please fill all fields",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (password.length() < 6) {
            etNewPassword.setError(
                    "Password must be at least 6 characters");
            return;
        }

        if (!password.equals(confirm)) {
            etConfirmPassword.setError(
                    "Passwords do not match");
            return;
        }

        if (!teacherDB.verifyTeacherForSetup(email, code)) {
            Toast.makeText(this,
                    "Invalid Teacher Email or ID",
                    Toast.LENGTH_LONG).show();
            return;
        }

        if (teacherDB.isTeacherPasswordSet(email)) {
            Toast.makeText(this,
                    "Teacher account already created. Please login.",
                    Toast.LENGTH_LONG).show();
            return;
        }

        boolean saved = teacherDB.setTeacherPassword(
                email, code, password);

        if (saved) {
            Toast.makeText(this,
                    "Teacher Account Created Successfully",
                    Toast.LENGTH_LONG).show();

            finish();

        } else {
            Toast.makeText(this,
                    "Account creation failed",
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