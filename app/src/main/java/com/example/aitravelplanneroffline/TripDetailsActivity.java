package com.example.aitravelplanneroffline;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class TripDetailsActivity extends AppCompatActivity {

    public static final String EXTRA_BOOKING_ID = "booking_id";
    public static final String EXTRA_TITLE = "booking_title";
    public static final String EXTRA_DATES = "booking_dates";
    public static final String EXTRA_STATUS = "booking_status";
    public static final String EXTRA_FLIGHT = "booking_flight";
    public static final String EXTRA_HOTEL = "booking_hotel";
    public static final String EXTRA_PRICE = "booking_price";
    public static final String EXTRA_DEST = "booking_dest";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_trip_details);

        ImageButton btnBack = findViewById(R.id.btnBackFromTripDetails);
        TextView tvTitle = findViewById(R.id.tvTripDetailTitle);
        TextView tvDates = findViewById(R.id.tvTripDetailDates);
        TextView tvFlight = findViewById(R.id.tvTripDetailFlightInfo);
        TextView tvHotel = findViewById(R.id.tvTripDetailHotelInfo);
        TextView tvPrice = findViewById(R.id.tvTripDetailPrice);
        Button btnManage = findViewById(R.id.btnManageBooking);

        String bookingId = getIntent().getStringExtra(EXTRA_BOOKING_ID);
        String title = safe(getIntent().getStringExtra(EXTRA_TITLE), "Paris Trip");
        String dates = safe(getIntent().getStringExtra(EXTRA_DATES), "16 Dec - 22 Dec 2025");
        String status = safe(getIntent().getStringExtra(EXTRA_STATUS), "Upcoming");
        String flight = safe(getIntent().getStringExtra(EXTRA_FLIGHT), "Air France • AF 218");
        String hotel = safe(getIntent().getStringExtra(EXTRA_HOTEL), "Paris Luxury Hotel");
        String price = safe(getIntent().getStringExtra(EXTRA_PRICE), "$1,290");
        String dest = safe(getIntent().getStringExtra(EXTRA_DEST), "Paris");

        tvTitle.setText(title);
        tvDates.setText(dates + "  •  " + status);
        tvFlight.setText("Flight: " + flight);
        tvHotel.setText("Hotel: " + hotel);
        tvPrice.setText("Total Package: " + price + " (Cached Offline)");

        btnBack.setOnClickListener(v -> finish());

        findViewById(R.id.cardDetailFlight).setOnClickListener(v -> {
            Intent intent = new Intent(this, FlightsActivity.class);
            intent.putExtra(FlightsActivity.EXTRA_DESTINATION, dest);
            startActivity(intent);
        });

        findViewById(R.id.cardDetailHotel).setOnClickListener(v -> {
            Intent intent = new Intent(this, HotelsActivity.class);
            intent.putExtra(HotelsActivity.EXTRA_CITY, dest);
            startActivity(intent);
        });

        findViewById(R.id.cardDetailActivities).setOnClickListener(v -> {
            Intent intent = new Intent(this, ItineraryResultActivity.class);
            intent.putExtra(ItineraryResultActivity.EXTRA_DESTINATION, dest);
            startActivity(intent);
        });

        btnManage.setOnClickListener(v -> {
            String[] actions = {"Open Expense Tracker", "Open Packing List", "Mark as Past Trip", "Cancel Booking"};
            new AlertDialog.Builder(this)
                    .setTitle("Manage " + title)
                    .setItems(actions, (dialog, which) -> {
                        if (which == 0) {
                            startActivity(new Intent(this, BudgetTrackerActivity.class));
                        } else if (which == 1) {
                            startActivity(new Intent(this, PackingListActivity.class));
                        } else if (which == 2 && !TextUtils.isEmpty(bookingId)) {
                            OfflineFirebaseManager.getInstance(this).updateBookingStatus(bookingId, "Past");
                            Toast.makeText(this, "Moved to Past trips", Toast.LENGTH_SHORT).show();
                            finish();
                        } else if (which == 3 && !TextUtils.isEmpty(bookingId)) {
                            OfflineFirebaseManager.getInstance(this).updateBookingStatus(bookingId, "Cancelled");
                            Toast.makeText(this, "Booking cancelled", Toast.LENGTH_SHORT).show();
                            finish();
                        }
                    })
                    .show();
        });
    }

    private String safe(String v, String fallback) {
        return TextUtils.isEmpty(v) ? fallback : v;
    }
}
