package com.example.spotme;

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

public class RegisterActivity extends AppCompatActivity {

    TextInputEditText etName, etEmail, etPhone, etPassword;
    MaterialButton btnRegister;
    TextView btnLoginLink;
    MaterialCardView passengerCard, driverCard;

    String selectedRole = "PASSENGER"; // Default
    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        db = new DatabaseHelper(this);

        // Initialize Views
        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPhone = findViewById(R.id.etPhone);
        etPassword = findViewById(R.id.etPassword);
        btnRegister = findViewById(R.id.btnRegister);
        btnLoginLink = findViewById(R.id.btnLoginLink);
        passengerCard = findViewById(R.id.passengerCard);
        driverCard = findViewById(R.id.driverCard);

        // Role selection listeners
        passengerCard.setOnClickListener(v -> updateRoleSelection("PASSENGER"));
        driverCard.setOnClickListener(v -> updateRoleSelection("DRIVER"));

        // Go back to login
        btnLoginLink.setOnClickListener(v -> {
            onBackPressed();
        });

        btnRegister.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String phone = etPhone.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (name.isEmpty() || email.isEmpty() || phone.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "All fields are required", Toast.LENGTH_SHORT).show();
                return;
            }

            // Register using the helper method you added
            boolean success = db.registerUser(name, email, phone, password, selectedRole);

            if (success) {
                Toast.makeText(this, "Registration successful!", Toast.LENGTH_SHORT).show();
                finish(); // Go back to login screen
            } else {
                Toast.makeText(this, "Registration failed. Email may already exist.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateRoleSelection(String role) {
        this.selectedRole = role;

        int selectedColor = Color.parseColor("#E7F1FF");
        int unselectedColor = Color.parseColor("#FFFFFF");
        int strokeSelected = Color.parseColor("#3A86FF");
        int strokeUnselected = Color.parseColor("#E9ECEF");

        if (role.equals("PASSENGER")) {
            passengerCard.setCardBackgroundColor(selectedColor);
            passengerCard.setStrokeColor(strokeSelected);
            passengerCard.setStrokeWidth(dpToPx(2));
            driverCard.setCardBackgroundColor(unselectedColor);
            driverCard.setStrokeColor(strokeUnselected);
            driverCard.setStrokeWidth(dpToPx(1));
        } else {
            driverCard.setCardBackgroundColor(selectedColor);
            driverCard.setStrokeColor(strokeSelected);
            driverCard.setStrokeWidth(dpToPx(2));
            passengerCard.setCardBackgroundColor(unselectedColor);
            passengerCard.setStrokeColor(strokeUnselected);
            passengerCard.setStrokeWidth(dpToPx(1));
        }
    }

    private int dpToPx(int dp) {
        float density = getResources().getDisplayMetrics().density;
        return Math.round((float) dp * density);
    }
}