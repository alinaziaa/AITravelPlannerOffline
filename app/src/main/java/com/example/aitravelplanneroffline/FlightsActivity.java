package com.example.aitravelplanneroffline;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

public class FlightsActivity extends AppCompatActivity {

    public static final String EXTRA_DESTINATION = "flight_destination";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_flights);

        String dest = getIntent().getStringExtra(EXTRA_DESTINATION);
        if (TextUtils.isEmpty(dest)) dest = "Paris";

        OfflineDataCatalog.Destination destInfo = OfflineDataCatalog.findDestination(dest);

        ImageButton btnBack = findViewById(R.id.btnBackFromFlights);
        TextView tvRouteHeader = findViewById(R.id.tvFlightRouteHeader);
        TextView tvDateSub = findViewById(R.id.tvFlightDateSub);
        LinearLayout llList = findViewById(R.id.llFlightsList);

        tvRouteHeader.setText("LHR → " + destInfo.airportCode + " (" + destInfo.name + ")");
        tvDateSub.setText("Tue, 16 Dec 2025  •  Cached Offline Fares");

        btnBack.setOnClickListener(v -> finish());

        List<OfflineDataCatalog.Flight> flights = OfflineDataCatalog.getFlightsForDestination(dest);
        LayoutInflater inflater = LayoutInflater.from(this);

        for (OfflineDataCatalog.Flight f : flights) {
            View card = inflater.inflate(R.layout.item_flight, llList, false);
            ((TextView) card.findViewById(R.id.tvFlightAirline)).setText(f.airline + "  •  " + f.route);
            ((TextView) card.findViewById(R.id.tvFlightMeta)).setText(f.duration + " • " + f.stops + " • " + f.dateLabel);
            ((TextView) card.findViewById(R.id.tvFlightPrice)).setText("$" + f.price);

            Button btnBook = card.findViewById(R.id.btnBookFlightItem);
            btnBook.setOnClickListener(v -> {
                OfflineFirebaseManager.getInstance(this).addBooking(
                        destInfo.name + " Flight",
                        destInfo.name + ", " + destInfo.country,
                        f.dateLabel,
                        "Upcoming",
                        f.airline + " (" + f.route + ")",
                        destInfo.name + " Luxury Hotel",
                        "$" + f.price,
                        true
                );
                Toast.makeText(this, "Flight booked with " + f.airline + "!", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(this, ThankYouActivity.class));
            });

            llList.addView(card);
        }
    }
}
