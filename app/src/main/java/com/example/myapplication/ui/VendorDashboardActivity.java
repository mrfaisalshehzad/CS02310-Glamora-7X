package com.example.myapplication.ui;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.myapplication.R;
import com.example.myapplication.data.AppDataManager;
import com.example.myapplication.data.DatabaseHelper;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class VendorDashboardActivity extends AppCompatActivity {

    private EditText etName, etSubtitle, etCategory, etService1, etService2;
    private LinearLayout containerSalons, containerBookings;
    private TextView tabToday, tabUpcoming;
    private AppDataManager dataManager;
    private DatabaseHelper databaseHelper;
    private String vendorEmail = "owner@vendor.com";
    private String editingSalonName = null;
    private boolean showingTodayBookings = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vendor_dashboard);

        dataManager = new AppDataManager(this);
        databaseHelper = new DatabaseHelper(this);

        if (getIntent() != null && getIntent().hasExtra("vendor_email")) {
            vendorEmail = getIntent().getStringExtra("vendor_email");
        }

        etName = findViewById(R.id.et_vendor_salon_name);
        etSubtitle = findViewById(R.id.et_vendor_salon_subtitle);
        etCategory = findViewById(R.id.et_vendor_salon_category);
        etService1 = findViewById(R.id.et_vendor_service_1);
        etService2 = findViewById(R.id.et_vendor_service_2);
        containerSalons = findViewById(R.id.container_vendor_salons);
        containerBookings = findViewById(R.id.container_vendor_bookings);
        tabToday = findViewById(R.id.tab_vendor_today);
        tabUpcoming = findViewById(R.id.tab_vendor_upcoming);

        TextView tvSub = findViewById(R.id.tv_vendor_subtitle);
        if (tvSub != null) {
            tvSub.setText("Managing as: " + vendorEmail);
        }

        if (findViewById(R.id.btn_vendor_save_salon) != null) {
            findViewById(R.id.btn_vendor_save_salon).setOnClickListener(v -> saveSalon());
        }

        if (findViewById(R.id.btn_vendor_logout) != null) {
            findViewById(R.id.btn_vendor_logout).setOnClickListener(v -> {
                Toast.makeText(this, "Logged out from Salon Owner portal", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(this, LoginActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            });
        }

        if (tabToday != null) tabToday.setOnClickListener(v -> selectBookingTab(true));
        if (tabUpcoming != null) tabUpcoming.setOnClickListener(v -> selectBookingTab(false));

        refreshSalonsList();
        loadVendorBookings();
    }

    private void selectBookingTab(boolean today) {
        showingTodayBookings = today;
        int white = ContextCompat.getColor(this, R.color.white);
        int darkPurple = ContextCompat.getColor(this, R.color.dark_purple);

        if (tabToday != null && tabUpcoming != null) {
            tabToday.setBackgroundResource(today ? R.drawable.bg_time_selected : R.drawable.bg_time_unselected);
            tabUpcoming.setBackgroundResource(today ? R.drawable.bg_time_unselected : R.drawable.bg_time_selected);
            tabToday.setTextColor(today ? white : darkPurple);
            tabUpcoming.setTextColor(today ? darkPurple : white);
        }
        loadVendorBookings();
    }

    private void refreshSalonsList() {
        if (containerSalons == null) return;
        containerSalons.removeAllViews();

        List<AppDataManager.SalonItem> salons = dataManager.getSalons();
        for (AppDataManager.SalonItem salon : salons) {
            if (salon.ownerEmail != null && salon.ownerEmail.equalsIgnoreCase(vendorEmail)) {
                View card = getLayoutInflater().inflate(R.layout.item_vendor_salon, containerSalons, false);
                TextView tvName = card.findViewById(R.id.tv_admin_salon_item_name);
                TextView tvSub = card.findViewById(R.id.tv_admin_salon_item_sub);
                View btnEdit = card.findViewById(R.id.btn_admin_edit);
                View btnDelete = card.findViewById(R.id.btn_admin_delete);

                if (tvName != null) tvName.setText(salon.name);
                if (tvSub != null) tvSub.setText(salon.subtitle + " | " + salon.category);

                if (btnEdit != null) {
                    btnEdit.setOnClickListener(v -> {
                        editingSalonName = salon.name;
                        if (etName != null) etName.setText(salon.name);
                        if (etSubtitle != null) etSubtitle.setText(salon.subtitle);
                        if (etCategory != null) etCategory.setText(salon.category);
                        if (salon.services != null && !salon.services.isEmpty()) {
                            if (etService1 != null) etService1.setText(salon.services.get(0).name + ", " + salon.services.get(0).price + ", " + salon.services.get(0).duration);
                            if (etService2 != null && salon.services.size() > 1) {
                                etService2.setText(salon.services.get(1).name + ", " + salon.services.get(1).price + ", " + salon.services.get(1).duration);
                            }
                        }
                        Toast.makeText(this, "Editing " + salon.name, Toast.LENGTH_SHORT).show();
                    });
                }

                if (btnDelete != null) {
                    btnDelete.setOnClickListener(v -> {
                        dataManager.deleteSalon(salon.name);
                        Toast.makeText(this, "Deleted " + salon.name, Toast.LENGTH_SHORT).show();
                        refreshSalonsList();
                        loadVendorBookings();
                    });
                }

                containerSalons.addView(card);
            }
        }
    }

    private void loadVendorBookings() {
        if (containerBookings == null) return;
        containerBookings.removeAllViews();

        List<String> mySalonNames = new ArrayList<>();
        List<AppDataManager.SalonItem> salons = dataManager.getSalons();
        for (AppDataManager.SalonItem salon : salons) {
            if (salon.ownerEmail != null && salon.ownerEmail.equalsIgnoreCase(vendorEmail)) {
                mySalonNames.add(salon.name);
            }
        }

        if (mySalonNames.isEmpty()) {
            showEmptyBookingMessage("No salons added yet. Add a salon above to receive bookings.");
            return;
        }

        int count = 0;
        Cursor cursor = databaseHelper.getAllBookings();
        if (cursor != null) {
            try {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH);
                sdf.setLenient(false);
                String todayStr = sdf.format(new Date());
                Date todayDate = sdf.parse(todayStr);

                while (cursor.moveToNext()) {
                    String salonName = cursor.getString(cursor.getColumnIndexOrThrow("salon_name"));
                    if (mySalonNames.contains(salonName)) {
                        String userEmail = cursor.getString(cursor.getColumnIndexOrThrow("user_email"));
                        String customerName = cursor.getString(cursor.getColumnIndexOrThrow("customer_name"));
                        String customerPhone = cursor.getString(cursor.getColumnIndexOrThrow("customer_phone"));
                        String serviceName = cursor.getString(cursor.getColumnIndexOrThrow("service_name"));
                        String dateTime = cursor.getString(cursor.getColumnIndexOrThrow("booking_datetime"));
                        String totalPrice = cursor.getString(cursor.getColumnIndexOrThrow("total_price"));

                        if (customerName == null || customerName.isEmpty()) customerName = userEmail;
                        if (customerPhone == null || customerPhone.isEmpty()) customerPhone = "N/A";

                        boolean isToday = false;
                        boolean isUpcoming = false;

                        if (dateTime != null && !dateTime.isEmpty()) {
                            try {
                                String datePart = dateTime.split(",")[0].trim();
                                Date bookingDate = sdf.parse(datePart);
                                if (bookingDate != null && todayDate != null) {
                                    if (bookingDate.equals(todayDate)) {
                                        isToday = true;
                                    } else if (bookingDate.after(todayDate)) {
                                        isUpcoming = true;
                                    }
                                }
                            } catch (Exception e) {
                                if (dateTime.contains(todayStr)) {
                                    isToday = true;
                                }
                            }
                        }

                        if (showingTodayBookings && isToday) {
                            addBookingCard(salonName, customerName, customerPhone, serviceName, dateTime, totalPrice);
                            count++;
                        } else if (!showingTodayBookings && isUpcoming) {
                            addBookingCard(salonName, customerName, customerPhone, serviceName, dateTime, totalPrice);
                            count++;
                        }
                    }
                }
            } catch (Exception ignored) {
            } finally {
                cursor.close();
            }
        }

        if (count == 0) {
            showEmptyBookingMessage(showingTodayBookings ? "No bookings for today." : "No upcoming future bookings.");
        }
    }

    private void addBookingCard(String salon, String customerName, String customerPhone, String service, String dateTime, String total) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(16), dp(16), dp(16));
        card.setBackgroundResource(R.drawable.bg_ticket_card);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(0, dp(12), 0, 0);
        card.setLayoutParams(params);

        TextView tvSalon = createText(salon, 18, R.color.dark_purple, true);
        TextView tvCust = createText("Client: " + customerName + " | Ph: " + customerPhone, 13, R.color.subtext_grey, false);
        TextView tvDetails = createText(service + " • " + dateTime, 13, R.color.subtext_grey, false);
        TextView tvPrice = createText("Earnings: " + total, 15, R.color.raspberry, true);

        card.addView(tvSalon);
        card.addView(tvCust);
        card.addView(tvDetails);
        card.addView(tvPrice);

        containerBookings.addView(card);
    }

    private TextView createText(String value, int size, int color, boolean bold) {
        TextView tv = new TextView(this);
        tv.setText(value);
        tv.setTextSize(size);
        tv.setTextColor(ContextCompat.getColor(this, color));
        tv.setTypeface(null, bold ? android.graphics.Typeface.BOLD : android.graphics.Typeface.NORMAL);
        return tv;
    }

    private void showEmptyBookingMessage(String msg) {
        TextView tv = new TextView(this);
        tv.setText(msg);
        tv.setTextSize(14);
        tv.setTextColor(ContextCompat.getColor(this, R.color.subtext_grey));
        tv.setGravity(Gravity.CENTER);
        tv.setPadding(12, 30, 12, 30);
        containerBookings.addView(tv);
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private void saveSalon() {
        String name = etName != null ? etName.getText().toString().trim() : "";
        String sub = etSubtitle != null ? etSubtitle.getText().toString().trim() : "";
        String cat = etCategory != null ? etCategory.getText().toString().trim() : "";
        String s1 = etService1 != null ? etService1.getText().toString().trim() : "";
        String s2 = etService2 != null ? etService2.getText().toString().trim() : "";

        if (TextUtils.isEmpty(name)) {
            if (etName != null) etName.setError("Required");
            Toast.makeText(this, "Please enter salon name", Toast.LENGTH_SHORT).show();
            return;
        }
        if (TextUtils.isEmpty(sub)) sub = "Lahore. Open 10 am to 9 pm";
        if (TextUtils.isEmpty(cat)) cat = "Hair";

        List<AppDataManager.ServiceItem> services = new ArrayList<>();
        if (!TextUtils.isEmpty(s1)) {
            String[] parts = s1.split(",");
            String sName = parts[0].trim();
            String sPrice = parts.length > 1 ? parts[1].trim() : "Rs 1,500";
            String sDur = parts.length > 2 ? parts[2].trim() : "45 minutes";
            services.add(new AppDataManager.ServiceItem(sName, sPrice, sDur));
        } else {
            services.add(new AppDataManager.ServiceItem("Haircut", "Rs 1,500", "45 minutes"));
        }

        if (!TextUtils.isEmpty(s2)) {
            String[] parts = s2.split(",");
            String sName = parts[0].trim();
            String sPrice = parts.length > 1 ? parts[1].trim() : "Rs 2,000";
            String sDur = parts.length > 2 ? parts[2].trim() : "45 minutes";
            services.add(new AppDataManager.ServiceItem(sName, sPrice, sDur));
        }

        if (editingSalonName != null) {
            dataManager.updateSalon(vendorEmail, editingSalonName, name, sub, cat, services);
            Toast.makeText(this, "Salon updated successfully!", Toast.LENGTH_LONG).show();
            editingSalonName = null;
        } else {
            dataManager.addSalon(vendorEmail, name, sub, cat, services);
            Toast.makeText(this, "Salon added successfully!", Toast.LENGTH_LONG).show();
        }

        if (etName != null) etName.setText("");
        if (etSubtitle != null) etSubtitle.setText("");
        if (etCategory != null) etCategory.setText("");
        if (etService1 != null) etService1.setText("");
        if (etService2 != null) etService2.setText("");

        refreshSalonsList();
        loadVendorBookings();
    }
}
