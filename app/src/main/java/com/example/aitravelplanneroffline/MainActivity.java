package com.example.aitravelplanneroffline;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import java.util.LinkedHashSet;
import java.util.Set;

public class MainActivity extends AppCompatActivity {

    private EditText etDestination, etDays, etPlannerBudget, etStyle;
    private TextView tvModeStatus;
    private final Set<String> selectedPreferences = new LinkedHashSet<>();
    private String lastGeneratedPlan = "";
    private String lastDestination = "";
    private int lastDays = 7;
    private String lastStyle = "Balanced";
    private ActivityResultLauncher<Intent> savedTripsLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        ImageButton btnBack = findViewById(R.id.btnBackFromPlanner);
        tvModeStatus = findViewById(R.id.tvModeStatus);
        etDestination = findViewById(R.id.etDestination);
        etDays = findViewById(R.id.etDays);
        etPlannerBudget = findViewById(R.id.etPlannerBudget);
        etStyle = findViewById(R.id.etStyle);
        Button btnGeneratePlan = findViewById(R.id.btnGeneratePlan);
        Button btnSaveTrip = findViewById(R.id.btnSaveTrip);
        Button btnLoadSavedTrip = findViewById(R.id.btnLoadSavedTrip);
        Button btnClearTrip = findViewById(R.id.btnClearTrip);

        tvModeStatus.setText(OfflineFirebaseManager.getInstance(this).getFirebaseStatusLabel());
        btnBack.setOnClickListener(v -> finish());

        String prefillDest = getIntent().getStringExtra(DestinationDetailsActivity.EXTRA_PREFILL_DESTINATION);
        if (!TextUtils.isEmpty(prefillDest)) {
            etDestination.setText(prefillDest);
        }

        setupPreferenceChip(findViewById(R.id.chipPrefAdventure), "Adventure");
        setupPreferenceChip(findViewById(R.id.chipPrefRelaxation), "Relaxation");
        setupPreferenceChip(findViewById(R.id.chipPrefCulture), "Culture");
        setupPreferenceChip(findViewById(R.id.chipPrefBeach), "Beach");
        setupPreferenceChip(findViewById(R.id.chipPrefNature), "Nature");
        setupPreferenceChip(findViewById(R.id.chipPrefCityTour), "City Tour");

        savedTripsLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        String selected = result.getData().getStringExtra(SavedTripsActivity.EXTRA_SELECTED_ITINERARY);
                        if (!TextUtils.isEmpty(selected)) {
                            lastGeneratedPlan = selected;
                            Intent intent = new Intent(this, ItineraryResultActivity.class);
                            intent.putExtra(ItineraryResultActivity.EXTRA_ITINERARY_TEXT, selected);
                            startActivity(intent);
                        }
                    }
                }
        );

        btnGeneratePlan.setOnClickListener(v -> {
            String destination = etDestination.getText().toString().trim();
            if (TextUtils.isEmpty(destination)) {
                etDestination.setError("Enter a destination (e.g., Paris or Hunza)");
                etDestination.requestFocus();
                return;
            }

            int days = 7;
            String daysStr = etDays.getText().toString().trim();
            if (!TextUtils.isEmpty(daysStr)) {
                try {
                    days = Math.max(1, Math.min(30, Integer.parseInt(daysStr)));
                } catch (NumberFormatException ignored) { }
            }

            double budget = 850.0;
            String budgetStr = etPlannerBudget.getText().toString().trim();
            if (!TextUtils.isEmpty(budgetStr)) {
                try {
                    budget = Math.max(0, Double.parseDouble(budgetStr));
                } catch (NumberFormatException ignored) { }
            }

            TravelModelClassifier.PredictionResult aiPred =
                    OfflineAiAssistant.predictWithTflite(this, destination, days, (float) budget);

            String customStyle = etStyle.getText().toString().trim();
            String chipJoined = TextUtils.join(", ", selectedPreferences);
            String chosenStyle = !TextUtils.isEmpty(customStyle)
                    ? customStyle
                    : (!TextUtils.isEmpty(chipJoined) ? chipJoined + " (" + aiPred.style + ")" : aiPred.style);

            if (TextUtils.isEmpty(customStyle)) {
                etStyle.setText(chosenStyle);
            }
            tvModeStatus.setText("TFLite AI: " + aiPred.formattedSummary());

            lastDestination = destination;
            lastDays = days;
            lastStyle = chosenStyle;
            lastGeneratedPlan = SmartItineraryEngine.generateOfflinePlan(destination, days, chosenStyle, budget);

            Intent intent = new Intent(this, ItineraryResultActivity.class);
            intent.putExtra(ItineraryResultActivity.EXTRA_ITINERARY_TEXT, lastGeneratedPlan);
            intent.putExtra(ItineraryResultActivity.EXTRA_DESTINATION, destination);
            intent.putExtra(ItineraryResultActivity.EXTRA_DAYS, days);
            intent.putExtra(ItineraryResultActivity.EXTRA_STYLE, chosenStyle);
            startActivity(intent);
        });

        btnSaveTrip.setOnClickListener(v -> {
            if (TextUtils.isEmpty(lastGeneratedPlan)) {
                Toast.makeText(this, "Generate a plan first!", Toast.LENGTH_SHORT).show();
                return;
            }
            OfflineFirebaseManager.getInstance(this).saveTrip(
                    lastDestination + " - " + lastDays + "-Day " + lastStyle,
                    lastGeneratedPlan, lastDestination, lastDays, lastStyle
            );
            Toast.makeText(this, "Saved offline & queued for Firebase sync", Toast.LENGTH_SHORT).show();
        });

        btnLoadSavedTrip.setOnClickListener(v ->
                savedTripsLauncher.launch(new Intent(this, SavedTripsActivity.class)));

        btnClearTrip.setOnClickListener(v -> {
            etDestination.setText("");
            etDays.setText("");
            etPlannerBudget.setText("");
            etStyle.setText("");
            selectedPreferences.clear();
            lastGeneratedPlan = "";
            Toast.makeText(this, "Cleared", Toast.LENGTH_SHORT).show();
        });
    }

    private void setupPreferenceChip(TextView chip, String label) {
        chip.setOnClickListener(v -> {
            if (selectedPreferences.contains(label)) {
                selectedPreferences.remove(label);
                chip.setBackgroundResource(R.drawable.bg_chip_unselected);
                chip.setTextColor(getColor(R.color.primary_blue));
            } else {
                selectedPreferences.add(label);
                chip.setBackgroundResource(R.drawable.bg_chip_selected);
                chip.setTextColor(getColor(R.color.travel_white));
            }
        });
    }
}
