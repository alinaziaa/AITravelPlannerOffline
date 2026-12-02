package com.example.aitravelplanneroffline;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.SwitchCompat;

public class SettingsActivity extends AppCompatActivity {

    private EditText etDisplayName;
    private SwitchCompat swOfflineMode, swDarkTheme;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        prefs = getSharedPreferences(TravelPlannerApp.PREFS_NAME, MODE_PRIVATE);

        ImageButton btnBack = findViewById(R.id.btnBackFromSettings);
        etDisplayName = findViewById(R.id.etDisplayName);
        swOfflineMode = findViewById(R.id.swOfflineMode);
        swDarkTheme = findViewById(R.id.swDarkTheme);
        Button btnSave = findViewById(R.id.btnSaveSettings);
        Button btnLogout = findViewById(R.id.btnSettingsLogout);

        etDisplayName.setText(prefs.getString("user_name", ""));
        swOfflineMode.setChecked(prefs.getBoolean("offline_mode", true));
        swDarkTheme.setChecked(prefs.getBoolean(TravelPlannerApp.KEY_DARK_MODE, false));

        btnBack.setOnClickListener(v -> finish());

        findViewById(R.id.btnSettingNotifications).setOnClickListener(v ->
                startActivity(new Intent(this, NotificationsActivity.class)));

        findViewById(R.id.btnSettingLanguage).setOnClickListener(v ->
                startActivity(new Intent(this, LanguageActivity.class)));

        findViewById(R.id.btnSettingPrivacy).setOnClickListener(v ->
                new AlertDialog.Builder(this)
                        .setTitle("Privacy & Security")
                        .setMessage("All trips, expenses, and journal entries are stored privately on your device and synced securely to your Firebase account when online.")
                        .setPositiveButton("OK", null)
                        .show());

        findViewById(R.id.btnSettingHelpSupport).setOnClickListener(v ->
                startActivity(new Intent(this, HelpSupportActivity.class)));

        findViewById(R.id.btnSettingAboutUs).setOnClickListener(v ->
                startActivity(new Intent(this, AboutUsActivity.class)));

        findViewById(R.id.btnSettingShareApp).setOnClickListener(v ->
                startActivity(new Intent(this, ShareAppActivity.class)));

        btnSave.setOnClickListener(v -> {
            String displayName = etDisplayName.getText().toString().trim();
            boolean offlineMode = swOfflineMode.isChecked();
            boolean darkMode = swDarkTheme.isChecked();

            SharedPreferences.Editor editor = prefs.edit();
            if (!TextUtils.isEmpty(displayName)) {
                editor.putString("user_name", displayName);
            }
            editor.putBoolean("offline_mode", offlineMode);
            editor.putBoolean(TravelPlannerApp.KEY_DARK_MODE, darkMode);
            editor.commit();

            AppCompatDelegate.setDefaultNightMode(
                    darkMode ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO
            );
            Toast.makeText(this, "Settings saved locally", Toast.LENGTH_SHORT).show();
            finish();
        });

        btnLogout.setOnClickListener(v ->
                new AlertDialog.Builder(this)
                        .setTitle("Logout")
                        .setMessage("Are you sure you want to logout?")
                        .setNegativeButton("Cancel", null)
                        .setPositiveButton("Logout", (dialog, which) -> {
                            OfflineFirebaseManager.getInstance(this).logoutUser();
                            Intent intent = new Intent(this, LoginActivity.class);
                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(intent);
                        })
                        .show());
    }
}
