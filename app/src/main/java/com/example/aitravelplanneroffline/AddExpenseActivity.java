package com.example.aitravelplanneroffline;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class AddExpenseActivity extends AppCompatActivity {

    private EditText etExpenseTitle, etExpenseCategory, etExpenseAmount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_expense);

        ImageButton btnCancel = findViewById(R.id.btnCancelExpense);
        etExpenseTitle = findViewById(R.id.etExpenseTitle);
        etExpenseCategory = findViewById(R.id.etExpenseCategory);
        etExpenseAmount = findViewById(R.id.etExpenseAmount);
        Button btnSave = findViewById(R.id.btnSaveExpense);

        TextView chipTravel = findViewById(R.id.chipCatTravel);
        TextView chipFood = findViewById(R.id.chipCatFood);
        TextView chipOthers = findViewById(R.id.chipCatOthers);

        chipTravel.setOnClickListener(v -> etExpenseCategory.setText("Travel"));
        chipFood.setOnClickListener(v -> etExpenseCategory.setText("Food"));
        chipOthers.setOnClickListener(v -> etExpenseCategory.setText("Others"));

        btnCancel.setOnClickListener(v -> finish());

        btnSave.setOnClickListener(v -> {
            String title = etExpenseTitle.getText().toString().trim();
            String category = etExpenseCategory.getText().toString().trim();
            String amountStr = etExpenseAmount.getText().toString().trim();

            if (TextUtils.isEmpty(title)) {
                etExpenseTitle.setError("Enter title");
                return;
            }
            if (TextUtils.isEmpty(amountStr)) {
                etExpenseAmount.setError("Enter amount");
                return;
            }
            if (TextUtils.isEmpty(category)) {
                category = "Others";
            }

            double amount;
            try {
                amount = Double.parseDouble(amountStr);
                if (amount <= 0) {
                    etExpenseAmount.setError("Must be > 0");
                    return;
                }
            } catch (NumberFormatException e) {
                etExpenseAmount.setError("Invalid number");
                return;
            }

            OfflineFirebaseManager.getInstance(this).addExpense(title, category, amount);
            Toast.makeText(this, "Expense saved offline & synced to Firestore!", Toast.LENGTH_SHORT).show();
            finish();
        });
    }
}
