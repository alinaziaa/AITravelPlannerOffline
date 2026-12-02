package com.example.aitravelplanneroffline;

import android.app.Activity;
import android.content.Intent;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class BottomNavHelper {

    public static void setup(final Activity activity, BottomNavigationView bottomNav, int selectedItemId) {
        if (bottomNav == null) return;
        bottomNav.setSelectedItemId(selectedItemId);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == selectedItemId) {
                return true;
            }
            Intent intent = null;
            if (id == R.id.nav_home) {
                intent = new Intent(activity, DashboardActivity.class);
            } else if (id == R.id.nav_trips) {
                intent = new Intent(activity, MyBookingsActivity.class);
            } else if (id == R.id.nav_map) {
                intent = new Intent(activity, MapViewActivity.class);
            } else if (id == R.id.nav_profile) {
                intent = new Intent(activity, ProfileActivity.class);
            }
            if (intent != null) {
                intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                activity.startActivity(intent);
                activity.overridePendingTransition(0, 0);
                return true;
            }
            return false;
        });
    }
}
