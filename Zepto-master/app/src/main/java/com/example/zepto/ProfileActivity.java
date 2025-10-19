package com.example.zepto;

import androidx.appcompat.app.AppCompatActivity;
import android.content.SharedPreferences;import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

public class ProfileActivity extends AppCompatActivity {

    private EditText etName, etEmail, etPhone;
    private TextView tvProfileInfo;
    private Button btnEdit, btnSave, btnDelete;
    private SharedPreferences sharedPreferences;

    // --- THESE KEYS ARE NOW DEFINED CENTRALLY IN MAINACTIVITY ---
    // We will now use MainActivity.PREFS_NAME, MainActivity.KEY_PHONE_NUMBER, etc.
    public static final String KEY_USER_NAME = "userName";
    public static final String KEY_USER_EMAIL = "userEmail";


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPhone = findViewById(R.id.etPhone);
        tvProfileInfo = findViewById(R.id.tvProfileInfo);
        btnEdit = findViewById(R.id.btnEdit);
        btnSave = findViewById(R.id.btnSave);
        btnDelete = findViewById(R.id.btnDelete);

        // --- THIS IS THE FIX: Use the SAME SharedPreferences as other activities ---
        sharedPreferences = getSharedPreferences(MainActivity.PREFS_NAME, MODE_PRIVATE);

        loadProfileData();
        setEditable(false); // Start with fields disabled

        btnEdit.setOnClickListener(v -> {
            setEditable(true);
            Toast.makeText(this, "You can now edit your profile", Toast.LENGTH_SHORT).show();
        });

        btnSave.setOnClickListener(v -> {
            saveProfileData();
            setEditable(false); // Disable fields after saving
        });

        btnDelete.setOnClickListener(v -> deleteProfileData());
    }

    private void loadProfileData() {
        // Use the correct, shared keys to load data
        String name = sharedPreferences.getString(KEY_USER_NAME, "ABC XYZ");
        String email = sharedPreferences.getString(KEY_USER_EMAIL, "Not Available");
        String phone = sharedPreferences.getString(MainActivity.KEY_PHONE_NUMBER, "");

        // Set the text for the editable fields
        etName.setText(name);
        etEmail.setText(email);
        etPhone.setText(phone);

        // Update the display text
        String profileInfo = "Name: " + name + "\nEmail: " + email + "\nPhone: " + phone;
        tvProfileInfo.setText(profileInfo);
    }

    private void saveProfileData() {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        // Use the correct, shared keys to save data
        editor.putString(KEY_USER_NAME, etName.getText().toString().trim());
        editor.putString(KEY_USER_EMAIL, etEmail.getText().toString().trim());
        editor.putString(MainActivity.KEY_PHONE_NUMBER, etPhone.getText().toString().trim());
        editor.apply();

        Toast.makeText(this, "Profile Saved!", Toast.LENGTH_SHORT).show();
        loadProfileData(); // Reload to show the updated information
    }



    private void deleteProfileData() {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        // Clear user-specific data, but maybe keep the phone number for login
        editor.remove(KEY_USER_NAME);
        editor.remove(KEY_USER_EMAIL);
        editor.apply();

        Toast.makeText(this, "Profile Info Deleted", Toast.LENGTH_SHORT).show();
        loadProfileData(); // Reload to show the cleared state
    }

    private void setEditable(boolean isEnabled) {
        etName.setEnabled(isEnabled);
        etEmail.setEnabled(isEnabled);
        etPhone.setEnabled(isEnabled);
    }
}
