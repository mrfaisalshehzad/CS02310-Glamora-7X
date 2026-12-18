package com.example.myapplication.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.example.myapplication.MainActivity;
import com.example.myapplication.R;
import com.example.myapplication.data.AppDataManager;

public class LoginActivity extends AppCompatActivity {

    private EditText etEmail;
    private EditText etPassword;
    private AppDataManager dataManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        dataManager = new AppDataManager(this);
        if (dataManager.isDarkMode()) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        }

        etEmail = findViewById(R.id.email);
        etPassword = findViewById(R.id.password);

        if (findViewById(R.id.login) != null) {
            findViewById(R.id.login).setOnClickListener(v -> {

                String email = etEmail != null
                        ? etEmail.getText().toString().trim() : "";

                String password = etPassword != null
                        ? etPassword.getText().toString().trim() : "";

                if (TextUtils.isEmpty(email) || !email.contains("@")) {
                    if (etEmail != null) {
                        etEmail.setError("Please enter a valid email");
                    }
                    Toast.makeText(this, "Please enter a valid email",
                            Toast.LENGTH_SHORT).show();
                    return;
                }

                if (TextUtils.isEmpty(password)) {
                    if (etPassword != null) {
                        etPassword.setError("Please enter your password");
                    }
                    Toast.makeText(this, "Please enter your password",
                            Toast.LENGTH_SHORT).show();
                    return;
                }

                // Check admin or valid registered user
                boolean isValid = dataManager.validateUser(email, password);

                if (!isValid) {
                    Toast.makeText(this,
                            "Invalid email or password. Please sign up if you don't have an account.",
                            Toast.LENGTH_LONG).show();
                    return;
                }

                if (dataManager.isAdmin(email)) {
                    Toast.makeText(this, "Welcome Admin!",
                            Toast.LENGTH_SHORT).show();

                    Intent intent = new Intent(this,
                            AdminDashboardActivity.class);
                    startActivity(intent);
                    finish();

                } else {

                    // Save currently logged-in user's email
                    getSharedPreferences("GlamoraPrefs", MODE_PRIVATE)
                            .edit()
                            .putString("logged_in_email", email)
                            .apply();

                    Toast.makeText(this, "Welcome to Glamora!",
                            Toast.LENGTH_SHORT).show();

                    Intent intent = new Intent(this, MainActivity.class);
                    startActivity(intent);
                    finish();
                }
            });
        }

        if (findViewById(R.id.btn_login_admin) != null) {
            findViewById(R.id.btn_login_admin).setOnClickListener(v -> {
                Toast.makeText(this, "Logged in as Admin",
                        Toast.LENGTH_SHORT).show();

                Intent intent = new Intent(this,
                        AdminDashboardActivity.class);
                startActivity(intent);
                finish();
            });
        }

        if (findViewById(R.id.tv_create_account) != null) {
            findViewById(R.id.tv_create_account).setOnClickListener(v -> {
                Intent intent = new Intent(this, RegisterActivity.class);
                startActivity(intent);
            });
        }
    }
}
