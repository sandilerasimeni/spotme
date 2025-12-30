package com.example.spotme;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;
import java.util.List;
import java.util.ArrayList;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "spotme.db";
    private static final int DATABASE_VERSION = 12; // Increment to force upgrade

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
        Log.d("DB_HELPER", "DatabaseHelper created with version: " + DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createUsersTable = "CREATE TABLE users (" +
                "user_id TEXT PRIMARY KEY," +
                "email TEXT UNIQUE NOT NULL," +
                "password TEXT," + // <--- NEW COLUMN
                "phone TEXT," +
                "name TEXT," +
                "user_type TEXT NOT NULL," +
                "total_earnings REAL DEFAULT 0)";

        Log.d("DB_HELPER", "Executing: " + createUsersTable);
        db.execSQL(createUsersTable);

        db.execSQL("CREATE TABLE passengers (" +
                "passenger_id TEXT PRIMARY KEY," +
                "user_id TEXT)");

        db.execSQL("CREATE TABLE drivers (" +
                "driver_id TEXT PRIMARY KEY," +
                "user_id TEXT," +
                "is_online INTEGER DEFAULT 0)");

        db.execSQL("CREATE TABLE rides (" +
                "ride_id TEXT PRIMARY KEY," +
                "passenger_id TEXT," +
                "driver_id TEXT," +
                "pickup_address TEXT," +
                "status TEXT," +
                "requested_at TEXT," +
                "fare REAL)");

        insertSampleData(db);
        Log.d("DB_HELPER", "Database created successfully");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        Log.d("DB_HELPER", "Upgrading database from version " + oldVersion + " to " + newVersion);

        // Drop all tables
        db.execSQL("DROP TABLE IF EXISTS rides");
        db.execSQL("DROP TABLE IF EXISTS drivers");
        db.execSQL("DROP TABLE IF EXISTS passengers");
        db.execSQL("DROP TABLE IF EXISTS users");

        // Recreate tables
        onCreate(db);
    }



    public boolean passengerHasActiveRide(String passengerId) {
        Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT 1 FROM rides WHERE passenger_id=? AND status IN ('REQUESTED','ACCEPTED') LIMIT 1",
                new String[]{passengerId}
        );

        boolean hasRide = cursor.moveToFirst();
        cursor.close();
        return hasRide;
    }

    public Cursor login(String email, String role) {
        SQLiteDatabase db = getReadableDatabase();
        // Using uppercase to match your insertSampleData logic ("PASSENGER"/"DRIVER")
        return db.rawQuery("SELECT * FROM users WHERE email=? AND user_type=?",
                new String[]{email, role.toUpperCase()});
    }

    public String getProfileId(String userId, String role) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c;
        // Standardizing to ignore case for the comparison
        if (role.equalsIgnoreCase("PASSENGER")) {
            c = db.rawQuery("SELECT passenger_id FROM passengers WHERE user_id=?", new String[]{userId});
        } else {
            c = db.rawQuery("SELECT driver_id FROM drivers WHERE user_id=?", new String[]{userId});
        }

        String id = null;
        if (c != null && c.moveToFirst()) {
            id = c.getString(0);
            c.close();
        }
        return id;
    }


    public boolean startHeadingToPassenger(String rideId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("status", "HEADING");
        // FIX: Changed "rides_table" to "rides"
        return db.update("rides", values, "ride_id = ?", new String[]{rideId}) > 0;
    }
    public boolean createRide(String rideId, String passengerId, String pickup, double fare) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("ride_id", rideId);
        cv.put("passenger_id", passengerId);
        cv.put("pickup_address", pickup); // Ensure this key matches your onCreate
        cv.put("status", "REQUESTED");

        // CHANGE: Use System.currentTimeMillis() as a Long
        cv.put("requested_at", System.currentTimeMillis());

        cv.put("fare", fare);
        return db.insert("rides", null, cv) != -1; // Ensure table name is "rides"
    }

    public List<Ride> getPassengerRides(String passengerId) {
        List<Ride> rides = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        // Modified query to include driver info
        String query = "SELECT r.*, u.name as driver_name FROM rides r " +
                "LEFT JOIN drivers d ON r.driver_id = d.driver_id " +
                "LEFT JOIN users u ON d.user_id = u.user_id " +
                "WHERE r.passenger_id = ? " +
                "ORDER BY r.requested_at DESC";

        Cursor cursor = db.rawQuery(query, new String[]{passengerId});

        if (cursor != null && cursor.moveToFirst()) {
            do {
                Ride ride = new Ride();

                // Set basic ride info
                ride.setRideId(cursor.getString(cursor.getColumnIndexOrThrow("ride_id")));
                ride.setPassengerId(cursor.getString(cursor.getColumnIndexOrThrow("passenger_id")));

                // Set driver info if available
                String driverId = cursor.getString(cursor.getColumnIndexOrThrow("driver_id"));
                if (driverId != null) {
                    ride.setDriverId(driverId);

                    // Get driver name from the joined table
                    String driverName = cursor.getString(cursor.getColumnIndexOrThrow("driver_name"));
                    ride.setDriverName(driverName);
                }

                // Set pickup address
                int pickupIdx = cursor.getColumnIndex("pickup_address");
                if (pickupIdx != -1) {
                    ride.setPickupAddress(cursor.getString(pickupIdx));
                } else {
                    ride.setPickupAddress(cursor.getString(cursor.getColumnIndexOrThrow("pickup")));
                }

                ride.setStatus(cursor.getString(cursor.getColumnIndexOrThrow("status")));
                ride.setFare(cursor.getDouble(cursor.getColumnIndexOrThrow("fare")));

                // Format the time correctly
                long timeMillis = cursor.getLong(cursor.getColumnIndexOrThrow("requested_at"));
                ride.setRequestedAt(new java.text.SimpleDateFormat("dd MMM, HH:mm",
                        java.util.Locale.getDefault()).format(new java.util.Date(timeMillis)));

                rides.add(ride);
            } while (cursor.moveToNext());
            cursor.close();
        }
        return rides;
    }
    public boolean registerUser(String name, String email, String phone, String password, String role) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.beginTransaction(); // Use transaction for multi-table safety
        try {
            String userId = "u_" + System.currentTimeMillis();

            // 1. Insert into Users Table
            ContentValues userValues = new ContentValues();
            userValues.put("user_id", userId);
            userValues.put("email", email);
            userValues.put("password", password);
            userValues.put("phone", phone);
            userValues.put("name", name);
            userValues.put("user_type", role.toUpperCase());
            userValues.put("total_earnings", 0);

            long userResult = db.insert("users", null, userValues);
            if (userResult == -1) return false;

            // 2. Insert into Role-Specific Table
            if (role.equalsIgnoreCase("PASSENGER")) {
                ContentValues pValues = new ContentValues();
                pValues.put("passenger_id", "p_" + System.currentTimeMillis());
                pValues.put("user_id", userId);
                db.insert("passengers", null, pValues);
            } else {
                ContentValues dValues = new ContentValues();
                dValues.put("driver_id", "d_" + System.currentTimeMillis());
                dValues.put("user_id", userId);
                dValues.put("is_online", 0);
                db.insert("drivers", null, dValues);
            }

            db.setTransactionSuccessful();
            return true;
        } catch (Exception e) {
            Log.e("DB_HELPER", "Registration Error: " + e.getMessage());
            return false;
        } finally {
            db.endTransaction();
        }
    }
    private void insertSampleData(SQLiteDatabase db) {
        try {
            // Insert passenger user
            ContentValues passengerUser = new ContentValues();
            passengerUser.put("user_id", "u1");
            passengerUser.put("email", "passenger@test.com");
            passengerUser.put("password", "password123"); // <--- NEW
            passengerUser.put("phone", "000");
            passengerUser.put("name", "Passenger");
            passengerUser.put("user_type", "PASSENGER"); // Ensure case matches your LoginActivity logic
            passengerUser.put("total_earnings", 0);
            db.insert("users", null, passengerUser);

            // Insert passenger details
            ContentValues passenger = new ContentValues();
            passenger.put("passenger_id", "p1");
            passenger.put("user_id", "u1");
            db.insert("passengers", null, passenger);

            // Insert driver user
            ContentValues driverUser = new ContentValues();
            driverUser.put("user_id", "u2");
            driverUser.put("email", "driver@test.com");
            driverUser.put("password", "password123"); // <--- NEW
            driverUser.put("phone", "000");
            driverUser.put("name", "Driver");
            driverUser.put("user_type", "DRIVER"); // Ensure case matches your LoginActivity logic
            driverUser.put("total_earnings", 0);
            db.insert("users", null, driverUser);

            // Insert driver details
            ContentValues driver = new ContentValues();
            driver.put("driver_id", "d1");
            driver.put("user_id", "u2");
            driver.put("is_online", 0);
            db.insert("drivers", null, driver);

        } catch (Exception e) {
            Log.e("DB_HELPER", "Error inserting sample data: " + e.getMessage());
        }
    }
    // checks if email, password, and role match a user in the database
    public boolean checkEmailPasswordRole(String email, String password, String role) {
        SQLiteDatabase db = this.getReadableDatabase();

        // Query checks for matching email AND matching password AND matching user_type
        String selection = "email = ? AND password = ? AND user_type = ?";
        String[] selectionArgs = { email, password, role };

        Cursor cursor = db.query("users", null, selection, selectionArgs, null, null, null);

        boolean exists = (cursor.getCount() > 0);
        cursor.close();

        return exists;
    }

    public boolean cancelPassengerRide(String passengerId) {
        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("status", "CANCELLED");

        int rowsUpdated = db.update("rides",
                values,
                "passenger_id = ? AND status IN ('REQUESTED', 'ACCEPTED')",
                new String[]{passengerId});

        return rowsUpdated > 0;
    }
// Inside DatabaseHelper.java


    // Inside DatabaseHelper.java


    public boolean driverArrived(String rideId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        // Change from "DRIVER_ARRIVED" to "ARRIVED"
        values.put("status", "ARRIVED");

        String whereClause = "ride_id = ?";
        String[] whereArgs = { rideId };

        int count = db.update("rides", values, whereClause, whereArgs);
        return count > 0;
    }
    public Cursor getRequestedRides() {
        SQLiteDatabase db = this.getReadableDatabase();
        // FIX: Changed "rides_table" to "rides"
        return db.rawQuery("SELECT * FROM rides WHERE status = ?", new String[]{"REQUESTED"});
    }

    public boolean acceptRide(String rideId, String driverId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("driver_id", driverId);
        values.put("status", "ACCEPTED");
        // FIX: Changed "rides_table" to "rides"
        return db.update("rides", values, "ride_id = ?", new String[]{rideId}) > 0;
    }

    public boolean completeRide(String rideId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("status", "COMPLETED");
        // Fixed: table name "rides"
        return db.update("rides", values, "ride_id = ?", new String[]{rideId}) > 0;
    }

    public String getPassengerName(String passengerId) {
        SQLiteDatabase db = this.getReadableDatabase();
        String passengerName = ""; // Default if not found

        // Replace "users_table", "name", and "user_id" with your actual table/column names
        String tableName = "users";
        String[] columns = { "name" };
        String selection = "user_id = ?";
        String[] selectionArgs = { passengerId };

        Cursor cursor = db.query(tableName, columns, selection, selectionArgs, null, null, null);

        if (cursor != null) {
            if (cursor.moveToFirst()) {
                // Get the string from the first column (index 0)
                passengerName = cursor.getString(0);
            }
            cursor.close();
        }

        return passengerName;
    }

    public boolean isDriverOnline(String driverId) {
        SQLiteDatabase db = this.getReadableDatabase();
        boolean isOnline = false;
        // Fixed: table name "drivers"
        Cursor cursor = db.query("drivers", new String[]{"is_online"}, "driver_id = ?", new String[]{driverId}, null, null, null);
        if (cursor != null && cursor.moveToFirst()) {
            isOnline = (cursor.getInt(0) == 1);
            cursor.close();
        }
        return isOnline;
    }

    public boolean setDriverOnlineStatus(String driverId, boolean isOnline) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("is_online", isOnline ? 1 : 0);
        // Fixed: table name "drivers"
        return db.update("drivers", values, "driver_id = ?", new String[]{driverId}) > 0;
    }


}