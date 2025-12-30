package com.example.spotme;
import android.database.Cursor;
import android.content.SharedPreferences;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;

public class LoginActivity extends AppCompatActivity {

    TextInputEditText etEmail, etPassword;
    MaterialButton btnLogin;
    TextView btnRegisterLink;

    // NEW: Variables for the CardView selection instead of RadioGroup
    MaterialCardView passengerCard, driverCard;
    String selectedRole = "PASSENGER"; // Default role

    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_loginn);

        db = new DatabaseHelper(this);

        // Initialize Text Fields and Buttons
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnRegisterLink = findViewById(R.id.btnRegisterLink);

        // --- FIX STARTS HERE ---

        // 1. Initialize the Cards (Instead of RadioGroup)
        passengerCard = findViewById(R.id.passengerCard);
        driverCard = findViewById(R.id.driverCard);

        // 2. Set Click Listeners to handle selection
        passengerCard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                updateRoleSelection("PASSENGER");
            }
        });

        driverCard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                updateRoleSelection("DRIVER");
            }
        });

        // --- FIX ENDS HERE ---
        btnRegisterLink.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
            }
        });
        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String email = etEmail.getText().toString();
                String password = etPassword.getText().toString();

                if (email.isEmpty() || password.isEmpty()) {
                    Toast.makeText(LoginActivity.this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                } else {
                    // 1. Verify credentials
                    if (db.checkEmailPasswordRole(email, password, selectedRole)) {

                        // 2. Get the user_id from the database
                        Cursor cursor = db.login(email, selectedRole.toLowerCase()); // Note: login method uses lowercase in DB
                        if (cursor != null && cursor.moveToFirst()) {
                            String userId = cursor.getString(cursor.getColumnIndexOrThrow("user_id"));

                            // 3. Get the passenger_id or driver_id
                            String profileId = db.getProfileId(userId, selectedRole.toLowerCase());
                            cursor.close();

                            // 4. SAVE to SharedPreferences so PassengerHomeActivity can find it
                            SharedPreferences prefs = getSharedPreferences("SpotMePrefs", MODE_PRIVATE);
                            SharedPreferences.Editor editor = prefs.edit();
                            editor.putString("profileId", profileId);
                            editor.apply();

                            // 5. Navigate
                            if (selectedRole.equals("PASSENGER")) {
                                startActivity(new Intent(LoginActivity.this, PassengerHomeActivity.class));
                            } else {
                                startActivity(new Intent(LoginActivity.this, DriverHomeActivity.class));
                            }
                            finish();
                        }
                    } else {
                        Toast.makeText(LoginActivity.this, "Invalid Credentials", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        });
    }
    // Helper method to update UI when a card is clicked
    private void updateRoleSelection(String role) {
        this.selectedRole = role;

        // Define Colors
        int selectedColor = Color.parseColor("#E7F1FF"); // Light Blue
        int unselectedColor = Color.parseColor("#FFFFFF"); // White
        int strokeSelected = Color.parseColor("#3A86FF"); // Blue Border
        int strokeUnselected = Color.parseColor("#E9ECEF"); // Gray Border

        if (role.equals("PASSENGER")) {
            // Highlight Passenger
            passengerCard.setCardBackgroundColor(selectedColor);
            passengerCard.setStrokeColor(strokeSelected);
            passengerCard.setStrokeWidth(dpToPx(2));

            // Dim Driver
            driverCard.setCardBackgroundColor(unselectedColor);
            driverCard.setStrokeColor(strokeUnselected);
            driverCard.setStrokeWidth(dpToPx(1));
        } else {
            // Highlight Driver
            driverCard.setCardBackgroundColor(selectedColor);
            driverCard.setStrokeColor(strokeSelected);
            driverCard.setStrokeWidth(dpToPx(2));

            // Dim Passenger
            passengerCard.setCardBackgroundColor(unselectedColor);
            passengerCard.setStrokeColor(strokeUnselected);
            passengerCard.setStrokeWidth(dpToPx(1));
        }
    }

    // Helper to convert DP to Pixels for stroke width
    private int dpToPx(int dp) {
        float density = getResources().getDisplayMetrics().density;
        return Math.round((float) dp * density);
    }
}
