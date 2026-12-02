package com.example.aitravelplanneroffline;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import org.json.JSONObject;

import java.util.List;

public class MyBookingsActivity extends AppCompatActivity {

    private String currentTab = "Upcoming";
    private TextView tabUpcoming, tabPast, tabCancelled;
    private LinearLayout llBookingsList;
    private BottomNavigationView bottomNav;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_bookings);

        ImageButton btnBack = findViewById(R.id.btnBackFromBookings);
        tabUpcoming = findViewById(R.id.tabBookingUpcoming);
        tabPast = findViewById(R.id.tabBookingPast);
        tabCancelled = findViewById(R.id.tabBookingCancelled);
        llBookingsList = findViewById(R.id.llBookingsList);
        bottomNav = findViewById(R.id.bottomNavBookings);

        btnBack.setOnClickListener(v -> finish());
        tabUpcoming.setOnClickListener(v -> selectTab("Upcoming"));
        tabPast.setOnClickListener(v -> selectTab("Past"));
        tabCancelled.setOnClickListener(v -> selectTab("Cancelled"));
    }

    @Override
    protected void onResume() {
        super.onResume();
        BottomNavHelper.setup(this, bottomNav, R.id.nav_trips);
        renderBookings();
    }

    private void selectTab(String tab) {
        currentTab = tab;
        styleTab(tabUpcoming, "Upcoming".equals(tab));
        styleTab(tabPast, "Past".equals(tab));
        styleTab(tabCancelled, "Cancelled".equals(tab));
        renderBookings();
    }

    private void styleTab(TextView tv, boolean active) {
        tv.setBackgroundResource(active ? R.drawable.bg_chip_selected : R.drawable.bg_chip_unselected);
        tv.setTextColor(getColor(active ? R.color.travel_white : R.color.primary_blue));
    }

    private void renderBookings() {
        llBookingsList.removeAllViews();
        List<JSONObject> bookings = OfflineFirebaseManager.getInstance(this).getBookingsByStatus(currentTab);

        if (bookings.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText("No " + currentTab.toLowerCase() + " bookings found offline.");
            empty.setTextColor(getColor(R.color.text_secondary));
            empty.setPadding(12, 40, 12, 20);
            llBookingsList.addView(empty);
            return;
        }

        LayoutInflater inflater = LayoutInflater.from(this);
        for (JSONObject obj : bookings) {
            View card = inflater.inflate(R.layout.item_booking, llBookingsList, false);
            String id = obj.optString("id", "");
            String title = obj.optString("title", "Paris Trip");
            String dates = obj.optString("dateRange", "16 Dec - 22 Dec 2025");
            String price = obj.optString("price", "$1,290");
            String flightInfo = obj.optString("flightInfo", "Air France");
            String hotelInfo = obj.optString("hotelInfo", "Paris Luxury Hotel");
            String destination = obj.optString("destination", "Paris");

            ((TextView) card.findViewById(R.id.tvBookingTitle)).setText(title);
            ((TextView) card.findViewById(R.id.tvBookingDates)).setText(dates);
            ((TextView) card.findViewById(R.id.tvBookingPrice)).setText(price + " • " + currentTab);

            Button btnDetails = card.findViewById(R.id.btnBookingViewDetails);
            btnDetails.setOnClickListener(v -> {
                Intent intent = new Intent(this, TripDetailsActivity.class);
                intent.putExtra(TripDetailsActivity.EXTRA_BOOKING_ID, id);
                intent.putExtra(TripDetailsActivity.EXTRA_TITLE, title);
                intent.putExtra(TripDetailsActivity.EXTRA_DATES, dates);
                intent.putExtra(TripDetailsActivity.EXTRA_STATUS, currentTab);
                intent.putExtra(TripDetailsActivity.EXTRA_FLIGHT, flightInfo);
                intent.putExtra(TripDetailsActivity.EXTRA_HOTEL, hotelInfo);
                intent.putExtra(TripDetailsActivity.EXTRA_PRICE, price);
                intent.putExtra(TripDetailsActivity.EXTRA_DEST, destination);
                startActivity(intent);
            });

            llBookingsList.addView(card);
        }
    }
}
