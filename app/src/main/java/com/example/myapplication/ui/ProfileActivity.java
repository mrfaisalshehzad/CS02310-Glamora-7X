package com.example.myapplication.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.example.myapplication.MainActivity;
import com.example.myapplication.R;
import com.example.myapplication.data.AppDataManager;

public class ProfileActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        AppDataManager dm = new AppDataManager(this);
        if (dm.isDarkMode()) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        }

        setContentView(R.layout.activity_profile);

        setupActionBar();

        TextView tvEmail = findViewById(R.id.tv_profile_email);
        if (tvEmail != null) {
            String loggedEmail = getSharedPreferences("GlamoraPrefs", MODE_PRIVATE)
                    .getString("logged_in_email", "customer@glamora.com");
            tvEmail.setText(getString(R.string.email_format, loggedEmail));
        }

        if (findViewById(R.id.item_switch_to_vendor) != null) {
            findViewById(R.id.item_switch_to_vendor).setOnClickListener(v -> {
                Toast.makeText(this, "Opening Salon Owner Portal...", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(this, VendorAuthActivity.class);
                startActivity(intent);
            });
        }

        if (findViewById(R.id.item_logout) != null) {
            findViewById(R.id.item_logout).setOnClickListener(v -> {
                Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(this, LoginActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            });
        }

        if (findViewById(R.id.nav_home) != null) {
            findViewById(R.id.nav_home).setOnClickListener(v -> {
                Intent intent = new Intent(this, MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                finish();
            });
        }

        if (findViewById(R.id.nav_bookings) != null) {
            findViewById(R.id.nav_bookings).setOnClickListener(v -> {
                startActivity(new Intent(this, MyBookingsActivity.class));
                finish();
            });
        }
    }

    private void setupActionBar() {
        View fav = findViewById(R.id.action_bar_favourites);
        View settings = findViewById(R.id.action_bar_settings);

        if (fav != null) fav.setOnClickListener(v -> startActivity(new Intent(this, MyFavouritesActivity.class)));
        if (settings != null) settings.setOnClickListener(v -> startActivity(new Intent(this, SettingsActivity.class)));
    }
}
