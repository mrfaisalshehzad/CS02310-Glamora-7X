package com.example.myapplication.ui;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.R;
import com.example.myapplication.data.AppDataManager;

public class RegisterActivity extends AppCompatActivity {

    private EditText etEmail, etPassword, etConfirmPassword;
    private AppDataManager dataManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        dataManager = new AppDataManager(this);

        etEmail = findViewById(R.id.et_reg_email);
        etPassword = findViewById(R.id.et_reg_password);
        etConfirmPassword = findViewById(R.id.et_reg_confirm_password);

        if (findViewById(R.id.btn_register) != null) {
            findViewById(R.id.btn_register).setOnClickListener(v -> attemptRegistration());
        }

        if (findViewById(R.id.tv_back_to_login) != null) {
            findViewById(R.id.tv_back_to_login).setOnClickListener(v -> finish());
        }
    }

    private void attemptRegistration() {
        String email = etEmail != null ? etEmail.getText().toString().trim() : "";
        String password = etPassword != null ? etPassword.getText().toString().trim() : "";
        String confirmPassword = etConfirmPassword != null ? etConfirmPassword.getText().toString().trim() : "";

        if (TextUtils.isEmpty(email) || !email.contains("@") || !email.contains(".")) {
            if (etEmail != null) etEmail.setError("Please enter a valid email address");
            Toast.makeText(this, "Please enter a valid email address", Toast.LENGTH_SHORT).show();
            return;
        }

        if (TextUtils.isEmpty(password) || password.length() < 6) {
            if (etPassword != null) etPassword.setError("Password must be at least 6 characters");
            Toast.makeText(this, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!password.equals(confirmPassword)) {
            if (etConfirmPassword != null) etConfirmPassword.setError("Passwords do not match");
            Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean success = dataManager.registerUser(email, password);
        if (success) {
            Toast.makeText(this, "Account created successfully! Please log in.", Toast.LENGTH_LONG).show();
            finish();
        } else {
            Toast.makeText(this, "Email is already registered. Please log in.", Toast.LENGTH_LONG).show();
        }
    }
}