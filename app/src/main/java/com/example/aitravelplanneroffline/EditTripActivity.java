package com.example.aitravelplanneroffline;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class EditTripActivity extends AppCompatActivity {

    public static final String EXTRA_TRIP_ACTUAL_INDEX = "trip_actual_index";
    public static final String EXTRA_TRIP_CONTENT = "trip_content";

    private EditText etEditTripContent;
    private int actualIndex = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_trip);

        etEditTripContent = findViewById(R.id.etEditTripContent);
        Button btnSave = findViewById(R.id.btnSaveEditedTrip);
        ImageButton btnCancel = findViewById(R.id.btnCancelEditTrip);

        actualIndex = getIntent().getIntExtra(EXTRA_TRIP_ACTUAL_INDEX, -1);
        String currentContent = getIntent().getStringExtra(EXTRA_TRIP_CONTENT);
        if (currentContent != null) {
            etEditTripContent.setText(currentContent);
        }

        btnSave.setOnClickListener(v -> {
            String updatedContent = etEditTripContent.getText().toString().trim();
            if (TextUtils.isEmpty(updatedContent)) {
                etEditTripContent.setError("Itinerary cannot be empty");
                return;
            }
            if (actualIndex < 0) {
                Toast.makeText(this, "Invalid trip selection", Toast.LENGTH_SHORT).show();
                return;
            }
            String updatedTitle = extractTripTitle(updatedContent);
            OfflineFirebaseManager.getInstance(this).updateTripAt(actualIndex, updatedTitle, updatedContent);
            setResult(RESULT_OK);
            Toast.makeText(this, "Trip updated & queued for Firebase sync", Toast.LENGTH_SHORT).show();
            finish();
        });

        btnCancel.setOnClickListener(v -> finish());
    }

    private String extractTripTitle(String planText) {
        String[] lines = planText.split("\\r?\\n");
        for (String line : lines) {
            String trimmed = line.trim();
            if (!TextUtils.isEmpty(trimmed)) {
                return trimmed;
            }
        }
        return "Saved Trip";
    }
}
