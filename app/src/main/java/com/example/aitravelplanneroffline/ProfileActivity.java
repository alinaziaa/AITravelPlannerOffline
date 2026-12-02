package com.example.aitravelplanneroffline;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

public class ProfileActivity extends AppCompatActivity {

    private static final String KEY_PROFILE_PHOTO_PATH = "profile_photo_path";

    private ImageView ivProfilePhoto;
    private TextView tvProfileName, tvProfileEmail, tvProfileMode;
    private SharedPreferences prefs;
    private BottomNavigationView bottomNav;

    private final ActivityResultLauncher<String> pickImageLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    saveImageLocally(uri);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        prefs = getSharedPreferences(TravelPlannerApp.PREFS_NAME, MODE_PRIVATE);

        ivProfilePhoto = findViewById(R.id.ivProfilePhoto);
        tvProfileName = findViewById(R.id.tvProfileName);
        tvProfileEmail = findViewById(R.id.tvProfileEmail);
        tvProfileMode = findViewById(R.id.tvProfileMode);
        bottomNav = findViewById(R.id.bottomNavProfile);

        Button btnChoosePhoto = findViewById(R.id.btnChoosePhoto);
        Button btnSavedPlaces = findViewById(R.id.btnOpenSavedPlaces);
        Button btnJournal = findViewById(R.id.btnProfileJournal);
        Button btnExpenses = findViewById(R.id.btnProfileExpenses);
        Button btnSettings = findViewById(R.id.btnOpenSettings);
        Button btnLogout = findViewById(R.id.btnLogout);

        btnChoosePhoto.setOnClickListener(v -> pickImageLauncher.launch("image/*"));
        btnSavedPlaces.setOnClickListener(v -> startActivity(new Intent(this, SavedPlacesActivity.class)));
        btnJournal.setOnClickListener(v -> startActivity(new Intent(this, TravelJournalActivity.class)));
        btnExpenses.setOnClickListener(v -> startActivity(new Intent(this, BudgetTrackerActivity.class)));
        btnSettings.setOnClickListener(v -> startActivity(new Intent(this, SettingsActivity.class)));

        btnLogout.setOnClickListener(v -> showLogoutDialog());
    }

    @Override
    protected void onResume() {
        super.onResume();
        BottomNavHelper.setup(this, bottomNav, R.id.nav_profile);
        refreshProfileDetails();
    }

    private void showLogoutDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Logout", (dialog, which) -> {
                    OfflineFirebaseManager.getInstance(this).logoutUser();
                    Toast.makeText(this, "Logged out", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(this, LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                })
                .show();
    }

    private void saveImageLocally(Uri sourceUri) {
        File outFile = new File(getFilesDir(), "profile_avatar.jpg");
        try (InputStream in = getContentResolver().openInputStream(sourceUri);
             OutputStream out = new FileOutputStream(outFile)) {
            if (in == null) return;
            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = in.read(buffer)) != -1) {
                out.write(buffer, 0, bytesRead);
            }
            prefs.edit().putString(KEY_PROFILE_PHOTO_PATH, outFile.getAbsolutePath()).apply();
            loadProfilePhoto();
            Toast.makeText(this, "Profile photo updated", Toast.LENGTH_SHORT).show();
        } catch (IOException e) {
            Toast.makeText(this, "Failed to save image", Toast.LENGTH_SHORT).show();
        }
    }

    private void loadProfilePhoto() {
        String photoPath = prefs.getString(KEY_PROFILE_PHOTO_PATH, "");
        if (!TextUtils.isEmpty(photoPath)) {
            File file = new File(photoPath);
            if (file.exists()) {
                Bitmap bitmap = BitmapFactory.decodeFile(file.getAbsolutePath());
                if (bitmap != null) {
                    ivProfilePhoto.setImageBitmap(bitmap);
                    return;
                }
            }
        }
        ivProfilePhoto.setImageResource(R.mipmap.ic_launcher);
    }

    private void refreshProfileDetails() {
        loadProfilePhoto();
        OfflineFirebaseManager fm = OfflineFirebaseManager.getInstance(this);
        tvProfileName.setText(fm.getUserName());
        String email = fm.getUserEmail();
        tvProfileEmail.setText(TextUtils.isEmpty(email) ? "Offline Guest" : email);
        tvProfileMode.setText("Offline AI & Firestore Sync Ready");
    }
}
