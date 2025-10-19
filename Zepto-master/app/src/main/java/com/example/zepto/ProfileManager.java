package com.example.zepto;

import android.content.Context;
import android.content.SharedPreferences;

public class ProfileManager {
    private static final String PREFS_NAME = "zepto_prefs";
    private static final String KEY_NAME = "user_name";
    private static final String KEY_NUMBER = "user_number"; // optional alternate number
    private static final String KEY_LOGIN_NUMBER = "LOGIN_NUMBER"; // login phone (kept)

    private static ProfileManager instance;
    private SharedPreferences prefs;

    private ProfileManager(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static synchronized ProfileManager getInstance(Context context) {
        if (instance == null) {
            instance = new ProfileManager(context);
        }
        return instance;
    }

    // Name
    public void setName(String name) {
        prefs.edit().putString(KEY_NAME, name).apply();
    }

    public String getName() {
        return prefs.getString(KEY_NAME, "");
    }

    public void deleteName() {
        prefs.edit().remove(KEY_NAME).apply();
    }

    // Optional editable number (not the LOGIN_NUMBER)
    public void setNumber(String number) {
        prefs.edit().putString(KEY_NUMBER, number).apply();
    }

    public String getNumber() {
        return prefs.getString(KEY_NUMBER, "");
    }

    public void deleteNumber() {
        prefs.edit().remove(KEY_NUMBER).apply();
    }

    // Login number (assumed set at login)
    public String getLoginNumber() {
        return prefs.getString(KEY_LOGIN_NUMBER, "");
    }

    public void setLoginNumber(String loginNumber) {
        prefs.edit().putString(KEY_LOGIN_NUMBER, loginNumber).apply();
    }
}
