package com.example.myapplication.ui;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.myapplication.R;
import com.example.myapplication.data.DatabaseHelper;

import java.util.Locale;

public class CheckoutActivity extends AppCompatActivity {

    private String salonName = "Rose Studio";
    private String serviceName = "Haircut";
    private String servicePrice = "Rs 1,500";

    private String selectedDate = "";
    private String selectedDateIso = "";
    private String selectedTime = "3:00 pm";

    private String selectedPayment = "Cash at salon";

    private TextView tvSalonName, tvBookingDetails, tvTotalPrice;
    private TextView tvPriceServiceAmount;

    private TextView payCash, payCard, payJazz, payEasypaisa;

    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_checkout);

        databaseHelper = new DatabaseHelper(this);

        if (getIntent() != null) {

            if (getIntent().hasExtra("salon_name"))
                salonName = getIntent().getStringExtra("salon_name");

            if (getIntent().hasExtra("service_name"))
                serviceName = getIntent().getStringExtra("service_name");

            if (getIntent().hasExtra("service_price"))
                servicePrice = getIntent().getStringExtra("service_price");

            if (getIntent().hasExtra("selected_date"))
                selectedDate = getIntent().getStringExtra("selected_date");

            if (getIntent().hasExtra("selected_date_iso"))
                selectedDateIso = getIntent().getStringExtra("selected_date_iso");

            if (getIntent().hasExtra("selected_time"))
                selectedTime = getIntent().getStringExtra("selected_time");
        }

        tvSalonName = findViewById(R.id.tv_checkout_salon_name);
        tvBookingDetails = findViewById(R.id.tv_checkout_booking_details);
        tvTotalPrice = findViewById(R.id.tv_checkout_total_price);

        TextView tvPriceServiceName =
                findViewById(R.id.tv_price_service_name);

        tvPriceServiceAmount =
                findViewById(R.id.tv_price_service_amount);

        payCash = findViewById(R.id.pay_cash);
        payCard = findViewById(R.id.pay_card);
        payJazz = findViewById(R.id.pay_jazz);
        payEasypaisa = findViewById(R.id.pay_easypaisa);

        if (tvSalonName != null)
            tvSalonName.setText(salonName);

        if (tvBookingDetails != null) {
            tvBookingDetails.setText(
                    String.format("%s, %s at %s",
                            serviceName, selectedDate, selectedTime));
        }

        if (tvPriceServiceName != null)
            tvPriceServiceName.setText(serviceName);

        if (tvPriceServiceAmount != null)
            tvPriceServiceAmount.setText(servicePrice);

        // Calculate total including service and platform fees
        int calculatedTotal = 1650;

        try {
            String numOnly = servicePrice.replaceAll("[^0-9]", "");

            if (!numOnly.isEmpty()) {
                calculatedTotal =
                        Integer.parseInt(numOnly) + 100 + 50;
            }
        } catch (Exception ignored) {
        }

        final int total = calculatedTotal;

        if (tvTotalPrice != null) {
            tvTotalPrice.setText(
                    String.format(Locale.getDefault(),
                            "Total: Rs %,d", total));
        }

        // Payment method selection
        if (payCash != null)
            payCash.setOnClickListener(
                    v -> selectPayment("Cash at salon", payCash));

        if (payCard != null)
            payCard.setOnClickListener(
                    v -> selectPayment("Card", payCard));

        if (payJazz != null)
            payJazz.setOnClickListener(
                    v -> selectPayment("JazzCash", payJazz));

        if (payEasypaisa != null)
            payEasypaisa.setOnClickListener(
                    v -> selectPayment("Easypaisa", payEasypaisa));

        if (findViewById(R.id.btn_confirm_booking) != null) {
            findViewById(R.id.btn_confirm_booking)
                    .setOnClickListener(v ->
                            processPaymentAndConfirm(total));
        }
    }

    private void selectPayment(String name, TextView selectedTv) {

        selectedPayment = name;

        TextView[] options = {
                payCash, payCard, payJazz, payEasypaisa
        };

        int white = ContextCompat.getColor(this, R.color.white);

        int darkPurple =
                ContextCompat.getColor(this, R.color.dark_purple);

        for (TextView tv : options) {

            if (tv != null) {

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
        }

        Toast.makeText(this,
                "Payment Method: " + name,
                Toast.LENGTH_SHORT).show();
    }

    private void processPaymentAndConfirm(int total) {

        if ("JazzCash".equals(selectedPayment)
                || "Easypaisa".equals(selectedPayment)) {

            showMobileAccountDialog(total);

        } else if ("Card".equals(selectedPayment)) {

            showCardDialog(total);

        } else {

            Toast.makeText(this,
                    "Booking confirmed with Cash at salon!",
                    Toast.LENGTH_SHORT).show();

            promptCustomerDetailsAndConfirm(total);
        }
    }

    private void showMobileAccountDialog(int total) {

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(selectedPayment + " Payment");

        final EditText input = new EditText(this);
        input.setHint("Enter mobile number (e.g. 03001234567)");
        input.setInputType(
                android.text.InputType.TYPE_CLASS_PHONE);

        builder.setView(input);

        builder.setPositiveButton("Pay Rs " + total,
                (dialog, which) -> {

                    String phone =
                            input.getText().toString().trim();

                    if (TextUtils.isEmpty(phone)
                            || phone.length() < 10) {

                        Toast.makeText(this,
                                "Invalid mobile number. Payment failed.",
                                Toast.LENGTH_LONG).show();

                    } else {

                        Toast.makeText(this,
                                selectedPayment + " payment of Rs "
                                        + total + " successful!",
                                Toast.LENGTH_LONG).show();

                        promptCustomerDetailsAndConfirm(total);
                    }
                });

        builder.setNegativeButton("Cancel",
                (dialog, which) -> dialog.cancel());

        builder.show();
    }

    private void showCardDialog(int total) {

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Card Payment");

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 20, 40, 20);

        final EditText cardInput = new EditText(this);
        cardInput.setHint("16-digit Card Number");
        cardInput.setInputType(
                android.text.InputType.TYPE_CLASS_NUMBER);
        layout.addView(cardInput);

        final EditText cvvInput = new EditText(this);
        cvvInput.setHint("CVV (3 digits)");
        cvvInput.setInputType(
                android.text.InputType.TYPE_CLASS_NUMBER
                        | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
        layout.addView(cvvInput);

        builder.setView(layout);

        builder.setPositiveButton("Pay Rs " + total,
                (dialog, which) -> {

                    String card =
                            cardInput.getText().toString().trim();

                    String cvv =
                            cvvInput.getText().toString().trim();

                    if (TextUtils.isEmpty(card)
                            || card.length() < 12
                            || TextUtils.isEmpty(cvv)
                            || cvv.length() < 3) {

                        Toast.makeText(this,
                                "Invalid card details. Payment failed.",
                                Toast.LENGTH_LONG).show();

                    } else {

                        Toast.makeText(this,
                                "Card payment of Rs " + total
                                        + " successful!",
                                Toast.LENGTH_LONG).show();

                        promptCustomerDetailsAndConfirm(total);
                    }
                });

        builder.setNegativeButton("Cancel",
                (dialog, which) -> dialog.cancel());

        builder.show();
    }

    private void promptCustomerDetailsAndConfirm(int total) {
        SharedPreferences prefs = getSharedPreferences("GlamoraPrefs", MODE_PRIVATE);
        String savedName = prefs.getString("customer_name", "");
        String savedPhone = prefs.getString("customer_phone", "");

        if (!TextUtils.isEmpty(savedName) && !TextUtils.isEmpty(savedPhone)) {
            proceedToConfirmation(total, savedName, savedPhone);
            return;
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Enter Your Details");

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 20, 40, 20);

        final EditText etName = new EditText(this);
        etName.setHint("Full Name");
        layout.addView(etName);

        final EditText etPhone = new EditText(this);
        etPhone.setHint("Phone Number (e.g. 03001234567)");
        etPhone.setInputType(android.text.InputType.TYPE_CLASS_PHONE);
        layout.addView(etPhone);

        builder.setView(layout);

        builder.setPositiveButton("Confirm", (dialog, which) -> {
            String name = etName.getText().toString().trim();
            String phone = etPhone.getText().toString().trim();

            if (TextUtils.isEmpty(name)) {
                Toast.makeText(this, "Please enter your name", Toast.LENGTH_SHORT).show();
                return;
            }
            if (TextUtils.isEmpty(phone) || phone.length() < 10) {
                Toast.makeText(this, "Please enter a valid phone number", Toast.LENGTH_SHORT).show();
                return;
            }

            prefs.edit()
                    .putString("customer_name", name)
                    .putString("customer_phone", phone)
                    .apply();

            proceedToConfirmation(total, name, phone);
        });

        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void proceedToConfirmation(int total, String customerName, String customerPhone) {

        // Get logged-in customer's email
        SharedPreferences preferences =
                getSharedPreferences("GlamoraPrefs", MODE_PRIVATE);

        String userEmail =
                preferences.getString("logged_in_email", "");

        if (TextUtils.isEmpty(userEmail)) {
            Toast.makeText(this,
                    "User login information not found. Please login again.",
                    Toast.LENGTH_LONG).show();
            return;
        }

        if (TextUtils.isEmpty(selectedDateIso)) {
            Toast.makeText(this,
                    "Booking date missing. Please select date again.",
                    Toast.LENGTH_LONG).show();
            return;
        }

        // Save ISO date with time in database
        String bookingDateTime =
                selectedDateIso + ", " + selectedTime;

        // Readable date for confirmation screen
        String displayDateTime =
                selectedDate + ", " + selectedTime;

        String formattedTotal =
                String.format(Locale.getDefault(),
                        "Rs %,d", total);

        // Save booking in SQLite database
        boolean saved = databaseHelper.insertBooking(
                userEmail,
                customerName,
                customerPhone,
                salonName,
                serviceName,
                servicePrice,
                bookingDateTime,
                formattedTotal,
                selectedPayment
        );

        if (!saved) {
            Toast.makeText(this,
                    "Booking could not be saved. Please try again.",
                    Toast.LENGTH_LONG).show();
            return;
        }

        Toast.makeText(this,
                "Booking saved successfully!",
                Toast.LENGTH_SHORT).show();

        Intent intent =
                new Intent(this, BookingConfirmedActivity.class);

        intent.putExtra("salon_name", salonName);
        intent.putExtra("booking_time_date", displayDateTime);
        intent.putExtra("total_price", formattedTotal);
        intent.putExtra("payment_method", selectedPayment);

        startActivity(intent);
    }
}
