package com.example.smartcampus;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    EditText etEmail, etPassword;
    Button btnLogin, btnGoSignup;
    TextView tvForgotPassword;

    SharedPreferences preferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);

        btnLogin = findViewById(R.id.btnLogin);
        btnGoSignup = findViewById(R.id.btnGoSignup);

        tvForgotPassword = findViewById(R.id.tvForgotPassword);

        preferences = getSharedPreferences(
                "SmartCampusData", MODE_PRIVATE);

        btnLogin.setOnClickListener(v -> loginUser());

        btnGoSignup.setOnClickListener(v -> {
            Intent intent = new Intent(
                    LoginActivity.this,
                    SignupActivity.class);
            startActivity(intent);
        });

        tvForgotPassword.setOnClickListener(v -> {
            Toast.makeText(this,
                    "Please create a new account if you forgot your password.",
                    Toast.LENGTH_LONG).show();
        });
    }

    private void loginUser() {

        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (email.isEmpty()) {
            etEmail.setError("Enter your email");
            etEmail.requestFocus();
            return;
        }

        if (password.isEmpty()) {
            etPassword.setError("Enter your password");
            etPassword.requestFocus();
            return;
        }

        String savedEmail = preferences.getString("email", "");
        String savedPassword = preferences.getString("password", "");

        if (email.equals(savedEmail)
                && password.equals(savedPassword)
                && !savedEmail.isEmpty()) {

            preferences.edit()
                    .putString("user_role", "student")
                    .remove("teacher_id")
                    .remove("teacher_name")
                    .remove("teacher_code")
                    .remove("teacher_email")
                    .apply();

            Toast.makeText(this,
                    "Login Successful!",
                    Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(
                    LoginActivity.this,
                    MainActivity.class);

            intent.putExtra("user_role", "student");
            startActivity(intent);
            finish();

        } else {
            Toast.makeText(this,
                    "Invalid email or password. Please Sign Up first.",
                    Toast.LENGTH_LONG).show();
        }
    }
}