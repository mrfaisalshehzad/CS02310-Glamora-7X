package com.example.myapplication.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "Glamora.db";
    private static final int DATABASE_VERSION = 6;

    public static final String TABLE_SALONS = "salons";
    public static final String TABLE_USERS = "users";
    public static final String TABLE_VENDORS = "vendors";
    public static final String TABLE_BOOKINGS = "bookings";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        db.execSQL("CREATE TABLE IF NOT EXISTS users (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "email TEXT UNIQUE NOT NULL, " +
                "password TEXT NOT NULL)");

        db.execSQL("CREATE TABLE IF NOT EXISTS vendors (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "cnic TEXT NOT NULL, " +
                "email TEXT UNIQUE NOT NULL, " +
                "password TEXT NOT NULL)");

        db.execSQL("CREATE TABLE IF NOT EXISTS salons (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "owner_email TEXT, " +
                "name TEXT NOT NULL, " +
                "subtitle TEXT, " +
                "category TEXT, " +
                "services TEXT)");

        createBookingsTable(db);
    }

    private void createBookingsTable(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS bookings (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "user_email TEXT NOT NULL, " +
                "customer_name TEXT, " +
                "customer_phone TEXT, " +
                "salon_name TEXT, " +
                "service_name TEXT, " +
                "service_price TEXT, " +
                "booking_datetime TEXT, " +
                "total_price TEXT, " +
                "payment_method TEXT, " +
                "status TEXT DEFAULT 'Upcoming')");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 3) {
            db.execSQL("ALTER TABLE salons ADD COLUMN services TEXT");
        }
        if (oldVersion < 4) {
            createBookingsTable(db);
        }
        if (oldVersion < 5) {
            db.execSQL("CREATE TABLE IF NOT EXISTS vendors (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "cnic TEXT NOT NULL, " +
                    "email TEXT UNIQUE NOT NULL, " +
                    "password TEXT NOT NULL)");
        }
        if (oldVersion < 6) {
            try {
                db.execSQL("ALTER TABLE bookings ADD COLUMN customer_name TEXT");
            } catch (Exception ignored) {}
            try {
                db.execSQL("ALTER TABLE bookings ADD COLUMN customer_phone TEXT");
            } catch (Exception ignored) {}
        }
    }

    // USER METHODS
    public boolean insertUser(String email, String password) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("email", email);
        values.put("password", password);
        return db.insert(TABLE_USERS, null, values) != -1;
    }

    public boolean validateUser(String email, String password) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT id FROM users WHERE email=? AND password=?",
                new String[]{email, password});
        boolean exists = cursor.moveToFirst();
        cursor.close();
        return exists;
    }

    public boolean userExists(String email) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT id FROM users WHERE email=?",
                new String[]{email});
        boolean exists = cursor.moveToFirst();
        cursor.close();
        return exists;
    }

    public boolean updatePassword(String email, String newPassword) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("password", newPassword);
        int rows = db.update(TABLE_USERS, values, "email=?", new String[]{email});
        if (rows == 0) {
            rows = db.update(TABLE_VENDORS, values, "email=?", new String[]{email});
        }
        return rows > 0;
    }

    // VENDOR METHODS
    public boolean insertVendor(String cnic, String email, String password) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("cnic", cnic);
        values.put("email", email);
        values.put("password", password);
        return db.insert(TABLE_VENDORS, null, values) != -1;
    }

    public boolean validateVendor(String email, String password) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT id FROM vendors WHERE email=? AND password=?",
                new String[]{email, password});
        boolean exists = cursor.moveToFirst();
        cursor.close();
        return exists;
    }

    public boolean vendorExists(String email) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT id FROM vendors WHERE email=?",
                new String[]{email});
        boolean exists = cursor.moveToFirst();
        cursor.close();
        return exists;
    }

    // SALON METHODS
    public boolean insertSalon(String owner, String name,
                               String subtitle, String category,
                               String services) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("owner_email", owner);
        values.put("name", name);
        values.put("subtitle", subtitle);
        values.put("category", category);
        values.put("services", services);
        return db.insert(TABLE_SALONS, null, values) != -1;
    }

    public Cursor getAllSalons() {
        SQLiteDatabase db = getReadableDatabase();
        return db.rawQuery("SELECT * FROM salons", null);
    }

    public boolean updateSalon(int id, String name,
                               String subtitle, String category) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("subtitle", subtitle);
        values.put("category", category);
        return db.update(TABLE_SALONS, values, "id=?",
                new String[]{String.valueOf(id)}) > 0;
    }

    public boolean deleteSalon(int id) {
        SQLiteDatabase db = getWritableDatabase();
        return db.delete(TABLE_SALONS, "id=?",
                new String[]{String.valueOf(id)}) > 0;
    }

    // BOOKING METHODS
    public synchronized boolean insertBooking(String userEmail,
                                              String customerName,
                                              String customerPhone,
                                              String salonName,
                                              String serviceName,
                                              String servicePrice,
                                              String bookingDateTime,
                                              String totalPrice,
                                              String paymentMethod) {
        SQLiteDatabase db = getWritableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT id FROM bookings WHERE " +
                        "user_email=? AND " +
                        "salon_name=? AND " +
                        "service_name=? AND " +
                        "service_price=? AND " +
                        "booking_datetime=? AND " +
                        "total_price=? AND " +
                        "payment_method=?",
                new String[]{
                        userEmail, salonName, serviceName,
                        servicePrice, bookingDateTime,
                        totalPrice, paymentMethod
                });
        boolean alreadyExists = cursor.moveToFirst();
        cursor.close();
        if (alreadyExists) return true;

        ContentValues values = new ContentValues();
        values.put("user_email", userEmail);
        values.put("customer_name", customerName);
        values.put("customer_phone", customerPhone);
        values.put("salon_name", salonName);
        values.put("service_name", serviceName);
        values.put("service_price", servicePrice);
        values.put("booking_datetime", bookingDateTime);
        values.put("total_price", totalPrice);
        values.put("payment_method", paymentMethod);
        values.put("status", "Upcoming");

        return db.insert(TABLE_BOOKINGS, null, values) != -1;
    }

    public Cursor getBookingsForUser(String userEmail) {
        SQLiteDatabase db = getReadableDatabase();
        return db.rawQuery(
                "SELECT MAX(id) AS id, " +
                        "user_email, customer_name, customer_phone, salon_name, service_name, " +
                        "service_price, booking_datetime, " +
                        "total_price, payment_method, status " +
                        "FROM bookings " +
                        "WHERE user_email=? " +
                        "GROUP BY user_email, customer_name, customer_phone, salon_name, service_name, " +
                        "service_price, booking_datetime, total_price, " +
                        "payment_method, status " +
                        "ORDER BY MAX(id) DESC",
                new String[]{userEmail});
    }

    public Cursor getAllBookings() {
        SQLiteDatabase db = getReadableDatabase();
        return db.rawQuery("SELECT * FROM bookings ORDER BY id DESC", null);
    }

    public Cursor getBookingsForSalon(String salonName) {
        SQLiteDatabase db = getReadableDatabase();
        return db.rawQuery("SELECT * FROM bookings WHERE salon_name=? ORDER BY id DESC", new String[]{salonName});
    }

    public void deleteAllBookings() {
        SQLiteDatabase db = getWritableDatabase();
        db.delete(TABLE_BOOKINGS, null, null);
    }
}
