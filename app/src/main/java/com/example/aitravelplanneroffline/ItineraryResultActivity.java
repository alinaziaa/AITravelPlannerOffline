package com.example.aitravelplanneroffline;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class ItineraryResultActivity extends AppCompatActivity {

    public static final String EXTRA_ITINERARY_TEXT = "itinerary_text";
    public static final String EXTRA_DESTINATION = "itinerary_destination";
    public static final String EXTRA_DAYS = "itinerary_days";
    public static final String EXTRA_STYLE = "itinerary_style";

    private String currentPlan = "";
    private String destination = "Paris";
    private int days = 7;
    private String style = "Balanced";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_itinerary_result);

        ImageButton btnBack = findViewById(R.id.btnBackFromResult);
        TextView tvSubtitle = findViewById(R.id.tvItinerarySubtitle);
        TextView tvPlan = findViewById(R.id.tvGeneratedPlanText);
        LinearLayout llDayCards = findViewById(R.id.llDayCards);
        Button btnSave = findViewById(R.id.btnSaveFromResult);
        Button btnAddToTrip = findViewById(R.id.btnAddToTrip);

        currentPlan = getIntent().getStringExtra(EXTRA_ITINERARY_TEXT);
        String destExtra = getIntent().getStringExtra(EXTRA_DESTINATION);
        if (!TextUtils.isEmpty(destExtra)) destination = destExtra;
        days = getIntent().getIntExtra(EXTRA_DAYS, 7);
        String styleExtra = getIntent().getStringExtra(EXTRA_STYLE);
        if (!TextUtils.isEmpty(styleExtra)) style = styleExtra;

        if (TextUtils.isEmpty(currentPlan)) {
            currentPlan = SmartItineraryEngine.generateOfflinePlan(destination, days, style, 850);
        }

        tvSubtitle.setText("✨ Here's your plan for " + days + " days in " + destination);
        tvPlan.setText(currentPlan);

        OfflineDataCatalog.Destination destInfo = OfflineDataCatalog.findDestination(destination);
        String[] daySummaries = {
                "Day 1 - Arrival & City Tour",
                "Day 2 - " + destInfo.landmark,
                "Day 3 - Local Culture & Museums",
                "Day 4 - Scenic Exploration & Dining"
        };
        int showCount = Math.min(days, daySummaries.length);
        for (int i = 0; i < showCount; i++) {
            final int dayNum = i + 1;
            TextView card = new TextView(this);
            card.setText(daySummaries[i]);
            card.setTextColor(getColor(R.color.text_primary));
            card.setTextSize(14f);
            card.setPadding(34, 28, 34, 28);
            card.setBackgroundResource(R.drawable.bg_card_rounded);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.bottomMargin = 16;
            card.setLayoutParams(lp);
            card.setOnClickListener(v ->
                    Toast.makeText(this, "Viewing Day " + dayNum + " details below", Toast.LENGTH_SHORT).show());
            llDayCards.addView(card);
        }

        btnBack.setOnClickListener(v -> finish());

        btnSave.setOnClickListener(v -> {
            OfflineFirebaseManager.getInstance(this).saveTrip(
                    destination + " - " + days + "-Day " + style,
                    currentPlan, destination, days, style
            );
            Toast.makeText(this, "Itinerary saved offline & synced to Firestore!", Toast.LENGTH_SHORT).show();
        });

        btnAddToTrip.setOnClickListener(v -> {
            OfflineFirebaseManager fm = OfflineFirebaseManager.getInstance(this);
            fm.saveTrip(destination + " - " + days + "-Day " + style, currentPlan, destination, days, style);
            fm.addBooking(
                    destination + " Trip",
                    destination + ", " + destInfo.country,
                    "Upcoming • " + days + " Days",
                    "Upcoming",
                    "Airlines • " + destInfo.airportCode,
                    destination + " Luxury Hotel",
                    "$850",
                    true
            );
            Toast.makeText(this, "Added to My Bookings!", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, MyBookingsActivity.class));
        });
    }
}
