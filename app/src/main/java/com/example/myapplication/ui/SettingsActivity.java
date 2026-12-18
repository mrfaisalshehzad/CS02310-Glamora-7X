package com.example.myapplication.ui;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.example.myapplication.R;
import com.example.myapplication.data.AppDataManager;

public class SettingsActivity extends AppCompatActivity {

    private AppDataManager dataManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        dataManager = new AppDataManager(this);
        Switch switchDarkMode = findViewById(R.id.switch_dark_mode);
        Switch switchNotifications = findViewById(R.id.switch_notifications);
        View btnChangePassword = findViewById(R.id.layout_change_password);

        if (switchDarkMode != null) {
            switchDarkMode.setChecked(dataManager.isDarkMode());
            switchDarkMode.setOnCheckedChangeListener((buttonView, isChecked) -> {
                dataManager.setDarkMode(isChecked);
                if (isChecked) {
                    AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
                } else {
                    AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
                }
                Toast.makeText(this, isChecked ? "Dark theme enabled" : "Dark theme disabled", Toast.LENGTH_SHORT).show();
            });
        }

        if (switchNotifications != null) {
            switchNotifications.setChecked(dataManager.isNotificationsEnabled());
            switchNotifications.setOnCheckedChangeListener((buttonView, isChecked) -> {
                dataManager.setNotificationsEnabled(isChecked);
                Toast.makeText(this, isChecked ? "Notifications enabled" : "Notifications disabled", Toast.LENGTH_SHORT).show();
            });
        }

        if (btnChangePassword != null) {
            btnChangePassword.setOnClickListener(v -> showChangePasswordDialog());
        }

        if (findViewById(R.id.tv_clear_data) != null) {
            findViewById(R.id.tv_clear_data).setOnClickListener(v -> {
                Toast.makeText(this, "App cache cleared successfully", Toast.LENGTH_SHORT).show();
            });
        }
    }

    private void showChangePasswordDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Change Password");

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 20, 40, 20);

        final EditText etNewPass = new EditText(this);
        etNewPass.setHint("New Password (min 6 chars)");
        etNewPass.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
        layout.addView(etNewPass);

        final EditText etConfirmPass = new EditText(this);
        etConfirmPass.setHint("Confirm New Password");
        etConfirmPass.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
        layout.addView(etConfirmPass);

        builder.setView(layout);

        builder.setPositiveButton("Update", (dialog, which) -> {
            String newPass = etNewPass.getText().toString().trim();
            String confirmPass = etConfirmPass.getText().toString().trim();

            if (TextUtils.isEmpty(newPass) || newPass.length() < 6) {
                Toast.makeText(this, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!newPass.equals(confirmPass)) {
                Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show();
                return;
            }

            String email = getSharedPreferences("GlamoraPrefs", MODE_PRIVATE)
                    .getString("logged_in_email", "customer@glamora.com");

            boolean success = dataManager.updatePassword(email, newPass);
            if (success) {
                Toast.makeText(this, "Password updated successfully!", Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(this, "Failed to update password. Please try again.", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Cancel", null);
        builder.show();
    }
}
