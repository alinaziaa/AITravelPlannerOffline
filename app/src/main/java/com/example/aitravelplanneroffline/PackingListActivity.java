package com.example.aitravelplanneroffline;

import android.os.Bundle;
import android.text.TextUtils;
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
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class PackingListActivity extends AppCompatActivity {

    private TextView tvPackingSummary;
    private EditText etPackingItem;
    private ListView lvPackingItems;

    private OfflineFirebaseManager firebaseManager;
    private final List<String> itemNames = new ArrayList<>();
    private final List<Boolean> itemPacked = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_packing_list);

        firebaseManager = OfflineFirebaseManager.getInstance(this);

        tvPackingSummary = findViewById(R.id.tvPackingSummary);
        etPackingItem = findViewById(R.id.etPackingItem);
        Button btnAdd = findViewById(R.id.btnAddPackingItem);
        Button btnAiSuggest = findViewById(R.id.btnAiSuggestPacking);
        Button btnClear = findViewById(R.id.btnClearPacking);
        ImageButton btnBack = findViewById(R.id.btnBackFromPacking);
        lvPackingItems = findViewById(R.id.lvPackingItems);

        loadPackingItems();
        refreshList();

        btnAdd.setOnClickListener(v -> {
            String name = etPackingItem.getText().toString().trim();
            if (TextUtils.isEmpty(name)) {
                etPackingItem.setError("Enter an item");
                etPackingItem.requestFocus();
                return;
            }
            itemNames.add(name);
            itemPacked.add(false);
            savePackingItems();
            etPackingItem.setText("");
            refreshList();
        });

        btnAiSuggest.setOnClickListener(v -> {
            List<String> suggestions = OfflineAiAssistant.getAiPackingSuggestions(this, "Paris", 5);
            int added = 0;
            for (String s : suggestions) {
                if (!itemNames.contains(s)) {
                    itemNames.add(s);
                    itemPacked.add(false);
                    added++;
                }
            }
            savePackingItems();
            refreshList();
            Toast.makeText(this, "TFLite AI added " + added + " smart items offline!", Toast.LENGTH_SHORT).show();
        });

        lvPackingItems.setOnItemClickListener((parent, view, position, id) -> {
            if (position >= 0 && position < itemPacked.size()) {
                itemPacked.set(position, !itemPacked.get(position));
                savePackingItems();
                refreshList();
            }
        });

        btnClear.setOnClickListener(v -> {
            itemNames.clear();
            itemPacked.clear();
            savePackingItems();
            refreshList();
            Toast.makeText(this, "Packing list cleared", Toast.LENGTH_SHORT).show();
        });

        btnBack.setOnClickListener(v -> finish());
    }

    private void loadPackingItems() {
        itemNames.clear();
        itemPacked.clear();
        JSONArray array = firebaseManager.getPackingItems();
        for (int i = 0; i < array.length(); i++) {
            JSONObject obj = array.optJSONObject(i);
            if (obj != null) {
                itemNames.add(obj.optString("name", "Item"));
                itemPacked.add(obj.optBoolean("packed", false));
            }
        }
    }

    private void savePackingItems() {
        JSONArray array = new JSONArray();
        for (int i = 0; i < itemNames.size(); i++) {
            JSONObject obj = new JSONObject();
            try {
                obj.put("name", itemNames.get(i));
                obj.put("packed", itemPacked.get(i));
                array.put(obj);
            } catch (JSONException ignored) { }
        }
        firebaseManager.savePackingItems(array);
    }

    private void refreshList() {
        List<String> displayList = new ArrayList<>();
        int packedCount = 0;

        for (int i = 0; i < itemNames.size(); i++) {
            boolean isPacked = itemPacked.get(i);
            if (isPacked) packedCount++;
            displayList.add((isPacked ? "☑  " : "☐  ") + itemNames.get(i));
        }

        tvPackingSummary.setText(String.format(
                Locale.getDefault(),
                "Packed: %d / %d items  •  Synced Offline",
                packedCount,
                itemNames.size()
        ));

        if (displayList.isEmpty()) {
            displayList.add("No items yet. Tap '✨ AI Suggest' or add manually!");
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
        lvPackingItems.setAdapter(adapter);
    }
}
