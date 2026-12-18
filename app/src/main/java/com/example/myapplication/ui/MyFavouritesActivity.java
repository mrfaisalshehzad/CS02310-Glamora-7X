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

import com.example.myapplication.MainActivity;
import com.example.myapplication.R;
import com.example.myapplication.data.AppDataManager;

import java.util.List;

public class MyFavouritesActivity extends AppCompatActivity {

    private LinearLayout containerFavourites;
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

        setContentView(R.layout.activity_my_favourites);

        setupActionBar();

        containerFavourites = findViewById(R.id.container_favourites_list);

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

        loadFavourites();
    }

    private void loadFavourites() {
        if (containerFavourites == null) return;
        containerFavourites.removeAllViews();

        List<AppDataManager.SalonItem> salons = dataManager.getSalons();
        int favCount = 0;

        for (AppDataManager.SalonItem salon : salons) {
            if (dataManager.isFavourite(salon.name)) {
                favCount++;
                addFavouriteCard(salon);
            }
        }

        if (favCount == 0) {
            TextView tvEmpty = new TextView(this);
            tvEmpty.setText(getString(R.string.no_fav_salons_msg));
            tvEmpty.setTextSize(14);
            tvEmpty.setTextColor(ContextCompat.getColor(this, R.color.subtext_grey));
            tvEmpty.setGravity(Gravity.CENTER);
            tvEmpty.setPadding(12, 50, 12, 50);
            containerFavourites.addView(tvEmpty);
        }
    }

    private void addFavouriteCard(AppDataManager.SalonItem salon) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(14), dp(14), dp(14), dp(14));
        card.setBackgroundResource(R.drawable.bg_ticket_card);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(0, 0, 0, dp(16));
        card.setLayoutParams(params);

        View thumb = new View(this);
        LinearLayout.LayoutParams thumbParams = new LinearLayout.LayoutParams(dp(70), dp(70));
        thumb.setLayoutParams(thumbParams);
        thumb.setBackgroundResource(R.drawable.bg_thumbnail_magenta);

        LinearLayout infoLayout = new LinearLayout(this);
        infoLayout.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams infoParams = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
        );
        infoParams.setMargins(dp(14), 0, dp(12), 0);
        infoLayout.setLayoutParams(infoParams);

        TextView tvName = new TextView(this);
        tvName.setText(salon.name);
        tvName.setTextSize(20);
        tvName.setTextColor(ContextCompat.getColor(this, R.color.dark_purple));
        tvName.setTypeface(null, android.graphics.Typeface.BOLD);

        TextView tvSub = new TextView(this);
        tvSub.setText(salon.subtitle);
        tvSub.setTextSize(13);
        tvSub.setTextColor(ContextCompat.getColor(this, R.color.subtext_grey));
        tvSub.setPadding(0, dp(2), 0, 0);

        infoLayout.addView(tvName);
        infoLayout.addView(tvSub);

        ImageView ivHeart = new ImageView(this);
        ivHeart.setImageResource(R.drawable.ic_heart_filled);
        LinearLayout.LayoutParams heartParams = new LinearLayout.LayoutParams(dp(40), dp(40));
        ivHeart.setLayoutParams(heartParams);

        ivHeart.setOnClickListener(v -> {
            dataManager.setFavourite(salon.name, false);
            Toast.makeText(this, salon.name + " removed from Favourites", Toast.LENGTH_SHORT).show();
            loadFavourites();
        });

        card.addView(thumb);
        card.addView(infoLayout);
        card.addView(ivHeart);

        card.setClickable(true);
        card.setFocusable(true);
        card.setOnClickListener(v -> {
            Intent intent = new Intent(this, SalonDetailsActivity.class);
            intent.putExtra("salon_name", salon.name);
            intent.putExtra("salon_subtitle", salon.subtitle);
            startActivity(intent);
        });

        containerFavourites.addView(card);
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private void setupActionBar() {
        View fav = findViewById(R.id.action_bar_favourites);
        View settings = findViewById(R.id.action_bar_settings);

        if (fav != null) fav.setOnClickListener(v -> startActivity(new Intent(this, MyFavouritesActivity.class)));
        if (settings != null) settings.setOnClickListener(v -> startActivity(new Intent(this, SettingsActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadFavourites();
    }
}
