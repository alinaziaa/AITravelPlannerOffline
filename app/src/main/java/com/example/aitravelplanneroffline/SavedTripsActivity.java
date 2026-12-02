package com.example.aitravelplanneroffline;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.ImageButton;
import android.widget.ListView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class SavedTripsActivity extends AppCompatActivity {

    public static final String EXTRA_SELECTED_ITINERARY = "selected_itinerary";

    private ListView lvSavedTrips;
    private final List<String> titles = new ArrayList<>();
    private final List<String> contents = new ArrayList<>();
    private final List<Integer> actualIndices = new ArrayList<>();
    private ArrayAdapter<String> adapter;
    private ActivityResultLauncher<Intent> manageTripLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_saved_trips);

        lvSavedTrips = findViewById(R.id.lvSavedTrips);
        ImageButton btnBack = findViewById(R.id.btnBackToPlanner);

        adapter = new ArrayAdapter<>(this, R.layout.item_saved_trip, titles);
        lvSavedTrips.setAdapter(adapter);

        manageTripLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        String action = result.getData().getStringExtra(TripManageActivity.EXTRA_ACTION);
                        if (TripManageActivity.ACTION_LOAD.equals(action)) {
                            String selectedContent = result.getData().getStringExtra(TripManageActivity.EXTRA_CONTENT);
                            Intent out = new Intent();
                            out.putExtra(EXTRA_SELECTED_ITINERARY, selectedContent);
                            setResult(RESULT_OK, out);
                            finish();
                        } else if (TripManageActivity.ACTION_REFRESH.equals(action)) {
                            loadTripsFromStorage();
                        }
                    }
                }
        );

        loadTripsFromStorage();

        lvSavedTrips.setOnItemClickListener((parent, view, position, id) -> {
            if (position >= 0 && position < contents.size()) {
                Intent intent = new Intent(this, TripManageActivity.class);
                intent.putExtra(TripManageActivity.EXTRA_ACTUAL_INDEX, actualIndices.get(position));
                intent.putExtra(TripManageActivity.EXTRA_TITLE, titles.get(position));
                intent.putExtra(TripManageActivity.EXTRA_CONTENT, contents.get(position));
                manageTripLauncher.launch(intent);
            }
        });

        btnBack.setOnClickListener(v -> finish());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadTripsFromStorage();
    }

    private void loadTripsFromStorage() {
        titles.clear();
        contents.clear();
        actualIndices.clear();

        JSONArray tripsArray = OfflineFirebaseManager.getInstance(this).getSavedTrips();
        for (int i = tripsArray.length() - 1; i >= 0; i--) {
            JSONObject item = tripsArray.optJSONObject(i);
            if (item != null) {
                String title = item.optString("title", "Saved Trip");
                String content = item.optString("content", "");
                if (!TextUtils.isEmpty(content)) {
                    titles.add(title);
                    contents.add(content);
                    actualIndices.add(i);
                }
            }
        }

        if (titles.isEmpty()) {
            titles.add("No saved trips found yet. Generate an AI trip first!");
            lvSavedTrips.setEnabled(false);
        } else {
            lvSavedTrips.setEnabled(true);
        }
        adapter.notifyDataSetChanged();
    }
}
