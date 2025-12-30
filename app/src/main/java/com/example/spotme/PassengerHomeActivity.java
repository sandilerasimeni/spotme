package com.example.spotme;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.card.MaterialCardView;
import java.util.ArrayList;
import java.util.List;

public class PassengerHomeActivity extends AppCompatActivity {

    private String passengerId;
    private Button btnRequest;
    private Button btnCancelRide;
    private TextView tvStatus, tvGreetingName;
    private MaterialCardView statusCard; // New UI element
    private DatabaseHelper db;
    private RecyclerView recyclerView;
    private RideHistoryAdapter adapter;
    private List<Ride> rideHistoryList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_passenger_home);

        // Standard Initializations
        btnRequest = findViewById(R.id.btnRequestRide);
        tvStatus = findViewById(R.id.tvStatus);
        btnCancelRide = findViewById(R.id.btnCancelRide);
        recyclerView = findViewById(R.id.recyclerViewRides);

        // New UI Components
        statusCard = findViewById(R.id.statusCard);
        tvGreetingName = findViewById(R.id.tvGreetingName);

        db = new DatabaseHelper(this);

        SharedPreferences prefs = getSharedPreferences("SpotMePrefs", MODE_PRIVATE);
        passengerId = prefs.getString("profileId", null);

        if (passengerId == null) {
            Toast.makeText(this, "Error: Passenger ID not found. Please login again.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        // Setup RecyclerView
        adapter = new RideHistoryAdapter(rideHistoryList);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        btnRequest.setOnClickListener(v -> {
            if (db.passengerHasActiveRide(passengerId)) {
                Toast.makeText(this, "You already have an active ride.", Toast.LENGTH_LONG).show();
                updateUI();
            } else {
                startActivity(new Intent(PassengerHomeActivity.this, RequestRideActivity.class));
            }
        });

        btnCancelRide.setOnClickListener(v -> cancelActiveRide());
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateUI();
        loadRideHistory();
    }

    private void updateUI() {
        if (passengerId == null) return;

        boolean hasActiveRide = db.passengerHasActiveRide(passengerId);

        if (hasActiveRide) {
            tvStatus.setText("Ride in Progress");
            tvStatus.setTextColor(Color.parseColor("#3A86FF")); // Theme Blue
            btnCancelRide.setVisibility(View.VISIBLE);
            btnRequest.setEnabled(false);
            btnRequest.setAlpha(0.5f);
            statusCard.setStrokeColor(Color.parseColor("#3A86FF"));
        } else {
            tvStatus.setText("Ready to ride");
            tvStatus.setTextColor(Color.parseColor("#212529"));
            btnCancelRide.setVisibility(View.GONE);
            btnRequest.setEnabled(true);
            btnRequest.setAlpha(1.0f);
            btnRequest.setText("Request Ride");
            statusCard.setStrokeColor(Color.parseColor("#E7F1FF"));
        }
    }

    private void loadRideHistory() {
        if (passengerId == null) return;
        List<Ride> rides = db.getPassengerRides(passengerId);
        if (rides != null && !rides.isEmpty()) {
            adapter.updateRideList(rides);
        } else {
            rideHistoryList.clear();
            adapter.updateRideList(rideHistoryList);
        }
    }

    private void cancelActiveRide() {
        if (db.cancelPassengerRide(passengerId)) {
            Toast.makeText(this, "Ride cancelled successfully", Toast.LENGTH_SHORT).show();
            updateUI();
            loadRideHistory();
        } else {
            Toast.makeText(this, "No active ride to cancel", Toast.LENGTH_SHORT).show();
        }
    }
}