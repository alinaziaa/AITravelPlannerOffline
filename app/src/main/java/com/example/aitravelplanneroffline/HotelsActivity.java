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

public class HotelsActivity extends AppCompatActivity {

    public static final String EXTRA_CITY = "hotel_city";

    private String city = "Paris";
    private String selectedCategory = "All";
    private LinearLayout llHotelsList;
    private TextView tabAll, tabTopRated, tabBudget, tabLuxury;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hotels);

        String extraCity = getIntent().getStringExtra(EXTRA_CITY);
        if (!TextUtils.isEmpty(extraCity)) city = extraCity;

        ImageButton btnBack = findViewById(R.id.btnBackFromHotels);
        TextView tvHeader = findViewById(R.id.tvHotelsHeader);
        llHotelsList = findViewById(R.id.llHotelsList);
        tabAll = findViewById(R.id.tabHotelAll);
        tabTopRated = findViewById(R.id.tabHotelTopRated);
        tabBudget = findViewById(R.id.tabHotelBudget);
        tabLuxury = findViewById(R.id.tabHotelLuxury);

        tvHeader.setText("Hotels in " + city);
        btnBack.setOnClickListener(v -> finish());

        tabAll.setOnClickListener(v -> selectTab("All"));
        tabTopRated.setOnClickListener(v -> selectTab("Top Rated"));
        tabBudget.setOnClickListener(v -> selectTab("Budget"));
        tabLuxury.setOnClickListener(v -> selectTab("Luxury"));

        renderHotels();
    }

    private void selectTab(String category) {
        selectedCategory = category;
        styleTab(tabAll, "All".equals(category));
        styleTab(tabTopRated, "Top Rated".equals(category));
        styleTab(tabBudget, "Budget".equals(category));
        styleTab(tabLuxury, "Luxury".equals(category));
        renderHotels();
    }

    private void styleTab(TextView tv, boolean active) {
        tv.setBackgroundResource(active ? R.drawable.bg_chip_selected : R.drawable.bg_chip_unselected);
        tv.setTextColor(getColor(active ? R.color.travel_white : R.color.primary_blue));
    }

    private void renderHotels() {
        llHotelsList.removeAllViews();
        List<OfflineDataCatalog.Hotel> hotels = OfflineDataCatalog.getHotelsForCity(city);
        LayoutInflater inflater = LayoutInflater.from(this);

        for (OfflineDataCatalog.Hotel h : hotels) {
            if (!"All".equals(selectedCategory) && !h.category.equalsIgnoreCase(selectedCategory)) {
                continue;
            }
            View card = inflater.inflate(R.layout.item_hotel, llHotelsList, false);
            ((TextView) card.findViewById(R.id.tvHotelName)).setText(h.name);
            ((TextView) card.findViewById(R.id.tvHotelRating)).setText("★ " + h.rating + " " + h.reviews + " • " + h.category);
            ((TextView) card.findViewById(R.id.tvHotelAmenities)).setText(h.amenities);
            ((TextView) card.findViewById(R.id.tvHotelPrice)).setText("$" + h.pricePerNight + " / night");

            Button btnBook = card.findViewById(R.id.btnBookHotel);
            btnBook.setOnClickListener(v -> {
                OfflineFirebaseManager.getInstance(this).addBooking(
                        city + " Hotel Stay",
                        city,
                        "16 Dec - 22 Dec 2025",
                        "Upcoming",
                        "Self Transfer",
                        h.name,
                        "$" + (h.pricePerNight * 3),
                        true
                );
                Toast.makeText(this, h.name + " booked offline!", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(this, ThankYouActivity.class));
            });

            llHotelsList.addView(card);
        }
    }
}
