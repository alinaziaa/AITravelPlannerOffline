package com.example.aitravelplanneroffline;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class SavedPlacesActivity extends AppCompatActivity {

    private EditText etFilterSavedPlaces;
    private ListView lvSavedPlaces;
    private OfflineFirebaseManager firebaseManager;
    private final List<JSONObject> allPlaces = new ArrayList<>();
    private final List<JSONObject> visiblePlaces = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_saved_places);

        firebaseManager = OfflineFirebaseManager.getInstance(this);
        etFilterSavedPlaces = findViewById(R.id.etFilterSavedPlaces);
        lvSavedPlaces = findViewById(R.id.lvSavedPlaces);
        Button btnClear = findViewById(R.id.btnClearSavedPlaces);
        ImageButton btnBack = findViewById(R.id.btnBackFromSavedPlaces);

        etFilterSavedPlaces.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                updateList(s.toString().trim());
            }

            @Override
            public void afterTextChanged(Editable s) { }
        });

        lvSavedPlaces.setOnItemClickListener((parent, view, position, id) -> {
            if (position >= 0 && position < visiblePlaces.size()) {
                JSONObject place = visiblePlaces.get(position);
                Intent intent = new Intent(this, DestinationDetailsActivity.class);
                intent.putExtra(DestinationDetailsActivity.EXTRA_NAME, place.optString("name", "Paris"));
                intent.putExtra(DestinationDetailsActivity.EXTRA_REGION, place.optString("region", ""));
                intent.putExtra(DestinationDetailsActivity.EXTRA_BEST_TIME, place.optString("best_time", ""));
                intent.putExtra(DestinationDetailsActivity.EXTRA_HIGHLIGHTS, place.optString("highlights", ""));
                intent.putExtra(DestinationDetailsActivity.EXTRA_TIPS, place.optString("tips", ""));
                startActivity(intent);
            }
        });

        btnClear.setOnClickListener(v -> {
            firebaseManager.clearSavedPlaces();
            loadSavedPlaces();
            updateList(etFilterSavedPlaces.getText().toString().trim());
            Toast.makeText(this, "Saved places cleared", Toast.LENGTH_SHORT).show();
        });

        btnBack.setOnClickListener(v -> finish());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadSavedPlaces();
        updateList(etFilterSavedPlaces.getText().toString().trim());
    }

    private void loadSavedPlaces() {
        allPlaces.clear();
        JSONArray array = firebaseManager.getSavedPlaces();
        for (int i = array.length() - 1; i >= 0; i--) {
            JSONObject obj = array.optJSONObject(i);
            if (obj != null) allPlaces.add(obj);
        }
    }

    private void updateList(String query) {
        visiblePlaces.clear();
        List<String> displayList = new ArrayList<>();
        String lower = query.toLowerCase(Locale.getDefault());

        for (JSONObject place : allPlaces) {
            String name = place.optString("name", "Destination");
            String region = place.optString("region", "");
            String bestTime = place.optString("best_time", "");
            if (TextUtils.isEmpty(lower)
                    || name.toLowerCase(Locale.getDefault()).contains(lower)
                    || region.toLowerCase(Locale.getDefault()).contains(lower)) {
                visiblePlaces.add(place);
                displayList.add("📍 " + name + (TextUtils.isEmpty(region) ? "" : " • " + region)
                        + (TextUtils.isEmpty(bestTime) ? "" : " (" + bestTime + ")"));
            }
        }

        if (displayList.isEmpty()) {
            displayList.add("No saved places found offline.");
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<String>(
                this, android.R.layout.simple_list_item_1, displayList) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                View view = super.getView(position, convertView, parent);
                TextView tv = view.findViewById(android.R.id.text1);
                if (tv != null) tv.setTextColor(getColor(R.color.text_primary));
                return view;
            }
        };
        lvSavedPlaces.setAdapter(adapter);
    }
}
