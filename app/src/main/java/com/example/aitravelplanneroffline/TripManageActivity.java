package com.example.aitravelplanneroffline;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

public class TripManageActivity extends AppCompatActivity {

    public static final String EXTRA_ACTUAL_INDEX = "actual_index";
    public static final String EXTRA_TITLE = "trip_title";
    public static final String EXTRA_CONTENT = "trip_content";
    public static final String EXTRA_ACTION = "selected_action";
    public static final String ACTION_LOAD = "load";
    public static final String ACTION_REFRESH = "refresh";

    private ActivityResultLauncher<Intent> childScreenLauncher;
    private int actualIndex = -1;
    private String tripTitle = "";
    private String tripContent = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_trip_manage);

        TextView tvTitle = findViewById(R.id.tvManageTripTitle);
        TextView tvPreview = findViewById(R.id.tvManageTripPreview);
        Button btnLoad = findViewById(R.id.btnLoadSelectedTrip);
        Button btnEdit = findViewById(R.id.btnOpenEditScreen);
        Button btnDelete = findViewById(R.id.btnOpenDeleteScreen);
        ImageButton btnBack = findViewById(R.id.btnBackFromManage);

        actualIndex = getIntent().getIntExtra(EXTRA_ACTUAL_INDEX, -1);
        tripTitle = getIntent().getStringExtra(EXTRA_TITLE);
        tripContent = getIntent().getStringExtra(EXTRA_CONTENT);

        if (tripTitle != null && !tripTitle.isEmpty()) {
            tvTitle.setText(tripTitle);
        }
        tvPreview.setText(tripContent != null ? tripContent : "");

        childScreenLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK) {
                        Intent data = new Intent();
                        data.putExtra(EXTRA_ACTION, ACTION_REFRESH);
                        setResult(RESULT_OK, data);
                        finish();
                    }
                }
        );

        btnLoad.setOnClickListener(v -> {
            Intent intent = new Intent(this, ItineraryResultActivity.class);
            intent.putExtra(ItineraryResultActivity.EXTRA_ITINERARY_TEXT, tripContent);
            Toast.makeText(this, "Opened: " + tripTitle, Toast.LENGTH_SHORT).show();
            startActivity(intent);
        });

        btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(this, EditTripActivity.class);
            intent.putExtra(EditTripActivity.EXTRA_TRIP_ACTUAL_INDEX, actualIndex);
            intent.putExtra(EditTripActivity.EXTRA_TRIP_CONTENT, tripContent);
            childScreenLauncher.launch(intent);
        });

        btnDelete.setOnClickListener(v -> {
            Intent intent = new Intent(this, DeleteTripActivity.class);
            intent.putExtra(DeleteTripActivity.EXTRA_TRIP_ACTUAL_INDEX, actualIndex);
            intent.putExtra(DeleteTripActivity.EXTRA_TRIP_TITLE, tripTitle);
            intent.putExtra(DeleteTripActivity.EXTRA_TRIP_CONTENT, tripContent);
            childScreenLauncher.launch(intent);
        });

        btnBack.setOnClickListener(v -> finish());
    }
}
