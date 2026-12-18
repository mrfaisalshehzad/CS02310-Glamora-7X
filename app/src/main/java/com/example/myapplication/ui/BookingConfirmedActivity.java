
package com.example.myapplication.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.R;

public class BookingConfirmedActivity extends AppCompatActivity {

    private String salonName = "Rose Studio";
    private String bookingTimeDate = "Sat 12 Dec, 3:00 pm";
    private String totalPrice = "Rs 1,600";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking_confirmed);

        if (getIntent() != null) {
            salonName = getIntent().getStringExtra(
                    "salon_name") != null
                    ? getIntent().getStringExtra("salon_name")
                    : salonName;

            bookingTimeDate = getIntent().getStringExtra(
                    "booking_time_date") != null
                    ? getIntent().getStringExtra("booking_time_date")
                    : bookingTimeDate;

            totalPrice = getIntent().getStringExtra(
                    "total_price") != null
                    ? getIntent().getStringExtra("total_price")
                    : totalPrice;
        }

        TextView tvSalonName =
                findViewById(R.id.tv_confirmed_salon_name);

        TextView tvDateTime =
                findViewById(R.id.tv_confirmed_date_time);

        TextView tvTotalPrice =
                findViewById(R.id.tv_confirmed_total_price);

        if (tvSalonName != null) {
            tvSalonName.setText(salonName);
        }

        if (tvDateTime != null) {
            tvDateTime.setText(bookingTimeDate);
        }

        if (tvTotalPrice != null) {
            tvTotalPrice.setText(totalPrice);
        }

        findViewById(R.id.btn_track_booking)
                .setOnClickListener(v -> {

                    Toast.makeText(this,
                            "Opening My Bookings...",
                            Toast.LENGTH_SHORT).show();

                    Intent intent = new Intent(
                            BookingConfirmedActivity.this,
                            MyBookingsActivity.class
                    );

                    startActivity(intent);
                });
    }
}
