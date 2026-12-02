package com.example.aitravelplanneroffline;

import android.app.Application;
import android.content.SharedPreferences;
import android.content.res.Configuration;

import androidx.appcompat.app.AppCompatDelegate;

import java.util.Locale;

public class TravelPlannerApp extends Application {

    public static final String PREFS_NAME = "TravelPlannerPrefs";
    public static final String KEY_DARK_MODE = "dark_mode_enabled";
    public static final String KEY_LANGUAGE = "app_language_code";

    @Override
    public void onCreate() {
        super.onCreate();

        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        boolean darkMode = prefs.getBoolean(KEY_DARK_MODE, false);
        AppCompatDelegate.setDefaultNightMode(
                darkMode ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO
        );

        String lang = prefs.getString(KEY_LANGUAGE, "en");
        applyLocale(lang);

        // Initialize Firestore with unlimited offline persistence + hybrid offline cache
        OfflineFirebaseManager.getInstance(this).init();
    }

    public void applyLocale(String langCode) {
        Locale locale = new Locale(langCode);
        Locale.setDefault(locale);
        Configuration config = new Configuration(getResources().getConfiguration());
        config.setLocale(locale);
        getResources().updateConfiguration(config, getResources().getDisplayMetrics());
    }
}
