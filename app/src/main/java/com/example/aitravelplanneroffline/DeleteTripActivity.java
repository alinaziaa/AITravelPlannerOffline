package com.example.aitravelplanneroffline;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class DeleteTripActivity extends AppCompatActivity {

    public static final String EXTRA_TRIP_ACTUAL_INDEX = "trip_actual_index";
    public static final String EXTRA_TRIP_TITLE = "trip_title";
    public static final String EXTRA_TRIP_CONTENT = "trip_content";

    private int actualIndex = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_delete_trip);

        TextView tvPreview = findViewById(R.id.tvTripToDeletePreview);
        Button btnConfirm = findViewById(R.id.btnConfirmDeleteTrip);
        Button btnCancel = findViewById(R.id.btnCancelDeleteTrip);

        actualIndex = getIntent().getIntExtra(EXTRA_TRIP_ACTUAL_INDEX, -1);
        String tripTitle = getIntent().getStringExtra(EXTRA_TRIP_TITLE);
        String tripContent = getIntent().getStringExtra(EXTRA_TRIP_CONTENT);

        String preview = (tripTitle != null ? tripTitle + "\n\n" : "")
                + (tripContent != null ? tripContent : "");
        tvPreview.setText(preview);

        btnConfirm.setOnClickListener(v -> {
            if (actualIndex < 0) {
                Toast.makeText(this, "Invalid trip selection", Toast.LENGTH_SHORT).show();
                return;
            }
            OfflineFirebaseManager.getInstance(this).deleteTripAt(actualIndex);
            setResult(RESULT_OK);
            Toast.makeText(this, "Trip deleted from offline storage", Toast.LENGTH_SHORT).show();
            finish();
        });

        btnCancel.setOnClickListener(v -> finish());
    }
}
