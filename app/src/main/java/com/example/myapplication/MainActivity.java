package com.example.myapplication;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.content.ContextCompat;

import com.example.myapplication.data.AppDataManager;
import com.example.myapplication.ui.MyBookingsActivity;
import com.example.myapplication.ui.MyFavouritesActivity;
import com.example.myapplication.ui.ProfileActivity;
import com.example.myapplication.ui.SalonDetailsActivity;
import com.example.myapplication.ui.SettingsActivity;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class MainActivity extends AppCompatActivity {

    private View catHair, catMakeup, catNails, catFacial;
    private TextView tvCatHair, tvCatMakeup, tvCatNails, tvCatFacial;
    private LinearLayout containerMainSalons;
    private AppDataManager dataManager;
    private final Set<String> selectedCategories = new HashSet<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        dataManager = new AppDataManager(this);
        if (dataManager.isDarkMode()) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        }

        setContentView(R.layout.activity_main);

        setupActionBar();

        catHair = findViewById(R.id.cat_hair);
        catMakeup = findViewById(R.id.cat_makeup);
        catNails = findViewById(R.id.cat_nails);
        catFacial = findViewById(R.id.cat_facial);

        tvCatHair = findViewById(R.id.tv_cat_hair);
        tvCatMakeup = findViewById(R.id.tv_cat_makeup);
        tvCatNails = findViewById(R.id.tv_cat_nails);
        tvCatFacial = findViewById(R.id.tv_cat_facial);
        containerMainSalons = findViewById(R.id.container_main_salons);

        // Default select Hair category
        selectedCategories.add("Hair");

        // Multi-select category clicks
        if (catHair != null) catHair.setOnClickListener(v -> toggleCategory("Hair", catHair, tvCatHair));
        if (catMakeup != null) catMakeup.setOnClickListener(v -> toggleCategory("Makeup", catMakeup, tvCatMakeup));
        if (catNails != null) catNails.setOnClickListener(v -> toggleCategory("Nails", catNails, tvCatNails));
        if (catFacial != null) catFacial.setOnClickListener(v -> toggleCategory("Facial", catFacial, tvCatFacial));

        // Main Search Bar click listener
        if (findViewById(R.id.btn_main_search_bar) != null) {
            findViewById(R.id.btn_main_search_bar).setOnClickListener(v -> openSearchDialog());
        }

        if (findViewById(R.id.nav_bookings) != null) {
            findViewById(R.id.nav_bookings).setOnClickListener(v ->
                    startActivity(new Intent(this, MyBookingsActivity.class))
            );
        }

        if (findViewById(R.id.nav_profile) != null) {
            findViewById(R.id.nav_profile).setOnClickListener(v ->
                    startActivity(new Intent(this, ProfileActivity.class))
            );
        }

        loadSalonsList();
    }

    private void toggleCategory(String name, View view, TextView tv) {
        int darkPurple = ContextCompat.getColor(this, R.color.dark_purple);
        int gold = ContextCompat.getColor(this, R.color.gold);

        if (selectedCategories.contains(name)) {
            selectedCategories.remove(name);
            view.setBackgroundResource(R.drawable.bg_category_unselected);
            tv.setTextColor(darkPurple);
            Toast.makeText(this, "Deselected: " + name, Toast.LENGTH_SHORT).show();
        } else {
            selectedCategories.add(name);
            view.setBackgroundResource(R.drawable.bg_category_selected);
            tv.setTextColor(gold);
            Toast.makeText(this, "Selected: " + name, Toast.LENGTH_SHORT).show();
        }
    }

    private void openSearchDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Search Salons or Services");
        final EditText input = new EditText(this);
        input.setHint("Enter salon or service name");
        builder.setView(input);
        builder.setPositiveButton("Search", (dialog, which) -> {
            String query = input.getText().toString().trim();
            if (!query.isEmpty()) {
                AppDataManager.SearchResult result = dataManager.findSalonOrService(query);
                if (result != null) {
                    Toast.makeText(this, "Found: " + result.salonName, Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(this, SalonDetailsActivity.class);
                    intent.putExtra("salon_name", result.salonName);
                    intent.putExtra("salon_subtitle", result.salonSubtitle);
                    intent.putStringArrayListExtra("selected_categories", new ArrayList<>(result.matchingCategories));
                    startActivity(intent);
                } else {
                    Toast.makeText(this, "Not found", Toast.LENGTH_LONG).show();
                }
            }
        });
        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());
        builder.show();
    }

    private void setupActionBar() {
        View fav = findViewById(R.id.action_bar_favourites);
        View settings = findViewById(R.id.action_bar_settings);

        if (fav != null) fav.setOnClickListener(v -> startActivity(new Intent(this, MyFavouritesActivity.class)));
        if (settings != null) settings.setOnClickListener(v -> startActivity(new Intent(this, SettingsActivity.class)));
    }

    private void loadSalonsList() {
        if (containerMainSalons == null) return;
        containerMainSalons.removeAllViews();

        List<AppDataManager.SalonItem> salons = dataManager.getSalons();

        if (salons.isEmpty()) {
            TextView tvEmpty = new TextView(this);
            tvEmpty.setText(getString(R.string.no_salons_owner_msg));
            tvEmpty.setTextSize(14);
            tvEmpty.setTextColor(ContextCompat.getColor(this, R.color.subtext_grey));
            tvEmpty.setGravity(Gravity.CENTER);
            tvEmpty.setPadding(12, 40, 12, 40);
            containerMainSalons.addView(tvEmpty);
            return;
        }

        for (AppDataManager.SalonItem salon : salons) {
            addSalonCard(salon);
        }
    }

    private void addSalonCard(AppDataManager.SalonItem salon) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(0, 0, 0, dp(16));

        RelativeLayout banner = new RelativeLayout(this);
        LinearLayout.LayoutParams bannerParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(180)
        );
        banner.setLayoutParams(bannerParams);
        banner.setBackgroundResource(R.drawable.bg_salon_card_magenta);

        ImageView ivHeart = new ImageView(this);
        boolean isFav = dataManager.isFavourite(salon.name);
        ivHeart.setImageResource(isFav ? R.drawable.ic_heart_filled : R.drawable.ic_heart_outline);
        RelativeLayout.LayoutParams heartParams = new RelativeLayout.LayoutParams(dp(40), dp(40));
        heartParams.addRule(RelativeLayout.ALIGN_PARENT_END);
        heartParams.setMargins(0, dp(12), dp(12), 0);
        ivHeart.setLayoutParams(heartParams);

        ivHeart.setOnClickListener(v -> {
            boolean currentFav = dataManager.isFavourite(salon.name);
            boolean newFav = !currentFav;
            dataManager.setFavourite(salon.name, newFav);
            ivHeart.setImageResource(newFav ? R.drawable.ic_heart_filled : R.drawable.ic_heart_outline);
            Toast.makeText(this, newFav ? salon.name + " added to Favourites" : salon.name + " removed from Favourites", Toast.LENGTH_SHORT).show();
        });

        banner.addView(ivHeart);

        TextView tvName = new TextView(this);
        tvName.setText(salon.name);
        tvName.setTextSize(18);
        tvName.setTextColor(ContextCompat.getColor(this, R.color.dark_purple));
        tvName.setTypeface(null, android.graphics.Typeface.BOLD);
        tvName.setPadding(0, dp(8), 0, 0);

        TextView tvSub = new TextView(this);
        tvSub.setText(getString(R.string.salon_category_format, salon.subtitle, salon.category));
        tvSub.setTextSize(13);
        tvSub.setTextColor(ContextCompat.getColor(this, R.color.subtext_grey));

        card.addView(banner);
        card.addView(tvName);
        card.addView(tvSub);

        card.setClickable(true);
        card.setFocusable(true);
        card.setOnClickListener(v -> {
            Intent intent = new Intent(this, SalonDetailsActivity.class);
            intent.putExtra("salon_name", salon.name);
            intent.putExtra("salon_subtitle", salon.subtitle);
            intent.putStringArrayListExtra("selected_categories", new ArrayList<>(selectedCategories));
            startActivity(intent);
        });

        containerMainSalons.addView(card);
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadSalonsList();
    }

    private void selectCategory(String name, View selectedView) {
        toggleCategory(name, selectedView, null);
    }
}
