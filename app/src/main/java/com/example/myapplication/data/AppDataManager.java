package com.example.myapplication.data;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Base64;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class AppDataManager {

    private static final String PREF_NAME = "GlamoraAppData";
    private static final String KEY_FAVOURITES = "favorite_salons";
    private static final String KEY_ADDRESSES = "saved_addresses_list";
    private static final String KEY_NOTIFICATIONS = "notifications_enabled";
    private static final String KEY_DARK_MODE = "dark_mode_enabled";

    private final SharedPreferences prefs;
    private final DatabaseHelper dbHelper;

    public AppDataManager(Context context) {
        prefs = context.getApplicationContext()
                .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);

        dbHelper = new DatabaseHelper(context);
        dbHelper.getWritableDatabase();
    }

    // USER REGISTRATION & LOGIN
    public boolean registerUser(String email, String password) {
        if (dbHelper.userExists(email)) {
            return false;
        }
        return dbHelper.insertUser(email, password);
    }

    public boolean validateUser(String email, String password) {
        if ("admin@glamora.com".equals(email) && "admin123".equals(password)) {
            return true;
        }
        return dbHelper.validateUser(email, password);
    }

    public boolean isAdmin(String email) {
        return "admin@glamora.com".equals(email);
    }

    // VENDOR REGISTRATION & LOGIN
    public boolean registerVendor(String cnic, String email, String password) {
        if (dbHelper.vendorExists(email)) {
            return false;
        }
        return dbHelper.insertVendor(cnic, email, password);
    }

    public boolean validateVendor(String email, String password) {
        return dbHelper.validateVendor(email, password);
    }

    public boolean updatePassword(String email, String newPassword) {
        return dbHelper.updatePassword(email, newPassword);
    }

    // FAVOURITES
    public boolean isFavourite(String salonName) {
        Set<String> favs = prefs.getStringSet(
                KEY_FAVOURITES,
                new HashSet<>()
        );
        return favs.contains(salonName);
    }

    public void setFavourite(String salonName, boolean favorite) {
        Set<String> favs = new HashSet<>(prefs.getStringSet(
                KEY_FAVOURITES,
                new HashSet<>()
        ));

        if (favorite) {
            favs.add(salonName);
        } else {
            favs.remove(salonName);
        }

        prefs.edit().putStringSet(KEY_FAVOURITES, favs).apply();
    }

    // SALON MODEL
    public static class SalonItem {
        public String ownerEmail;
        public String name;
        public String subtitle;
        public String category;
        public List<ServiceItem> services;

        public SalonItem(String ownerEmail, String name,
                         String subtitle, String category,
                         List<ServiceItem> services) {
            this.ownerEmail = ownerEmail;
            this.name = name;
            this.subtitle = subtitle;
            this.category = category;
            this.services = services;
        }
    }

    // SERVICE MODEL
    public static class ServiceItem {
        public String name;
        public String price;
        public String duration;

        public ServiceItem(String name, String price, String duration) {
            this.name = name;
            this.price = price;
            this.duration = duration;
        }
    }

    private String encodeText(String value) {
        if (value == null) value = "";
        return Base64.encodeToString(
                value.getBytes(StandardCharsets.UTF_8),
                Base64.NO_WRAP
        );
    }

    private String decodeText(String value) {
        if (value == null || value.isEmpty()) return "";
        try {
            return new String(
                    Base64.decode(value, Base64.NO_WRAP),
                    StandardCharsets.UTF_8
            );
        } catch (Exception e) {
            return "";
        }
    }

    private String encodeServices(List<ServiceItem> services) {
        StringBuilder result = new StringBuilder();
        if (services == null) return "";

        for (ServiceItem service : services) {
            if (result.length() > 0) result.append(",");
            result.append(encodeText(service.name))
                    .append("|")
                    .append(encodeText(service.price))
                    .append("|")
                    .append(encodeText(service.duration));
        }
        return result.toString();
    }

    private List<ServiceItem> decodeServices(String data) {
        List<ServiceItem> services = new ArrayList<>();
        if (data == null || data.isEmpty()) {
            services.add(new ServiceItem(
                    "Signature Service", "Rs 2,000", "45 minutes"
            ));
            return services;
        }

        try {
            String[] items = data.split(",");
            for (String item : items) {
                String[] parts = item.split("\\|", -1);
                if (parts.length == 3) {
                    services.add(new ServiceItem(
                            decodeText(parts[0]),
                            decodeText(parts[1]),
                            decodeText(parts[2])
                    ));
                }
            }
        } catch (Exception e) {
            services.clear();
        }

        if (services.isEmpty()) {
            services.add(new ServiceItem(
                    "Signature Service", "Rs 2,000", "45 minutes"
            ));
        }
        return services;
    }

    // READ SALONS (Only owner-added salons from database)
    public List<SalonItem> getSalons() {
        List<SalonItem> list = new ArrayList<>();
        Cursor cursor = dbHelper.getAllSalons();

        if (cursor != null) {
            try {
                while (cursor.moveToNext()) {
                    String owner = cursor.getString(
                            cursor.getColumnIndexOrThrow("owner_email"));
                    String name = cursor.getString(
                            cursor.getColumnIndexOrThrow("name"));
                    String subtitle = cursor.getString(
                            cursor.getColumnIndexOrThrow("subtitle"));
                    String category = cursor.getString(
                            cursor.getColumnIndexOrThrow("category"));
                    String serviceData = cursor.getString(
                            cursor.getColumnIndexOrThrow("services"));

                    list.add(new SalonItem(
                            owner,
                            name,
                            subtitle,
                            category,
                            decodeServices(serviceData)
                    ));
                }
            } finally {
                cursor.close();
            }
        }
        return list;
    }

    public void addSalon(String ownerEmail, String name,
                         String subtitle, String category,
                         List<ServiceItem> services) {
        dbHelper.insertSalon(
                ownerEmail,
                name,
                subtitle,
                category,
                encodeServices(services)
        );
    }

    public void deleteSalon(String salonName) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.delete(
                DatabaseHelper.TABLE_SALONS,
                "name=?",
                new String[]{salonName}
        );
    }

    public void updateSalon(String ownerEmail, String oldName,
                            String name, String subtitle,
                            String category, List<ServiceItem> services) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("owner_email", ownerEmail);
        values.put("name", name);
        values.put("subtitle", subtitle);
        values.put("category", category);
        values.put("services", encodeServices(services));

        db.update(
                DatabaseHelper.TABLE_SALONS,
                values,
                "name=? AND owner_email=?",
                new String[]{oldName, ownerEmail}
        );
    }

    // SAVED ADDRESSES
    public List<String> getAddresses() {
        Set<String> set = prefs.getStringSet(
                KEY_ADDRESSES,
                new HashSet<>(Arrays.asList(
                        "House 123, Street 4, Gulberg III, Lahore",
                        "Plot 45, DHA Phase 5, Lahore"
                ))
        );
        return new ArrayList<>(set);
    }

    public void addAddress(String address) {
        Set<String> set = new HashSet<>(prefs.getStringSet(
                KEY_ADDRESSES,
                new HashSet<>(Arrays.asList(
                        "House 123, Street 4, Gulberg III, Lahore",
                        "Plot 45, DHA Phase 5, Lahore"
                ))
        ));
        set.add(address);
        prefs.edit().putStringSet(KEY_ADDRESSES, set).apply();
    }

    public void deleteAddress(String address) {
        Set<String> set = new HashSet<>(prefs.getStringSet(
                KEY_ADDRESSES,
                new HashSet<>(Arrays.asList(
                        "House 123, Street 4, Gulberg III, Lahore",
                        "Plot 45, DHA Phase 5, Lahore"
                ))
        ));
        set.remove(address);
        prefs.edit().putStringSet(KEY_ADDRESSES, set).apply();
    }

    // NOTIFICATIONS
    public boolean isNotificationsEnabled() {
        return prefs.getBoolean(KEY_NOTIFICATIONS, true);
    }

    public void setNotificationsEnabled(boolean enabled) {
        prefs.edit().putBoolean(KEY_NOTIFICATIONS, enabled).apply();
    }

    // DARK MODE
    public boolean isDarkMode() {
        return prefs.getBoolean(KEY_DARK_MODE, false);
    }

    public void setDarkMode(boolean enabled) {
        prefs.edit().putBoolean(KEY_DARK_MODE, enabled).apply();
    }

    // SEARCH HELPER
    public static class SearchResult {
        public String salonName;
        public String salonSubtitle;
        public List<String> matchingCategories;

        public SearchResult(String salonName, String salonSubtitle, List<String> matchingCategories) {
            this.salonName = salonName;
            this.salonSubtitle = salonSubtitle;
            this.matchingCategories = matchingCategories;
        }
    }

    public SearchResult findSalonOrService(String query) {
        if (query == null || query.trim().isEmpty()) return null;
        String q = query.toLowerCase().trim();

        List<SalonItem> salons = getSalons();
        for (SalonItem salon : salons) {
            if (salon.name.toLowerCase().contains(q) || salon.category.toLowerCase().contains(q)) {
                List<String> cats = new ArrayList<>();
                cats.add(salon.category);
                return new SearchResult(salon.name, salon.subtitle, cats);
            }
            if (salon.services != null) {
                for (ServiceItem service : salon.services) {
                    if (service.name.toLowerCase().contains(q)) {
                        List<String> cats = new ArrayList<>();
                        cats.add(salon.category);
                        return new SearchResult(salon.name, salon.subtitle, cats);
                    }
                }
            }
        }
        return null;
    }
}
