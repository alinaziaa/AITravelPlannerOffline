package com.example.aitravelplanneroffline;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.List;

public class DashboardActivity extends AppCompatActivity {

    private TextView tvWelcomeUser, tvDashboardMode, tvDashboardAiTip;
    private BottomNavigationView bottomNav;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        tvWelcomeUser = findViewById(R.id.tvWelcomeUser);
        tvDashboardMode = findViewById(R.id.tvDashboardMode);
        tvDashboardAiTip = findViewById(R.id.tvDashboardAiTip);
        ImageButton btnNotifications = findViewById(R.id.btnDashboardNotifications);
        View cardSearch = findViewById(R.id.cardDashboardSearch);
        View cardBanner = findViewById(R.id.cardExploreWorldBanner);
        View cardAiTip = findViewById(R.id.cardAiSmartTip);
        View cardSavedTrips = findViewById(R.id.cardSavedTripsShortcut);
        TextView tvSeeAll = findViewById(R.id.tvSeeAllDestinations);
        LinearLayout llPopular = findViewById(R.id.llPopularDestinations);
        bottomNav = findViewById(R.id.bottomNav);

        btnNotifications.setOnClickListener(v ->
                startActivity(new Intent(this, NotificationsActivity.class)));

        cardSearch.setOnClickListener(v ->
                startActivity(new Intent(this, ExploreActivity.class)));

        cardBanner.setOnClickListener(v ->
                startActivity(new Intent(this, MainActivity.class)));

        cardAiTip.setOnClickListener(v -> {
            Intent intent = new Intent(this, MainActivity.class);
            intent.putExtra(DestinationDetailsActivity.EXTRA_PREFILL_DESTINATION, "Paris");
            startActivity(intent);
        });

        tvSeeAll.setOnClickListener(v ->
                startActivity(new Intent(this, ExploreActivity.class)));

        cardSavedTrips.setOnClickListener(v ->
                startActivity(new Intent(this, SavedTripsActivity.class)));

        findViewById(R.id.chipQuickAiPlanner).setOnClickListener(v ->
                startActivity(new Intent(this, MainActivity.class)));
        findViewById(R.id.chipQuickHotels).setOnClickListener(v ->
                startActivity(new Intent(this, HotelsActivity.class)));
        findViewById(R.id.chipQuickFlights).setOnClickListener(v ->
                startActivity(new Intent(this, FlightsActivity.class)));
        findViewById(R.id.chipQuickExpenses).setOnClickListener(v ->
                startActivity(new Intent(this, BudgetTrackerActivity.class)));
        findViewById(R.id.chipQuickJournal).setOnClickListener(v ->
                startActivity(new Intent(this, TravelJournalActivity.class)));
        findViewById(R.id.chipQuickPacking).setOnClickListener(v ->
                startActivity(new Intent(this, PackingListActivity.class)));

        populatePopularDestinations(llPopular);
    }

    @Override
    protected void onResume() {
        super.onResume();
        BottomNavHelper.setup(this, bottomNav, R.id.nav_home);
        OfflineFirebaseManager fm = OfflineFirebaseManager.getInstance(this);
        tvWelcomeUser.setText("Hello, " + fm.getUserName() + "!");
        tvDashboardMode.setText(fm.getFirebaseStatusLabel());
        tvDashboardAiTip.setText(OfflineAiAssistant.getDashboardAiTip(this, "Paris"));
    }

    private void populatePopularDestinations(LinearLayout container) {
        container.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);
        List<OfflineDataCatalog.Destination> list = OfflineDataCatalog.getAllDestinations();

        for (OfflineDataCatalog.Destination dest : list) {
            View card = inflater.inflate(R.layout.item_destination_card, container, false);
            TextView tvName = card.findViewById(R.id.tvCardName);
            TextView tvCountry = card.findViewById(R.id.tvCardCountry);
            tvName.setText(dest.name);
            tvCountry.setText(dest.country + " • ★ " + dest.rating);

            card.setOnClickListener(v -> {
                Intent intent = new Intent(this, DestinationDetailsActivity.class);
                intent.putExtra(DestinationDetailsActivity.EXTRA_NAME, dest.name);
                intent.putExtra(DestinationDetailsActivity.EXTRA_REGION, dest.country);
                intent.putExtra(DestinationDetailsActivity.EXTRA_BEST_TIME, dest.bestTime);
                intent.putExtra(DestinationDetailsActivity.EXTRA_HIGHLIGHTS, dest.description);
                intent.putExtra(DestinationDetailsActivity.EXTRA_TIPS, dest.tips);
                startActivity(intent);
            });
            container.addView(card);
        }
    }
}
