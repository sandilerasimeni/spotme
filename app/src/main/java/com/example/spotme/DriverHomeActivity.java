package com.example.spotme;

import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import android.os.Handler;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.switchmaterial.SwitchMaterial;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DriverHomeActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private String driverId;
    private RecyclerView recyclerView;
    private RideRequestsAdapter adapter;
    private List<Ride> rideList;
    private SwitchMaterial switchOnline;
    private TextView tvStatusLabel;
    private Handler autoRefreshHandler = new Handler();
    private static final long REFRESH_INTERVAL = 3000; // 3 seconds

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_driver_home);

        db = new DatabaseHelper(this);
        SharedPreferences prefs = getSharedPreferences("SpotMePrefs", MODE_PRIVATE);
        driverId = prefs.getString("profileId", null);

        recyclerView = findViewById(R.id.rvRideRequests);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        rideList = new ArrayList<>();

        tvStatusLabel = findViewById(R.id.tvStatusLabel);
        switchOnline = findViewById(R.id.switchOnline);

        adapter = new RideRequestsAdapter(rideList, new RideRequestsAdapter.OnRequestActionListener() {
            @Override
            public void onAcceptClicked(Ride ride) {
                if (db.acceptRide(ride.getRideId(), driverId)) {
                    loadAvailableRides(); // Refresh the entire list
                    Toast.makeText(DriverHomeActivity.this, "Ride Accepted", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onHeadingClicked(Ride ride) {
                if (db.startHeadingToPassenger(ride.getRideId())) {
                    loadAvailableRides(); // Refresh the entire list
                    Toast.makeText(DriverHomeActivity.this, "Heading to passenger", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onArrivedClicked(Ride ride) {
                if (db.driverArrived(ride.getRideId())) {
                    loadAvailableRides(); // Refresh the entire list
                    Toast.makeText(DriverHomeActivity.this, "Driver arrived at pickup", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCompleteClicked(Ride ride) {
                if (db.completeRide(ride.getRideId())) {
                    loadAvailableRides(); // Ride will disappear from list (COMPLETED not in query)
                    Toast.makeText(DriverHomeActivity.this, "Ride completed", Toast.LENGTH_SHORT).show();
                }
            }
        });
        recyclerView.setAdapter(adapter);

        boolean isOnline = db.isDriverOnline(driverId);
        switchOnline.setChecked(isOnline);
        tvStatusLabel.setText(isOnline ? "Online" : "Offline");

        switchOnline.setOnCheckedChangeListener((buttonView, isChecked) -> {
            db.setDriverOnlineStatus(driverId, isChecked);
            tvStatusLabel.setText(isChecked ? "Online" : "Offline");

            if (isChecked) {
                loadAvailableRides();
                autoRefreshHandler.postDelayed(autoRefreshRunnable, REFRESH_INTERVAL);
            } else {
                rideList.clear();
                adapter.notifyDataSetChanged();
                autoRefreshHandler.removeCallbacks(autoRefreshRunnable);
                Toast.makeText(this, "You are offline. No requests shown.", Toast.LENGTH_SHORT).show();
            }
        });

        if (isOnline) loadAvailableRides();
    }
    private Runnable autoRefreshRunnable = new Runnable() {
        @Override
        public void run() {
            if (db.isDriverOnline(driverId)) {
                loadAvailableRides();
            }
            autoRefreshHandler.postDelayed(this, REFRESH_INTERVAL);
        }
    };
    private void loadAvailableRides() {
        rideList.clear();
        if (!db.isDriverOnline(driverId)) return;

        // Show: 1) REQUESTED rides (any driver can accept)
        //       2) Rides THIS driver has accepted and are still in progress
        Cursor c = db.getReadableDatabase().rawQuery(
                "SELECT * FROM rides WHERE status = 'REQUESTED' " +
                        "OR (driver_id = ? AND status IN ('ACCEPTED', 'HEADING', 'DRIVER_ARRIVED', 'ARRIVED')) " +
                        "ORDER BY requested_at DESC",
                new String[]{driverId}
        );

        if (c.moveToFirst()) {
            do {
                String rideId = c.getString(c.getColumnIndexOrThrow("ride_id"));
                String passengerId = c.getString(c.getColumnIndexOrThrow("passenger_id"));
                String status = c.getString(c.getColumnIndexOrThrow("status"));
                String pickup = c.getString(c.getColumnIndexOrThrow("pickup_address"));
                long requestedAt = c.getLong(c.getColumnIndexOrThrow("requested_at"));
                String passengerName = db.getPassengerName(passengerId);
                String requestTime = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
                        .format(new Date(requestedAt));

                Ride ride = new Ride(rideId, passengerId, passengerName, pickup, status, requestTime);
                rideList.add(ride);
            } while (c.moveToNext());
        }
        c.close();
        adapter.notifyDataSetChanged();
    }
    @Override
    protected void onDestroy() {
        super.onDestroy();
        autoRefreshHandler.removeCallbacks(autoRefreshRunnable);
        db.setDriverOnlineStatus(driverId, false);
    }
}
