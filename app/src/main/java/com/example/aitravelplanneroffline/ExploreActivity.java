package com.example.aitravelplanneroffline;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ExploreActivity extends AppCompatActivity {

    private EditText etSearchDestination;
    private ListView lvDestinations;
    private LinearLayout llPopularChips, llRecentSearches;
    private OfflineFirebaseManager firebaseManager;

    private final List<OfflineDataCatalog.Destination> allDestinations = new ArrayList<>();
    private final List<OfflineDataCatalog.Destination> filtered = new ArrayList<>();

    private final String[] popularChips = {"Paris", "Dubai", "Tokyo", "London", "New York", "Bali", "Hunza", "Turkey"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_explore);

        firebaseManager = OfflineFirebaseManager.getInstance(this);
        etSearchDestination = findViewById(R.id.etSearchDestination);
        lvDestinations = findViewById(R.id.lvDestinations);
        llPopularChips = findViewById(R.id.llPopularSearchChips);
        llRecentSearches = findViewById(R.id.llRecentSearches);
        ImageButton btnBack = findViewById(R.id.btnBackFromExplore);
        TextView tvClearRecent = findViewById(R.id.tvClearRecentSearches);

        allDestinations.addAll(OfflineDataCatalog.getAllDestinations());
        buildPopularChips();
        renderRecentSearches();
        updateList("");

        btnBack.setOnClickListener(v -> finish());

        tvClearRecent.setOnClickListener(v -> {
            firebaseManager.clearRecentSearches();
            renderRecentSearches();
        });

        etSearchDestination.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                updateList(s.toString().trim());
            }

            @Override
            public void afterTextChanged(Editable s) { }
        });

        lvDestinations.setOnItemClickListener((parent, view, position, id) -> {
            if (position >= 0 && position < filtered.size()) {
                OfflineDataCatalog.Destination item = filtered.get(position);
                firebaseManager.addRecentSearch(item.name);
                renderRecentSearches();
                openDetails(item);
            }
        });
    }

    private void buildPopularChips() {
        llPopularChips.removeAllViews();
        float density = getResources().getDisplayMetrics().density;
        for (String city : popularChips) {
            TextView chip = new TextView(this);
            chip.setText(city);
            chip.setTextColor(getColor(R.color.primary_blue));
            chip.setTextSize(13f);
            chip.setBackgroundResource(R.drawable.bg_chip_unselected);
            int padH = (int) (14 * density);
            int padV = (int) (8 * density);
            chip.setPadding(padH, padV, padH, padV);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.setMarginEnd((int) (8 * density));
            chip.setLayoutParams(lp);
            chip.setOnClickListener(v -> {
                etSearchDestination.setText(city);
                firebaseManager.addRecentSearch(city);
                renderRecentSearches();
            });
            llPopularChips.addView(chip);
        }
    }

    private void renderRecentSearches() {
        llRecentSearches.removeAllViews();
        List<String> recent = firebaseManager.getRecentSearches();
        if (recent.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText("No recent searches.");
            empty.setTextColor(getColor(R.color.text_secondary));
            empty.setTextSize(13f);
            llRecentSearches.addView(empty);
            return;
        }
        int limit = Math.min(3, recent.size());
        for (int i = 0; i < limit; i++) {
            String term = recent.get(i);
            TextView row = new TextView(this);
            row.setText("📍  " + term);
            row.setTextColor(getColor(R.color.text_primary));
            row.setTextSize(14f);
            row.setPadding(12, 18, 12, 18);
            row.setBackgroundResource(R.drawable.bg_card_rounded);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.bottomMargin = 10;
            row.setLayoutParams(lp);
            row.setOnClickListener(v -> etSearchDestination.setText(term));
            llRecentSearches.addView(row);
        }
    }

    private void updateList(String query) {
        filtered.clear();
        List<String> labels = new ArrayList<>();
        String lower = query.toLowerCase(Locale.getDefault());

        for (OfflineDataCatalog.Destination d : allDestinations) {
            if (TextUtils.isEmpty(lower)
                    || d.name.toLowerCase(Locale.getDefault()).contains(lower)
                    || d.country.toLowerCase(Locale.getDefault()).contains(lower)
                    || d.landmark.toLowerCase(Locale.getDefault()).contains(lower)) {
                filtered.add(d);
                labels.add(d.name + "  •  " + d.country + "  (★ " + d.rating + ")");
            }
        }

        if (!TextUtils.isEmpty(query) && filtered.isEmpty()) {
            OfflineDataCatalog.Destination custom = new OfflineDataCatalog.Destination(
                    query, "Custom Destination", "4.7", "(Offline AI)", "All Season",
                    query + " Highlights",
                    "Explore " + query + " with offline AI itinerary, budget tracker, and packing list.",
                    "Save offline notes and generate an AI itinerary.",
                    0xFF2F6BFF, 0.5f, 0.5f, "INT", false
            );
            filtered.add(custom);
            labels.add("Explore \"" + query + "\" with Offline AI");
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<String>(
                this, android.R.layout.simple_list_item_1, labels) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                View view = super.getView(position, convertView, parent);
                TextView tv = view.findViewById(android.R.id.text1);
                if (tv != null) tv.setTextColor(getColor(R.color.text_primary));
                return view;
            }
        };
        lvDestinations.setAdapter(adapter);
    }

    private void openDetails(OfflineDataCatalog.Destination item) {
        Intent intent = new Intent(this, DestinationDetailsActivity.class);
        intent.putExtra(DestinationDetailsActivity.EXTRA_NAME, item.name);
        intent.putExtra(DestinationDetailsActivity.EXTRA_REGION, item.country);
        intent.putExtra(DestinationDetailsActivity.EXTRA_BEST_TIME, item.bestTime);
        intent.putExtra(DestinationDetailsActivity.EXTRA_HIGHLIGHTS, item.description);
        intent.putExtra(DestinationDetailsActivity.EXTRA_TIPS, item.tips);
        startActivity(intent);
    }
}
