package com.example.myapplication.ui;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.R;
import com.example.myapplication.data.AppDataManager;

import java.util.List;

public class SavedAddressesActivity extends AppCompatActivity {

    private EditText etNewAddress;
    private LinearLayout containerAddresses;
    private AppDataManager dataManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_saved_addresses);

        dataManager = new AppDataManager(this);
        etNewAddress = findViewById(R.id.et_new_address);
        containerAddresses = findViewById(R.id.container_addresses);

        if (findViewById(R.id.btn_add_address) != null) {
            findViewById(R.id.btn_add_address).setOnClickListener(v -> {
                String addr = etNewAddress != null ? etNewAddress.getText().toString().trim() : "";
                if (TextUtils.isEmpty(addr)) {
                    Toast.makeText(this, "Please enter an address", Toast.LENGTH_SHORT).show();
                    return;
                }
                dataManager.addAddress(addr);
                if (etNewAddress != null) etNewAddress.setText("");
                Toast.makeText(this, "Address added successfully", Toast.LENGTH_SHORT).show();
                refreshAddressesList();
            });
        }

        refreshAddressesList();
    }

    private void refreshAddressesList() {
        if (containerAddresses == null) return;
        containerAddresses.removeAllViews();

        List<String> addresses = dataManager.getAddresses();
        for (String addr : addresses) {
            View card = getLayoutInflater().inflate(R.layout.item_address, containerAddresses, false);
            TextView tvAddr = card.findViewById(R.id.tv_address_text);
            View btnDel = card.findViewById(R.id.btn_delete_address);

            if (tvAddr != null) tvAddr.setText(addr);
            if (btnDel != null) {
                btnDel.setOnClickListener(v -> {
                    dataManager.deleteAddress(addr);
                    Toast.makeText(this, "Address deleted", Toast.LENGTH_SHORT).show();
                    refreshAddressesList();
                });
            }

            containerAddresses.addView(card);
        }
    }
}