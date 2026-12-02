package com.example.aitravelplanneroffline;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class LanguageActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_language);

        ImageButton btnBack = findViewById(R.id.btnBackFromLanguage);
        RadioGroup rg = findViewById(R.id.rgLanguage);
        RadioButton rbEn = findViewById(R.id.rbLangEnglish);
        RadioButton rbUr = findViewById(R.id.rbLangUrdu);
        RadioButton rbFr = findViewById(R.id.rbLangFrench);
        RadioButton rbDe = findViewById(R.id.rbLangGerman);
        Button btnApply = findViewById(R.id.btnApplyLanguage);

        SharedPreferences prefs = getSharedPreferences(TravelPlannerApp.PREFS_NAME, MODE_PRIVATE);
        String current = prefs.getString(TravelPlannerApp.KEY_LANGUAGE, "en");
        if ("ur".equals(current)) rbUr.setChecked(true);
        else if ("fr".equals(current)) rbFr.setChecked(true);
        else if ("de".equals(current)) rbDe.setChecked(true);
        else rbEn.setChecked(true);

        btnBack.setOnClickListener(v -> finish());

        btnApply.setOnClickListener(v -> {
            int checkedId = rg.getCheckedRadioButtonId();
            String code = "en";
            if (checkedId == R.id.rbLangUrdu) code = "ur";
            else if (checkedId == R.id.rbLangFrench) code = "fr";
            else if (checkedId == R.id.rbLangGerman) code = "de";

            prefs.edit().putString(TravelPlannerApp.KEY_LANGUAGE, code).apply();
            ((TravelPlannerApp) getApplication()).applyLocale(code);

            Toast.makeText(this, "Language updated!", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(this, DashboardActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }
}
