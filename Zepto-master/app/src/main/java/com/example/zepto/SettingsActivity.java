package com.example.zepto;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button; // <-- Import the Button class
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class SettingsActivity extends AppCompatActivity {

    // These variables now match the IDs in your XML
    private TextView tvUserName, tvPhoneNumber;
    private View yourOrdersButton; // Using View because it's a LinearLayout
    private View profileEditButton;  // The whole profile section is clickable
    private View addressButton;
    private Button btnLogout; // <-- ADDED: For the logout button

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        // --- Using the EXACT IDs from your activity_settings.xml file ---
        tvUserName = findViewById(R.id.tvUserName);
        tvPhoneNumber = findViewById(R.id.tvPhoneNumber);
        yourOrdersButton = findViewById(R.id.layoutOrders);
        profileEditButton = findViewById(R.id.layoutProfile);
        addressButton = findViewById(R.id.layoutAddress);
        btnLogout = findViewById(R.id.btnLogout); // <-- FIND THE LOGOUT BUTTON

        // Set up click listeners for the correct views
        yourOrdersButton.setOnClickListener(v -> {
            startActivity(new Intent(SettingsActivity.this, OrdersActivity.class));
        });

        profileEditButton.setOnClickListener(v -> {
            startActivity(new Intent(SettingsActivity.this, ProfileActivity.class));
        });

        addressButton.setOnClickListener(v -> {
            startActivity(new Intent(SettingsActivity.this, AddressActivity.class));
        });

        // --- THIS IS THE NEWLY ADDED LOGIC FOR THE LOGOUT BUTTON ---
        btnLogout.setOnClickListener(v -> {
            // Create an Intent to go back to the MainActivity (login screen)
            Intent intent = new Intent(SettingsActivity.this, MainActivity.class);

            // These flags are very important. They clear the entire task history,
            // so the user cannot press the "back" button to return to the settings
            // or product pages after logging out.
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

            // Start the login activity
            startActivity(intent);

            // Finish the current activity
            finish();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Load and display user data every time the screen is shown
        loadUserData();
    }

    private void loadUserData() {
        SharedPreferences prefs = getSharedPreferences(MainActivity.PREFS_NAME, MODE_PRIVATE);
        // Using the keys we have established for consistency
        String name = prefs.getString(ProfileActivity.KEY_USER_NAME, "ABC XYZ");
        String phone = prefs.getString(MainActivity.KEY_PHONE_NUMBER, "Not Available");

        tvUserName.setText(name);
        tvPhoneNumber.setText(phone);
    }
}
