package com.example.spotme;

import android.database.Cursor;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Arrays;

public class DebugActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private TextView tvDebug;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_debug);

        tvDebug = findViewById(R.id.tvDebug);
        Button btnCheckDb = findViewById(R.id.btnCheckDb);
        Button btnRecreateDb = findViewById(R.id.btnRecreateDb);
        Button btnCreateTestRide = findViewById(R.id.btnCreateTestRide);

        dbHelper = new DatabaseHelper(this);

        btnCheckDb.setOnClickListener(v -> checkDatabase());

        btnRecreateDb.setOnClickListener(v -> {
            dbHelper.getWritableDatabase().execSQL("DELETE FROM rides");
            dbHelper.getWritableDatabase().execSQL("DELETE FROM drivers");
            dbHelper.getWritableDatabase().execSQL("DELETE FROM passengers");
            dbHelper.getWritableDatabase().execSQL("DELETE FROM users");

            dbHelper.getWritableDatabase().execSQL(
                    "INSERT INTO users VALUES ('user1','passenger@test.com','123','Passenger','passenger',0)");
            dbHelper.getWritableDatabase().execSQL(
                    "INSERT INTO passengers VALUES ('passenger1','user1')");
            dbHelper.getWritableDatabase().execSQL(
                    "INSERT INTO users VALUES ('user2','driver@test.com','456','Driver','driver',0)");
            dbHelper.getWritableDatabase().execSQL(
                    "INSERT INTO drivers VALUES ('driver1','user2',0)");

            Toast.makeText(this, "Database reset", Toast.LENGTH_SHORT).show();
            checkDatabase();
        });

        btnCreateTestRide.setOnClickListener(v -> createTestRide());

        checkDatabase();
    }

    private void checkDatabase() {
        StringBuilder debugInfo = new StringBuilder();
        debugInfo.append("=== DATABASE DEBUG ===\n\n");

        String[] tables = {"users", "passengers", "drivers", "rides"};

        for (String table : tables) {
            debugInfo.append("=== ").append(table.toUpperCase()).append(" ===\n");

            Cursor cursor = dbHelper.getReadableDatabase()
                    .rawQuery("SELECT * FROM " + table, null);

            debugInfo.append("Rows: ").append(cursor.getCount()).append("\n");
            debugInfo.append("Columns: ")
                    .append(Arrays.toString(cursor.getColumnNames()))
                    .append("\n");

            if (cursor.moveToFirst()) {
                do {
                    debugInfo.append("ROW: ");
                    for (String col : cursor.getColumnNames()) {
                        debugInfo.append(col)
                                .append("=")
                                .append(cursor.getString(cursor.getColumnIndex(col)))
                                .append(" | ");
                    }
                    debugInfo.append("\n");
                } while (cursor.moveToNext());
            } else {
                debugInfo.append("TABLE EMPTY\n");
            }

            cursor.close();
            debugInfo.append("\n");
        }

        tvDebug.setText(debugInfo.toString());
        Log.d("DebugActivity", debugInfo.toString());
    }

    private void createTestRide() {
        Cursor c = dbHelper.getReadableDatabase()
                .rawQuery("SELECT passenger_id FROM passengers WHERE passenger_id='passenger1'", null);

        if (!c.moveToFirst()) {
            tvDebug.append("\n❌ passenger1 NOT FOUND\n");
            c.close();
            return;
        }
        c.close();

        String rideId = "debug_" + System.currentTimeMillis();
        String ts = String.valueOf(System.currentTimeMillis());

        android.content.ContentValues cv = new android.content.ContentValues();
        cv.put("ride_id", rideId);
        cv.put("passenger_id", "passenger1");
        cv.put("pickup_address", "Debug Location");
        cv.put("status", "REQUESTED");
        cv.put("requested_at", ts);
        cv.put("fare", 12.5);

        boolean success = dbHelper.getWritableDatabase()
                .insert("rides", null, cv) != -1;

        if (success) {
            tvDebug.append("\n✅ Ride created: " + rideId + "\n");
            checkDatabase();
        } else {
            tvDebug.append("\n❌ Failed to create ride\n");
        }
    }

}
