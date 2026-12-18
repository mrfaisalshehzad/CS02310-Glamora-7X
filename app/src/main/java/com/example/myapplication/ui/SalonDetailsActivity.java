package com.example.myapplication.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.content.ContextCompat;

import com.example.myapplication.R;
import com.example.myapplication.data.AppDataManager;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SalonDetailsActivity extends AppCompatActivity {

    private String salonName = "Rose Studio";
    private String salonSubtitle = "Gulberg, Lahore. Open 11 am to 9 pm";

    private TextView tvSalonName;
    private TextView tvSalonSubtitle;
    private ImageView ivHeart;
    private LinearLayout containerServicesList;

    private ArrayList<String> selectedCategories = new ArrayList<>();
    private final Map<AppDataManager.ServiceItem, Boolean> serviceSelectionMap = new HashMap<>();
    private final List<AppDataManager.ServiceItem> currentSalonServices = new ArrayList<>();

    private AppDataManager dataManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        dataManager = new AppDataManager(this);
        if (dataManager.isDarkMode()) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        }

        setContentView(R.layout.activity_salon_details);

        if (getIntent() != null) {
            if (getIntent().hasExtra("salon_name")) {
                salonName = getIntent().getStringExtra("salon_name");
            }
            if (getIntent().hasExtra("salon_subtitle")) {
                salonSubtitle = getIntent().getStringExtra("salon_subtitle");
            }
            if (getIntent().hasExtra("selected_categories")) {
                selectedCategories = getIntent().getStringArrayListExtra("selected_categories");
            }
        }

        tvSalonName = findViewById(R.id.tv_salon_name);
        tvSalonSubtitle = findViewById(R.id.tv_salon_subtitle);
        ivHeart = findViewById(R.id.iv_heart);
        containerServicesList = findViewById(R.id.container_services_list);

        if (tvSalonName != null) tvSalonName.setText(salonName);
        if (tvSalonSubtitle != null) tvSalonSubtitle.setText(salonSubtitle);

        setupActionBar();
        loadServicesForSalon();

        // Update heart icon state
        boolean isFav = dataManager.isFavourite(salonName);
        if (ivHeart != null) {
            ivHeart.setImageResource(isFav ? R.drawable.ic_heart_filled : R.drawable.ic_heart_outline);
            ivHeart.setOnClickListener(v -> {
                boolean currentFav = dataManager.isFavourite(salonName);
                boolean newFav = !currentFav;
                dataManager.setFavourite(salonName, newFav);
                ivHeart.setImageResource(newFav ? R.drawable.ic_heart_filled : R.drawable.ic_heart_outline);
                Toast.makeText(this, newFav ? salonName + " saved to Favourites" : salonName + " removed from Favourites", Toast.LENGTH_SHORT).show();
            });
        }

        if (findViewById(R.id.btn_choose_date_time) != null) {
            findViewById(R.id.btn_choose_date_time).setOnClickListener(v -> {
                List<String> names = new ArrayList<>();
                int totalPrice = 0;

                for (Map.Entry<AppDataManager.ServiceItem, Boolean> entry : serviceSelectionMap.entrySet()) {
                    if (entry.getValue()) {
                        names.add(entry.getKey().name);
                        try {
                            String numOnly = entry.getKey().price.replaceAll("[^0-9]", "");
                            if (!numOnly.isEmpty()) {
                                totalPrice += Integer.parseInt(numOnly);
                            }
                        } catch (Exception ignored) {
                        }
                    }
                }

                if (names.isEmpty()) {
                    Toast.makeText(this, "Please select at least one service", Toast.LENGTH_SHORT).show();
                    return;
                }

                String combinedServices = String.join(", ", names);
                String combinedPrice = "Rs " + String.format("%,d", totalPrice);

                Intent intent = new Intent(this, BookingActivity.class);
                intent.putExtra("salon_name", salonName);
                intent.putExtra("service_name", combinedServices);
                intent.putExtra("service_price", combinedPrice);
                startActivity(intent);
            });
        }
    }

    private void setupActionBar() {
        View fav = findViewById(R.id.action_bar_favourites);
        View settings = findViewById(R.id.action_bar_settings);

        if (fav != null) fav.setOnClickListener(v -> startActivity(new Intent(this, MyFavouritesActivity.class)));
        if (settings != null) settings.setOnClickListener(v -> startActivity(new Intent(this, SettingsActivity.class)));
    }

    private void loadServicesForSalon() {
        List<AppDataManager.SalonItem> salons = dataManager.getSalons();
        currentSalonServices.clear();

        for (AppDataManager.SalonItem item : salons) {
            if (item.name.equalsIgnoreCase(salonName)) {
                if (item.services != null) {
                    currentSalonServices.addAll(item.services);
                }
                break;
            }
        }

        if (currentSalonServices.isEmpty()) {
            currentSalonServices.add(new AppDataManager.ServiceItem("Haircut", "Rs 1,500", "45 minutes"));
            currentSalonServices.add(new AppDataManager.ServiceItem("Facial", "Rs 3,000", "60 minutes"));
            currentSalonServices.add(new AppDataManager.ServiceItem("Manicure", "Rs 1,200", "30 minutes"));
        }

        // Filter services based on selectedCategories
        List<AppDataManager.ServiceItem> filteredServices = new ArrayList<>();
        if (selectedCategories == null || selectedCategories.isEmpty()) {
            filteredServices.addAll(currentSalonServices);
        } else {
            for (AppDataManager.ServiceItem service : currentSalonServices) {
                boolean match = false;
                String sName = service.name.toLowerCase();

                for (String cat : selectedCategories) {
                    String c = cat.toLowerCase();
                    if (c.contains("hair") && (sName.contains("hair") || sName.contains("cut") || sName.contains("color") || sName.contains("blow") || sName.contains("style"))) {
                        match = true;
                    } else if (c.contains("makeup") && (sName.contains("makeup") || sName.contains("bridal") || sName.contains("party") || sName.contains("glam"))) {
                        match = true;
                    } else if (c.contains("nail") && (sName.contains("nail") || sName.contains("manicure") || sName.contains("pedicure") || sName.contains("polish"))) {
                        match = true;
                    } else if (c.contains("facial") && (sName.contains("facial") || sName.contains("skin") || sName.contains("clean") || sName.contains("glow"))) {
                        match = true;
                    } else if (sName.contains(c)) {
                        match = true;
                    }
                }
                if (match) {
                    filteredServices.add(service);
                }
            }

            if (filteredServices.isEmpty()) {
                filteredServices.addAll(currentSalonServices);
            }
        }

        serviceSelectionMap.clear();
        for (int i = 0; i < filteredServices.size(); i++) {
            serviceSelectionMap.put(filteredServices.get(i), i == 0);
        }

        renderServicesUI(filteredServices);
    }

    private void renderServicesUI(List<AppDataManager.ServiceItem> services) {
        if (containerServicesList == null) return;
        containerServicesList.removeAllViews();

        for (AppDataManager.ServiceItem service : services) {
            boolean isSelected = Boolean.TRUE.equals(serviceSelectionMap.get(service));

            LinearLayout serviceCard = new LinearLayout(this);
            serviceCard.setOrientation(LinearLayout.VERTICAL);
            serviceCard.setPadding(0, dp(12), 0, dp(12));
            serviceCard.setClickable(true);
            serviceCard.setFocusable(true);

            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.BOTTOM);

            TextView tvName = new TextView(this);
            tvName.setText((isSelected ? "✓ " : "") + service.name);
            tvName.setTextSize(18);
            tvName.setTextColor(ContextCompat.getColor(this, R.color.white));
            tvName.setTypeface(null, android.graphics.Typeface.BOLD);

            TextView tvDots = new TextView(this);
            tvDots.setText(R.string.dots);
            tvDots.setTextSize(14);
            tvDots.setTextColor(ContextCompat.getColor(this, R.color.subtext_grey));
            tvDots.setSingleLine(true);
            LinearLayout.LayoutParams dotsParams = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            dotsParams.setMargins(dp(4), 0, dp(4), 0);
            tvDots.setLayoutParams(dotsParams);

            TextView tvPrice = new TextView(this);
            tvPrice.setText(service.price);
            tvPrice.setTextSize(16);
            tvPrice.setTextColor(ContextCompat.getColor(this, R.color.gold));
            tvPrice.setTypeface(null, android.graphics.Typeface.BOLD);

            row.addView(tvName);
            row.addView(tvDots);
            row.addView(tvPrice);

            TextView tvDuration = new TextView(this);
            tvDuration.setText(service.duration);
            tvDuration.setTextSize(13);
            tvDuration.setTextColor(ContextCompat.getColor(this, R.color.subtext_grey));
            tvDuration.setPadding(0, dp(2), 0, 0);

            serviceCard.addView(row);
            serviceCard.addView(tvDuration);

            serviceCard.setOnClickListener(v -> {
                boolean current = Boolean.TRUE.equals(serviceSelectionMap.get(service));
                serviceSelectionMap.put(service, !current);
                renderServicesUI(services);
                Toast.makeText(this, service.name + (!current ? " added" : " removed"), Toast.LENGTH_SHORT).show();
            });

            containerServicesList.addView(serviceCard);
        }
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }
}
