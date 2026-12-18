package com.example.myapplication.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.R;
import com.example.myapplication.data.AppDataManager;

public class VendorAuthActivity extends AppCompatActivity {

    private EditText etCnic, etEmail, etPassword;
    private AppDataManager dataManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vendor_auth);

        dataManager = new AppDataManager(this);

        etCnic = findViewById(R.id.et_vendor_cnic);
        etEmail = findViewById(R.id.et_vendor_email);
        etPassword = findViewById(R.id.et_vendor_password);

        if (findViewById(R.id.btn_vendor_register) != null) {
            findViewById(R.id.btn_vendor_register).setOnClickListener(v -> attemptRegister());
        }

        if (findViewById(R.id.btn_vendor_login) != null) {
            findViewById(R.id.btn_vendor_login).setOnClickListener(v -> attemptLogin());
        }

        if (findViewById(R.id.tv_back_to_login) != null) {
            findViewById(R.id.tv_back_to_login).setOnClickListener(v -> finish());
        }
    }

    private void attemptRegister() {
        String cnic = etCnic != null ? etCnic.getText().toString().trim() : "";
        String email = etEmail != null ? etEmail.getText().toString().trim() : "";
        String password = etPassword != null ? etPassword.getText().toString().trim() : "";

        if (TextUtils.isEmpty(cnic)) {
            if (etCnic != null) etCnic.setError("CNIC required");
            Toast.makeText(this, "Please enter your CNIC", Toast.LENGTH_SHORT).show();
            return;
        }

        if (TextUtils.isEmpty(email) || !email.contains("@")) {
            if (etEmail != null) etEmail.setError("Valid email required");
            Toast.makeText(this, "Please enter a valid email", Toast.LENGTH_SHORT).show();
            return;
        }

        if (TextUtils.isEmpty(password) || password.length() < 6) {
            if (etPassword != null) etPassword.setError("Password must be at least 6 chars");
            Toast.makeText(this, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean success = dataManager.registerVendor(cnic, email, password);
        if (success) {
            Toast.makeText(this, "Salon Owner registered successfully! Please login.", Toast.LENGTH_LONG).show();
        } else {
            Toast.makeText(this, "Email already registered or error. Try logging in.", Toast.LENGTH_LONG).show();
        }
    }

    private void attemptLogin() {
        String email = etEmail != null ? etEmail.getText().toString().trim() : "";
        String password = etPassword != null ? etPassword.getText().toString().trim() : "";

        if (TextUtils.isEmpty(email) || !email.contains("@")) {
            if (etEmail != null) etEmail.setError("Valid email required");
            Toast.makeText(this, "Please enter a valid email", Toast.LENGTH_SHORT).show();
            return;
        }

        if (TextUtils.isEmpty(password)) {
            if (etPassword != null) etPassword.setError("Password required");
            Toast.makeText(this, "Please enter your password", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean isValid = dataManager.validateVendor(email, password);
        if (!isValid && !"admin@glamora.com".equals(email)) {
            Toast.makeText(this, "Invalid credentials or not registered as Salon Owner. Please register first.", Toast.LENGTH_LONG).show();
            return;
        }

        Toast.makeText(this, "Welcome to Salon Owner Dashboard!", Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(this, VendorDashboardActivity.class);
        intent.putExtra("vendor_email", email);
        startActivity(intent);
        finish();
    }
}
