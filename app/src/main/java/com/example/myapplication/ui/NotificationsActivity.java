package com.example.myapplication.ui;

import android.os.Bundle;
import android.widget.Switch;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.R;
import com.example.myapplication.data.AppDataManager;

public class NotificationsActivity extends AppCompatActivity {

    private Switch switchNotifications;
    private AppDataManager dataManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notifications);

        dataManager = new AppDataManager(this);
        switchNotifications = findViewById(R.id.switch_notifications);

        if (switchNotifications != null) {
            switchNotifications.setChecked(dataManager.isNotificationsEnabled());
            switchNotifications.setOnCheckedChangeListener((buttonView, isChecked) -> {
                dataManager.setNotificationsEnabled(isChecked);
                Toast.makeText(this, isChecked ? "Push notifications enabled" : "Push notifications disabled", Toast.LENGTH_SHORT).show();
            });
        }
    }
}