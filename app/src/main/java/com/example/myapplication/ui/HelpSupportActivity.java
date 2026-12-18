package com.example.myapplication.ui;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.R;

public class HelpSupportActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_help_support);

        if (findViewById(R.id.btn_contact_support) != null) {
            findViewById(R.id.btn_contact_support).setOnClickListener(v -> {
                Toast.makeText(this, "Connecting to support@glamora.com...", Toast.LENGTH_LONG).show();
            });
        }
    }
}