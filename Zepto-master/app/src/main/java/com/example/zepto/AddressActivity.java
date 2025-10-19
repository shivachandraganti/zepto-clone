package com.example.zepto;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class AddressActivity extends AppCompatActivity {

    private EditText etFullName, etStreetAddress, etCity, etState, etZipCode;
    private Button btnSaveAddress, btnDeleteAddress;

    private AppDatabase db;
    private Address currentAddress; // This will hold the loaded address object

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_address);

        // Find all views by their ID from your XML
        etFullName = findViewById(R.id.etFullName);
        etStreetAddress = findViewById(R.id.etStreetAddress);
        etCity = findViewById(R.id.etCity);
        etState = findViewById(R.id.etState);
        etZipCode = findViewById(R.id.etZipCode);
        btnSaveAddress = findViewById(R.id.btnSaveAddress);
        btnDeleteAddress = findViewById(R.id.btnDeleteAddress);

        // Get database instance
        db = AppDatabase.getDatabase(getApplicationContext());
        loadAddressFromDatabase();

        // Set click listeners for the buttons
        btnSaveAddress.setOnClickListener(v -> saveAddressToDatabase());
        btnDeleteAddress.setOnClickListener(v -> deleteAddressFromDatabase());
    }

    private void loadAddressFromDatabase() {
        // Run database operations on a background thread
        AppDatabase.databaseWriteExecutor.execute(() -> {
            // Get the first address from the database (we assume only one for now)
            currentAddress = db.addressDao().getAddress();

            // Update the UI on the main thread
            new Handler(Looper.getMainLooper()).post(() -> {
                if (currentAddress != null) {
                    etFullName.setText(currentAddress.getFullName());
                    etStreetAddress.setText(currentAddress.getStreetAddress());
                    etCity.setText(currentAddress.getCity());
                    etState.setText(currentAddress.getState());
                    etZipCode.setText(currentAddress.getZipCode());
                } else {
                    clearUIFields(); // If no address, make sure fields are empty
                }
            });
        });
    }

    private void saveAddressToDatabase() {
        String fullName = etFullName.getText().toString().trim();
        String street = etStreetAddress.getText().toString().trim();
        String city = etCity.getText().toString().trim();
        String state = etState.getText().toString().trim();
        String zip = etZipCode.getText().toString().trim();

        if (fullName.isEmpty() || street.isEmpty() || city.isEmpty() || state.isEmpty() || zip.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        AppDatabase.databaseWriteExecutor.execute(() -> {
            // If there's no current address, create a new one
            if (currentAddress == null) {
                currentAddress = new Address();
            }
            // Update the object's fields
            currentAddress.setFullName(fullName);
            currentAddress.setStreetAddress(street);
            currentAddress.setCity(city);
            currentAddress.setState(state);
            currentAddress.setZipCode(zip);

            // Insert/update the address in the database
            db.addressDao().insertAddress(currentAddress);

            // Show a success message on the main thread
            runOnUiThread(() -> Toast.makeText(AddressActivity.this, "Address Saved!", Toast.LENGTH_SHORT).show());
        });
    }

    private void deleteAddressFromDatabase() {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            if (currentAddress != null) {
                db.addressDao().deleteAddress(currentAddress);
                currentAddress = null; // Clear the local object
                // Update UI on the main thread
                runOnUiThread(() -> {
                    clearUIFields();
                    Toast.makeText(AddressActivity.this, "Address Deleted!", Toast.LENGTH_SHORT).show();
                });
            } else {
                runOnUiThread(() -> Toast.makeText(AddressActivity.this, "No address to delete", Toast.LENGTH_SHORT).show());
            }
        });
    }

    private void clearUIFields() {
        etFullName.setText("");
        etStreetAddress.setText("");
        etCity.setText("");
        etState.setText("");
        etZipCode.setText("");
    }
}
