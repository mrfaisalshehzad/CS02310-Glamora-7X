package com.example.myapplication.ui;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;

import com.example.myapplication.MainActivity;
import com.example.myapplication.R;
import com.example.myapplication.data.AppDataManager;
import com.example.myapplication.data.DatabaseHelper;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MyBookingsActivity extends AppCompatActivity {

    private TextView tabUpcoming, tabPast;
    private LinearLayout bookingListContainer;
    private DatabaseHelper databaseHelper;
    private String userEmail;
    private boolean currentTabUpcoming = true;
    private boolean diagnosticShown = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        AppDataManager dm = new AppDataManager(this);
        if (dm.isDarkMode()) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        }

        setContentView(R.layout.activity_my_bookings);

        databaseHelper = new DatabaseHelper(this);

        userEmail = getSharedPreferences(
                "GlamoraPrefs", MODE_PRIVATE
        ).getString("logged_in_email", "");

        tabUpcoming = findViewById(R.id.tab_upcoming);
        tabPast = findViewById(R.id.tab_past);
        bookingListContainer = findViewById(R.id.booking_list_container);

        setupActionBar();
        setupNavigation();

        tabUpcoming.setOnClickListener(v -> selectTab(true));
        tabPast.setOnClickListener(v -> selectTab(false));

        selectTab(true);
    }

    private void setupActionBar() {
        View fav = findViewById(R.id.action_bar_favourites);
        View settings = findViewById(R.id.action_bar_settings);

        if (fav != null) {
            fav.setOnClickListener(v ->
                    startActivity(new Intent(this, MyFavouritesActivity.class)));
        }

        if (settings != null) {
            settings.setOnClickListener(v ->
                    startActivity(new Intent(this, SettingsActivity.class)));
        }
    }

    private void selectTab(boolean upcoming) {
        currentTabUpcoming = upcoming;

        int white = ContextCompat.getColor(this, R.color.white);
        int darkPurple = ContextCompat.getColor(this, R.color.dark_purple);

        tabUpcoming.setBackgroundResource(
                upcoming ? R.drawable.bg_time_selected :
                        R.drawable.bg_time_unselected);

        tabPast.setBackgroundResource(
                upcoming ? R.drawable.bg_time_unselected :
                        R.drawable.bg_time_selected);

        tabUpcoming.setTextColor(upcoming ? white : darkPurple);
        tabPast.setTextColor(upcoming ? darkPurple : white);

        loadBookings();
    }

    private void loadBookings() {
        bookingListContainer.removeAllViews();

        if (userEmail == null || userEmail.trim().isEmpty()) {
            showEmptyMessage("Please login to view your bookings.");
            return;
        }

        Cursor cursor = databaseHelper.getBookingsForUser(userEmail.trim());

        if (cursor == null) {
            showEmptyMessage("Unable to load bookings.");
            return;
        }

        if (!diagnosticShown) {
            Toast.makeText(
                    this,
                    "Bookings found: " + cursor.getCount(),
                    Toast.LENGTH_LONG
            ).show();

            diagnosticShown = true;
        }

        int count = 0;
        long now = System.currentTimeMillis();

        try {
            while (cursor.moveToNext()) {

                String salon = getValue(cursor, "salon_name");
                String service = getValue(cursor, "service_name");
                String dateTime = getValue(cursor, "booking_datetime");
                String total = getValue(cursor, "total_price");
                String status = getValue(cursor, "status");

                boolean upcoming = isUpcomingBooking(
                        dateTime, status, now);

                if (upcoming == currentTabUpcoming) {
                    addBookingCard(salon, service, dateTime, total);
                    count++;
                }
            }

        } catch (Exception e) {
            Toast.makeText(
                    this,
                    "Error loading bookings: " + e.getMessage(),
                    Toast.LENGTH_LONG
            ).show();

        } finally {
            cursor.close();
        }

        if (count == 0) {
            showEmptyMessage(currentTabUpcoming
                    ? "No upcoming bookings found."
                    : "No past bookings found.");
        }
    }

    private String getValue(Cursor cursor, String column) {
        int index = cursor.getColumnIndex(column);

        if (index == -1 || cursor.isNull(index)) {
            return "";
        }

        return cursor.getString(index);
    }

    private boolean isUpcomingBooking(
            String dateTime, String status, long now) {

        if (dateTime == null || dateTime.trim().isEmpty()) {
            return status == null ||
                    status.equalsIgnoreCase("Upcoming");
        }

        String[] formats = {
                "yyyy-MM-dd, h:mm a",
                "yyyy-MM-dd, hh:mm a",
                "EEE dd MMM, h:mm a",
                "EEE dd MMM, h:mm aa",
                "dd MMM yyyy, h:mm a",
                "dd/MM/yyyy hh:mm a",
                "yyyy-MM-dd HH:mm",
                "dd MMM, h:mm a"
        };

        for (String format : formats) {
            try {
                SimpleDateFormat sdf = new SimpleDateFormat(
                        format, Locale.ENGLISH);

                sdf.setLenient(false);

                Date date = sdf.parse(dateTime.trim());

                if (date != null) {
                    return date.getTime() >= now;
                }

            } catch (Exception ignored) {
            }
        }

        return status == null ||
                status.equalsIgnoreCase("Upcoming");
    }

    private void addBookingCard(
            String salon,
            String service,
            String dateTime,
            String total) {

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(16), dp(16), dp(16));
        card.setBackgroundResource(R.drawable.bg_ticket_card);

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT);

        cardParams.setMargins(0, dp(20), 0, 0);
        card.setLayoutParams(cardParams);

        TextView salonTitle = createCardText(
                salon, 20, R.color.dark_purple, R.font.marcellus);

        TextView details = createCardText(
                service + "  •  " + dateTime,
                13, R.color.subtext_grey, R.font.jakarta);

        details.setPadding(0, dp(2), 0, 0);

        View divider = new View(this);

        LinearLayout.LayoutParams dividerParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dp(2));

        dividerParams.setMargins(0, dp(12), 0, dp(12));
        divider.setLayoutParams(dividerParams);
        divider.setBackgroundResource(R.drawable.bg_dashed_line);
        divider.setLayerType(View.LAYER_TYPE_SOFTWARE, null);

        TextView price = createCardText(
                "Total: " + total,
                16, R.color.raspberry, R.font.jakarta_bold);

        card.addView(salonTitle);
        card.addView(details);
        card.addView(divider);
        card.addView(price);

        card.setClickable(true);
        card.setFocusable(true);

        card.setOnClickListener(v -> {
            Intent intent = new Intent(
                    this, SalonDetailsActivity.class);

            intent.putExtra("salon_name", salon);
            startActivity(intent);
        });

        bookingListContainer.addView(card);
    }

    private TextView createCardText(
            String value,
            int size,
            int color,
            int font) {

        TextView text = new TextView(this);
        text.setText(value);
        text.setTextSize(size);
        text.setTextColor(ContextCompat.getColor(this, color));

        try {
            text.setTypeface(ResourcesCompat.getFont(this, font));
        } catch (Exception e) {
            text.setTypeface(android.graphics.Typeface.DEFAULT);
        }

        return text;
    }

    private int dp(int value) {
        return (int) (value *
                getResources().getDisplayMetrics().density + 0.5f);
    }

    private void showEmptyMessage(String messageText) {
        TextView message = new TextView(this);

        message.setText(messageText);
        message.setTextSize(14);

        message.setTextColor(ContextCompat.getColor(
                this, R.color.subtext_grey));

        message.setGravity(Gravity.CENTER);
        message.setPadding(dp(12), dp(35), dp(12), dp(35));

        bookingListContainer.addView(message);
    }

    private void setupNavigation() {
        View home = findViewById(R.id.nav_home);
        View profile = findViewById(R.id.nav_profile);

        if (home != null) {
            home.setOnClickListener(v -> {
                Intent intent = new Intent(
                        this, MainActivity.class);

                intent.setFlags(
                        Intent.FLAG_ACTIVITY_CLEAR_TOP |
                                Intent.FLAG_ACTIVITY_SINGLE_TOP);

                startActivity(intent);
                finish();
            });
        }

        if (profile != null) {
            profile.setOnClickListener(v -> {
                startActivity(new Intent(
                        this, ProfileActivity.class));

                finish();
            });
        }
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (bookingListContainer != null) {
            loadBookings();
        }
    }
}
