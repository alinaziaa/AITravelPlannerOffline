package com.example.aitravelplanneroffline;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    private static final int FLOW_VERSION = 2;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        SharedPreferences prefs = getSharedPreferences(TravelPlannerApp.PREFS_NAME, MODE_PRIVATE);
        // Reset legacy v1 flags once so the user experiences the full 30-screen flow properly
        if (prefs.getInt("flow_version", 1) < FLOW_VERSION) {
            prefs.edit()
                    .putInt("flow_version", FLOW_VERSION)
                    .putBoolean("onboarding_done", false)
                    .putBoolean("is_logged_in", false)
                    .apply();
        }

        Button btnGetStarted = findViewById(R.id.btnSplashGetStarted);
        btnGetStarted.setOnClickListener(v -> navigateNext());
    }

    private void navigateNext() {
        SharedPreferences prefs = getSharedPreferences(TravelPlannerApp.PREFS_NAME, MODE_PRIVATE);
        boolean onboardingDone = prefs.getBoolean("onboarding_done", false);
        boolean loggedIn = prefs.getBoolean("is_logged_in", false);

        Intent intent;
        if (!onboardingDone) {
            intent = new Intent(this, OnboardingActivity.class);
        } else if (!loggedIn) {
            intent = new Intent(this, LoginActivity.class);
        } else {
            intent = new Intent(this, DashboardActivity.class);
        }
        startActivity(intent);
        finish();
    }
}
