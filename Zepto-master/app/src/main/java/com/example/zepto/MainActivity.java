package com.example.zepto;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.firebase.FirebaseApp;
import com.google.firebase.messaging.FirebaseMessaging;

public class MainActivity extends AppCompatActivity {

    private EditText phoneInput;
    private Button continueButton;

    public static final String PREFS_NAME = "ZeptoPrefs";
    public static final String KEY_PHONE_NUMBER = "phoneNumber";
    private static final int NOTIFICATION_PERMISSION_CODE = 101;
    private static final String TAG = "MainActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize Firebase
        FirebaseApp.initializeApp(this);

        phoneInput = findViewById(R.id.phoneInput);
        continueButton = findViewById(R.id.continueButton);

        // Check and request notification permission
        requestNotificationPermissionIfNeeded();

        continueButton.setOnClickListener(v -> {
            String phoneNumber = phoneInput.getText().toString().trim();
            if (phoneNumber.length() == 10) {
                savePhoneNumber(phoneNumber);
                startActivity(new Intent(MainActivity.this, ProductPage.class));
                finish();
            } else {
                Toast.makeText(MainActivity.this, "Please enter a valid 10-digit phone number", Toast.LENGTH_SHORT).show();
            }
        });

        // Fetch FCM token and subscribe to topic
        getAndSubscribeFcmToken();
    }

    private void savePhoneNumber(String phoneNumber) {
        SharedPreferences sharedPreferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString(KEY_PHONE_NUMBER, phoneNumber);
        editor.apply();
    }

    private void getAndSubscribeFcmToken() {
        FirebaseMessaging.getInstance().getToken().addOnCompleteListener(task -> {
            if (!task.isSuccessful()) {
                Log.w(TAG, "Fetching FCM registration token failed", task.getException());
                return;
            }
            String token = task.getResult();
            Log.d(TAG, "====================================================================");
            Log.d(TAG, "FCM Registration Token: " + token);
            Log.d(TAG, "====================================================================");

            // Subscribe device to topic "all_users"
            FirebaseMessaging.getInstance().subscribeToTopic("all_users")
                    .addOnCompleteListener(subTask -> {
                        if (subTask.isSuccessful()) {
                            Log.d(TAG, "Subscribed to topic: all_users");
                        } else {
                            Log.w(TAG, "Topic subscription failed", subTask.getException());
                        }
                    });
        });
    }

    private void requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.POST_NOTIFICATIONS},
                        NOTIFICATION_PERMISSION_CODE);
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == NOTIFICATION_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Notification permission granted", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Notification permission denied. You may not see notifications.", Toast.LENGTH_LONG).show();
            }
        }
    }
}
