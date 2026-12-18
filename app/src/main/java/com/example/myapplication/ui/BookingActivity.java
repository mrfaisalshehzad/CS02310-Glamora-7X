
package com.example.myapplication.ui;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.myapplication.R;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class BookingActivity extends AppCompatActivity {

    private String salonName = "Rose Studio";
    private String serviceName = "Haircut";
    private String servicePrice = "Rs 1,500";

    private String selectedDate = "";
    private String selectedDateIso = "";
    private String selectedTime = "3:00 pm";

    private View[] dateViews;
    private TextView[] dayTextViews;
    private TextView[] numberTextViews;

    private TextView time1100, time1200, time130;
    private TextView time300, time430, time600;

    private TextView tvMonthHeader;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking);

        if (getIntent() != null) {
            if (getIntent().hasExtra("salon_name")) {
                salonName = getIntent().getStringExtra("salon_name");
            }

            if (getIntent().hasExtra("service_name")) {
                serviceName = getIntent().getStringExtra("service_name");
            }

            if (getIntent().hasExtra("service_price")) {
                servicePrice = getIntent().getStringExtra("service_price");
            }
        }

        TextView tvBookingSubtitle =
                findViewById(R.id.tv_booking_subtitle);

        if (tvBookingSubtitle != null) {
            tvBookingSubtitle.setText(
                    getString(R.string.service_at_salon,
                            serviceName, salonName));
        }

        tvMonthHeader = findViewById(R.id.tv_month_header);

        // Date cards
        dateViews = new View[]{
                findViewById(R.id.date_sat12),
                findViewById(R.id.date_sun13),
                findViewById(R.id.date_mon14),
                findViewById(R.id.date_tue15),
                findViewById(R.id.date_wed16),
                findViewById(R.id.date_thu17)
        };

        dayTextViews = new TextView[]{
                findViewById(R.id.tv_sat12_day),
                findViewById(R.id.tv_sun13_day),
                findViewById(R.id.tv_mon14_day),
                findViewById(R.id.tv_tue15_day),
                findViewById(R.id.tv_wed16_day),
                findViewById(R.id.tv_thu17_day)
        };

        numberTextViews = new TextView[]{
                findViewById(R.id.tv_sat12_num),
                findViewById(R.id.tv_sun13_num),
                findViewById(R.id.tv_mon14_num),
                findViewById(R.id.tv_tue15_num),
                findViewById(R.id.tv_wed16_num),
                findViewById(R.id.tv_thu17_num)
        };

        // Generate next 6 dates automatically
        setupDateCards();

        // Month picker
        View headerMonthPicker =
                findViewById(R.id.header_month_picker);

        if (headerMonthPicker != null) {
            headerMonthPicker.setOnClickListener(v -> showDatePicker());
        }

        // Time slots
        time1100 = findViewById(R.id.time_1100);
        time1200 = findViewById(R.id.time_1200);
        time130 = findViewById(R.id.time_130);
        time300 = findViewById(R.id.time_300);
        time430 = findViewById(R.id.time_430);
        time600 = findViewById(R.id.time_600);

        if (time1100 != null)
            time1100.setOnClickListener(v ->
                    selectTime("11:00 am", time1100));

        if (time1200 != null)
            time1200.setOnClickListener(v ->
                    selectTime("12:00 pm", time1200));

        if (time130 != null)
            time130.setOnClickListener(v ->
                    selectTime("1:30 pm", time130));

        if (time300 != null)
            time300.setOnClickListener(v ->
                    selectTime("3:00 pm", time300));

        if (time430 != null)
            time430.setOnClickListener(v ->
                    selectTime("4:30 pm", time430));

        if (time600 != null)
            time600.setOnClickListener(v ->
                    selectTime("6:00 pm", time600));

        // Custom time picker
        View headerTimePicker =
                findViewById(R.id.header_time_picker);

        if (headerTimePicker != null) {
            headerTimePicker.setOnClickListener(v -> showTimePicker());
        }

        // Checkout button
        View checkoutButton = findViewById(R.id.btn_checkout);

        if (checkoutButton != null) {
            checkoutButton.setOnClickListener(v -> {

                Intent intent =
                        new Intent(this, CheckoutActivity.class);

                intent.putExtra("salon_name", salonName);
                intent.putExtra("service_name", serviceName);
                intent.putExtra("service_price", servicePrice);
                intent.putExtra("selected_date", selectedDate);
                intent.putExtra("selected_date_iso", selectedDateIso);
                intent.putExtra("selected_time", selectedTime);

                startActivity(intent);
            });
        }
    }

    private void setupDateCards() {

        Calendar today = Calendar.getInstance();

        for (int i = 0; i < dateViews.length; i++) {

            Calendar cardDate = (Calendar) today.clone();
            cardDate.add(Calendar.DAY_OF_MONTH, i);

            String day = new SimpleDateFormat(
                    "EEE", Locale.ENGLISH
            ).format(cardDate.getTime());

            String number = String.valueOf(
                    cardDate.get(Calendar.DAY_OF_MONTH));

            if (dayTextViews[i] != null) {
                dayTextViews[i].setText(day);
            }

            if (numberTextViews[i] != null) {
                numberTextViews[i].setText(number);
            }

            final int index = i;

            if (dateViews[i] != null) {
                dateViews[i].setOnClickListener(v ->
                        setSelectedDate(cardDate, dateViews[index]));
            }
        }

        // Select today's date by default
        setSelectedDate(today, dateViews[0]);
    }

    private void setSelectedDate(Calendar date, View selectedView) {

        selectedDateIso = new SimpleDateFormat(
                "yyyy-MM-dd", Locale.US
        ).format(date.getTime());

        selectedDate = new SimpleDateFormat(
                "EEE dd MMM yyyy", Locale.ENGLISH
        ).format(date.getTime());

        int white = ContextCompat.getColor(this, R.color.white);

        int darkPurple = ContextCompat.getColor(
                this, R.color.dark_purple);

        for (int i = 0; i < dateViews.length; i++) {

            if (dateViews[i] == null
                    || dayTextViews[i] == null
                    || numberTextViews[i] == null) {
                continue;
            }

            if (dateViews[i] == selectedView) {

                dateViews[i].setBackgroundResource(
                        R.drawable.bg_date_selected);

                dayTextViews[i].setTextColor(white);
                numberTextViews[i].setTextColor(white);

            } else {

                dateViews[i].setBackgroundResource(
                        R.drawable.bg_date_unselected);

                dayTextViews[i].setTextColor(darkPurple);
                numberTextViews[i].setTextColor(darkPurple);
            }
        }

        updateMonthHeader(date);

        Toast.makeText(this,
                "Selected Date: " + selectedDate,
                Toast.LENGTH_SHORT).show();
    }

    private void updateMonthHeader(Calendar date) {

        if (tvMonthHeader != null) {

            String month = new SimpleDateFormat(
                    "MMMM yyyy", Locale.getDefault()
            ).format(date.getTime());

            tvMonthHeader.setText(month + " - Tap for calendar");
        }
    }

    private void showDatePicker() {

        Calendar today = Calendar.getInstance();

        int year = today.get(Calendar.YEAR);
        int month = today.get(Calendar.MONTH);
        int day = today.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, y, m, d) -> {

                    Calendar selected = Calendar.getInstance();

                    selected.set(y, m, d, 0, 0, 0);
                    selected.set(Calendar.MILLISECOND, 0);

                    setSelectedDate(selected, null);

                },
                year, month, day
        );

        Calendar minimumDate = Calendar.getInstance();

        minimumDate.set(
                Calendar.HOUR_OF_DAY, 0);

        minimumDate.set(Calendar.MINUTE, 0);
        minimumDate.set(Calendar.SECOND, 0);
        minimumDate.set(Calendar.MILLISECOND, 0);

        dialog.getDatePicker().setMinDate(
                minimumDate.getTimeInMillis());

        dialog.show();
    }

    private void selectTime(String timeStr, TextView selectedTv) {

        selectedTime = timeStr;

        TextView[] times = {
                time1100, time1200, time130,
                time300, time430, time600
        };

        int white = ContextCompat.getColor(this, R.color.white);

        int darkPurple = ContextCompat.getColor(
                this, R.color.dark_purple);

        for (TextView tv : times) {

            if (tv == null) continue;

            if (tv == selectedTv) {

                tv.setBackgroundResource(
                        R.drawable.bg_time_selected);

                tv.setTextColor(white);

            } else {

                tv.setBackgroundResource(
                        R.drawable.bg_time_unselected);

                tv.setTextColor(darkPurple);
            }
        }

        Toast.makeText(this,
                "Selected Time: " + selectedTime,
                Toast.LENGTH_SHORT).show();
    }

    private void showTimePicker() {

        Calendar c = Calendar.getInstance();

        int hour = c.get(Calendar.HOUR_OF_DAY);
        int minute = c.get(Calendar.MINUTE);

        TimePickerDialog dialog = new TimePickerDialog(
                this,
                (view, h, m) -> {

                    String amPm = h >= 12 ? "pm" : "am";

                    int h12 = h > 12
                            ? h - 12
                            : (h == 0 ? 12 : h);

                    selectedTime = String.format(
                            Locale.getDefault(),
                            "%d:%02d %s",
                            h12, m, amPm);

                    Toast.makeText(this,
                            "Selected Custom Time: " + selectedTime,
                            Toast.LENGTH_SHORT).show();
                },
                hour, minute, false
        );

        dialog.show();
    }
}
