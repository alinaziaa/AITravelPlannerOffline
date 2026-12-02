package com.example.aitravelplanneroffline;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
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
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class BudgetTrackerActivity extends AppCompatActivity {

    private static final String KEY_TOTAL_BUDGET = "total_budget";
    private static final String KEY_EXPENSES = "expenses_list";

    private EditText etTotalBudget;
    private TextView tvBudgetSummary, tvLegendTravel, tvLegendFood, tvLegendOthers;
    private ListView lvExpenses;
    private DonutChartView donutChartView;
    private SharedPreferences prefs;
    private OfflineFirebaseManager firebaseManager;

    private double lastTravel = 0, lastFood = 0, lastOthers = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_budget_tracker);

        prefs = getSharedPreferences(TravelPlannerApp.PREFS_NAME, MODE_PRIVATE);
        firebaseManager = OfflineFirebaseManager.getInstance(this);
        firebaseManager.seedDefaultExpensesIfEmpty();

        ImageButton btnBack = findViewById(R.id.btnBackFromBudget);
        Button btnAddExpense = findViewById(R.id.btnAddExpense);
        Button btnSaveBudget = findViewById(R.id.btnSaveBudget);
        Button btnClearExpenses = findViewById(R.id.btnClearExpenses);
        Button btnViewReport = findViewById(R.id.btnViewReport);
        etTotalBudget = findViewById(R.id.etTotalBudget);
        tvBudgetSummary = findViewById(R.id.tvBudgetSummary);
        tvLegendTravel = findViewById(R.id.tvLegendTravel);
        tvLegendFood = findViewById(R.id.tvLegendFood);
        tvLegendOthers = findViewById(R.id.tvLegendOthers);
        lvExpenses = findViewById(R.id.lvExpenses);
        donutChartView = findViewById(R.id.donutChartView);

        double savedBudget = getSavedBudget();
        if (savedBudget > 0) {
            etTotalBudget.setText(String.format(Locale.getDefault(), "%.0f", savedBudget));
        }

        btnBack.setOnClickListener(v -> finish());
        btnAddExpense.setOnClickListener(v ->
                startActivity(new Intent(this, AddExpenseActivity.class)));

        btnSaveBudget.setOnClickListener(v -> {
            String raw = etTotalBudget.getText().toString().trim();
            if (TextUtils.isEmpty(raw)) {
                etTotalBudget.setError("Enter budget");
                return;
            }
            try {
                double val = Double.parseDouble(raw);
                prefs.edit().putString(KEY_TOTAL_BUDGET, String.valueOf(val)).apply();
                refreshBudgetAndExpenses();
                Toast.makeText(this, "Budget saved offline", Toast.LENGTH_SHORT).show();
            } catch (NumberFormatException e) {
                etTotalBudget.setError("Invalid number");
            }
        });

        btnClearExpenses.setOnClickListener(v -> {
            prefs.edit().putString(KEY_EXPENSES, "[]").apply();
            refreshBudgetAndExpenses();
            Toast.makeText(this, "Expenses cleared", Toast.LENGTH_SHORT).show();
        });

        btnViewReport.setOnClickListener(v -> {
            double total = lastTravel + lastFood + lastOthers;
            String report = String.format(Locale.getDefault(),
                    "Travel: $%.0f\nFood: $%.0f\nOthers: $%.0f\n\nTotal Spent: $%.0f\n\n%s",
                    lastTravel, lastFood, lastOthers, total,
                    OfflineAiAssistant.getBudgetInsight(getSavedBudget(), lastTravel, lastFood, lastOthers));
            new AlertDialog.Builder(this)
                    .setTitle("Offline Expense Report")
                    .setMessage(report)
                    .setPositiveButton("OK", null)
                    .show();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshBudgetAndExpenses();
    }

    private double getSavedBudget() {
        try {
            return Double.parseDouble(prefs.getString(KEY_TOTAL_BUDGET, "1200"));
        } catch (NumberFormatException e) {
            return 1200.0;
        }
    }

    private void refreshBudgetAndExpenses() {
        double travel = 0, food = 0, others = 0;
        List<String> rows = new ArrayList<>();

        JSONArray array = firebaseManager.getExpenses();
        for (int i = array.length() - 1; i >= 0; i--) {
            JSONObject obj = array.optJSONObject(i);
            if (obj == null) continue;
            String title = obj.optString("title", "Expense");
            String cat = obj.optString("category", "Others");
            double amt = obj.optDouble("amount", 0);

            String lower = cat.toLowerCase(Locale.getDefault());
            if (lower.contains("travel") || lower.contains("flight") || lower.contains("hotel") || lower.contains("transport")) {
                travel += amt;
            } else if (lower.contains("food") || lower.contains("meal") || lower.contains("dinner")) {
                food += amt;
            } else {
                others += amt;
            }
            rows.add(String.format(Locale.getDefault(), "%s  •  %s  —  $%.0f", title, cat, amt));
        }

        lastTravel = travel;
        lastFood = food;
        lastOthers = others;

        donutChartView.setValues((float) travel, (float) food, (float) others);
        tvLegendTravel.setText(String.format(Locale.getDefault(), "● Travel        $%.0f", travel));
        tvLegendFood.setText(String.format(Locale.getDefault(), "● Food           $%.0f", food));
        tvLegendOthers.setText(String.format(Locale.getDefault(), "● Others        $%.0f", others));

        tvBudgetSummary.setText(OfflineAiAssistant.getBudgetInsight(getSavedBudget(), travel, food, others));

        if (rows.isEmpty()) {
            rows.add("No expenses recorded yet.");
        }
        ArrayAdapter<String> adapter = new ArrayAdapter<String>(this, android.R.layout.simple_list_item_1, rows) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                View view = super.getView(position, convertView, parent);
                TextView tv = view.findViewById(android.R.id.text1);
                if (tv != null) tv.setTextColor(getColor(R.color.text_primary));
                return view;
            }
        };
        lvExpenses.setAdapter(adapter);
    }
}
