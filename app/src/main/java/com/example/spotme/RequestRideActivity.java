package com.example.spotme;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import java.util.UUID;
import java.util.Locale;

public class RequestRideActivity extends AppCompatActivity {

    private TextInputEditText etPickupLocation, etDestination;
    private TextView tvEstimatedFare;
    private MaterialButton btnConfirmRide, btnCancel;
    private DatabaseHelper dbHelper;
    private String passengerId;

    // Pricing Constants
    private final double BASE_FARE = 5.00;
    private final double PER_CHAR_RATE = 0.10;
    private double currentCalculatedFare = 5.00;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ride_request);

        dbHelper = new DatabaseHelper(this);
        loadPassengerSession();
        initializeViews();
        setupClickListeners();
        setupPriceListeners(); // Initialize the dynamic pricing logic
    }

    private void loadPassengerSession() {
        SharedPreferences prefs = getSharedPreferences("SpotMePrefs", MODE_PRIVATE);
        passengerId = prefs.getString("profileId", null);

        if (passengerId == null) {
            Toast.makeText(this, "Session expired. Please login again.", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void initializeViews() {
        etPickupLocation = findViewById(R.id.etPickupLocation);
        etDestination = findViewById(R.id.etDestination);
        tvEstimatedFare = findViewById(R.id.tvEstimatedFare);
        btnConfirmRide = findViewById(R.id.btnConfirmRide);
        btnCancel = findViewById(R.id.btnCancel);

        // Set initial price display
        updatePriceDisplay();
    }

    private void setupPriceListeners() {
        TextWatcher priceWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                calculateFare();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        };

        // Update price whenever pickup or destination changes
        etPickupLocation.addTextChangedListener(priceWatcher);
        etDestination.addTextChangedListener(priceWatcher);
    }

    private void calculateFare() {
        String pickup = etPickupLocation.getText().toString();
        String dest = etDestination.getText().toString();

        // Calculation: Base Fare + (Total length of both addresses * rate)
        int totalChars = pickup.length() + dest.length();
        currentCalculatedFare = BASE_FARE + (totalChars * PER_CHAR_RATE);

        updatePriceDisplay();
    }

    private void updatePriceDisplay() {
        tvEstimatedFare.setText(String.format(Locale.getDefault(), "Estimated Fare: $%.2f", currentCalculatedFare));
    }

    private void setupClickListeners() {
        btnConfirmRide.setOnClickListener(v -> handleRideRequest());
        btnCancel.setOnClickListener(v -> finish());
    }

    // Inside RequestRideActivity.java -> update handleRideRequest

    private void handleRideRequest() {

        // ❌ BLOCK if already has active ride
        if (dbHelper.passengerHasActiveRide(passengerId)) {
            Toast.makeText(
                    this,
                    "You already have an active ride. Cancel it first.",
                    Toast.LENGTH_LONG
            ).show();
            return;
        }

        String pickup = etPickupLocation.getText().toString().trim();
        String dest = etDestination.getText().toString().trim();

        if (pickup.isEmpty() || dest.isEmpty()) {
            Toast.makeText(this, "Please enter locations", Toast.LENGTH_SHORT).show();
            return;
        }

        String rideId = "ride_" + System.currentTimeMillis();
        String fullPath = pickup + " to " + dest;

        boolean success = dbHelper.createRide(
                rideId,
                passengerId,
                fullPath,
                currentCalculatedFare
        );

        if (success) {
            Toast.makeText(this, "Ride Requested!", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Request Failed.", Toast.LENGTH_SHORT).show();
        }
    }




}