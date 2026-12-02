package com.example.aitravelplanneroffline;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MapViewActivity extends AppCompatActivity {

    private OfflineDataCatalog.Destination selectedDestination;
    private BottomNavigationView bottomNav;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map_view);

        ImageButton btnBack = findViewById(R.id.btnBackFromMap);
        OfflineMapView mapView = findViewById(R.id.offlineMapView);
        TextView tvLandmark = findViewById(R.id.tvMapLandmark);
        TextView tvCityCountry = findViewById(R.id.tvMapCityCountry);
        Button btnViewDetails = findViewById(R.id.btnMapViewDetails);
        bottomNav = findViewById(R.id.bottomNavMap);

        selectedDestination = OfflineDataCatalog.getAllDestinations().get(0);
        tvLandmark.setText(selectedDestination.landmark);
        tvCityCountry.setText(selectedDestination.name + ", " + selectedDestination.country);

        mapView.setOnDestinationPinClickListener(dest -> {
            selectedDestination = dest;
            tvLandmark.setText(dest.landmark);
            tvCityCountry.setText(dest.name + ", " + dest.country);
        });

        btnBack.setOnClickListener(v -> finish());

        btnViewDetails.setOnClickListener(v -> {
            Intent intent = new Intent(this, DestinationDetailsActivity.class);
            intent.putExtra(DestinationDetailsActivity.EXTRA_NAME, selectedDestination.name);
            intent.putExtra(DestinationDetailsActivity.EXTRA_REGION, selectedDestination.country);
            intent.putExtra(DestinationDetailsActivity.EXTRA_BEST_TIME, selectedDestination.bestTime);
            intent.putExtra(DestinationDetailsActivity.EXTRA_HIGHLIGHTS, selectedDestination.description);
            intent.putExtra(DestinationDetailsActivity.EXTRA_TIPS, selectedDestination.tips);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        BottomNavHelper.setup(this, bottomNav, R.id.nav_map);
    }
}
