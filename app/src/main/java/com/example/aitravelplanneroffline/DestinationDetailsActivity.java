package com.example.aitravelplanneroffline;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class DestinationDetailsActivity extends AppCompatActivity {

    public static final String EXTRA_NAME = "dest_name";
    public static final String EXTRA_REGION = "dest_region";
    public static final String EXTRA_HIGHLIGHTS = "dest_highlights";
    public static final String EXTRA_BEST_TIME = "dest_best_time";
    public static final String EXTRA_TIPS = "dest_tips";
    public static final String EXTRA_PREFILL_DESTINATION = "prefill_destination";

    private String name, region, highlights, bestTime, tips;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_destination_details);

        ImageButton btnBack = findViewById(R.id.btnBackFromDetails);
        TextView tvName = findViewById(R.id.tvDetailName);
        TextView tvRegion = findViewById(R.id.tvDetailRegion);
        TextView tvHighlights = findViewById(R.id.tvDetailHighlights);
        TextView tvBestTime = findViewById(R.id.tvDetailBestTime);
        TextView tvTips = findViewById(R.id.tvDetailTips);
        Button btnHotels = findViewById(R.id.btnViewHotelsFromPlace);
        Button btnFlights = findViewById(R.id.btnViewFlightsFromPlace);
        Button btnSave = findViewById(R.id.btnSavePlaceOffline);
        Button btnAddToTrip = findViewById(R.id.btnPlanThisDestination);

        name = safe(getIntent().getStringExtra(EXTRA_NAME), "Paris");
        OfflineDataCatalog.Destination d = OfflineDataCatalog.findDestination(name);
        region = safe(getIntent().getStringExtra(EXTRA_REGION), d.country);
        highlights = safe(getIntent().getStringExtra(EXTRA_HIGHLIGHTS), d.description);
        bestTime = safe(getIntent().getStringExtra(EXTRA_BEST_TIME), d.bestTime);
        tips = safe(getIntent().getStringExtra(EXTRA_TIPS), d.tips);

        tvName.setText(name + " — " + d.landmark);
        tvRegion.setText("★ " + d.rating + " " + d.reviews + "  •  " + region);
        tvHighlights.setText(highlights);
        tvBestTime.setText("Best Time: " + bestTime);
        tvTips.setText("AI Tip: " + tips);

        btnBack.setOnClickListener(v -> finish());

        btnHotels.setOnClickListener(v -> {
            Intent intent = new Intent(this, HotelsActivity.class);
            intent.putExtra(HotelsActivity.EXTRA_CITY, name);
            startActivity(intent);
        });

        btnFlights.setOnClickListener(v -> {
            Intent intent = new Intent(this, FlightsActivity.class);
            intent.putExtra(FlightsActivity.EXTRA_DESTINATION, name);
            startActivity(intent);
        });

        btnSave.setOnClickListener(v -> {
            OfflineFirebaseManager.getInstance(this).savePlace(name, region, bestTime, highlights, tips);
            Toast.makeText(this, name + " saved offline & synced!", Toast.LENGTH_SHORT).show();
        });

        btnAddToTrip.setOnClickListener(v -> {
            Intent intent = new Intent(this, MainActivity.class);
            intent.putExtra(EXTRA_PREFILL_DESTINATION, name);
            startActivity(intent);
        });
    }

    private String safe(String val, String fallback) {
        return TextUtils.isEmpty(val) ? fallback : val;
    }
}
