package com.example.myapplication.ui;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.R;
import com.example.myapplication.data.AppDataManager;
import com.example.myapplication.data.DatabaseHelper;

import java.util.List;
import java.util.Locale;

public class AdminDashboardActivity extends AppCompatActivity {

    private LinearLayout containerSalons;
    private AppDataManager dataManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        dataManager = new AppDataManager(this);
        containerSalons = findViewById(R.id.container_salons_list);

        if (findViewById(R.id.btn_admin_logout) != null) {
            findViewById(R.id.btn_admin_logout).setOnClickListener(v -> {
                Toast.makeText(this, "Admin Logged Out", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(this, LoginActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            });
        }

        refreshSalonsList();
        updateStats();
    }

    private void updateStats() {
        List<AppDataManager.SalonItem> salons = dataManager.getSalons();
        int totalSalons = salons.size();

        int totalBookings = 0;
        long totalRevenue = 0;

        DatabaseHelper dbHelper = new DatabaseHelper(this);
        Cursor cursor = dbHelper.getAllBookings();
        if (cursor != null) {
            try {
                while (cursor.moveToNext()) {
                    totalBookings++;
                    String priceStr = cursor.getString(cursor.getColumnIndexOrThrow("total_price"));
                    if (priceStr != null) {
                        String cleaned = priceStr.replaceAll("[^0-9]", "");
                        if (!cleaned.isEmpty()) {
                            totalRevenue += Long.parseLong(cleaned);
                        }
                    }
                }
            } finally {
                cursor.close();
            }
        }

        TextView tvSalons = findViewById(R.id.tv_admin_total_salons);
        TextView tvBookings = findViewById(R.id.tv_admin_total_bookings);
        TextView tvRevenue = findViewById(R.id.tv_admin_total_revenue);

        if (tvSalons != null) tvSalons.setText(getString(R.string.total_salons_format, totalSalons));
        if (tvBookings != null) tvBookings.setText(getString(R.string.total_bookings_format, totalBookings));
        if (tvRevenue != null) {
            String revenueFormatted = String.format(Locale.ENGLISH, "%,d", totalRevenue);
            tvRevenue.setText(getString(R.string.total_revenue_format, revenueFormatted));
        }
    }

    private void refreshSalonsList() {
        if (containerSalons == null) return;
        containerSalons.removeAllViews();

        List<AppDataManager.SalonItem> salons = dataManager.getSalons();
        for (AppDataManager.SalonItem salon : salons) {
            View card = getLayoutInflater().inflate(R.layout.item_admin_salon, containerSalons, false);
            TextView tvName = card.findViewById(R.id.tv_admin_salon_item_name);
            TextView tvSub = card.findViewById(R.id.tv_admin_salon_item_sub);

            if (tvName != null) tvName.setText(salon.name);
            if (tvSub != null) tvSub.setText(salon.subtitle + " | " + salon.category + " (Owner: " + salon.ownerEmail + ")");

            containerSalons.addView(card);
        }
    }
}
