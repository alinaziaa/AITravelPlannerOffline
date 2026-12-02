package com.example.aitravelplanneroffline;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

public class AddJournalEntryActivity extends AppCompatActivity {

    private EditText etTitle, etExperience;
    private ImageView ivPreview;
    private String savedPhotoPath = "";

    private final ActivityResultLauncher<String> pickPhotoLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    copyPhotoLocally(uri);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_journal_entry);

        ImageButton btnBack = findViewById(R.id.btnBackFromAddJournal);
        etTitle = findViewById(R.id.etJournalTitle);
        etExperience = findViewById(R.id.etJournalExperience);
        ivPreview = findViewById(R.id.ivJournalPreview);
        Button btnAddPhoto = findViewById(R.id.btnJournalAddPhoto);
        Button btnSave = findViewById(R.id.btnSaveJournalEntry);

        btnBack.setOnClickListener(v -> finish());
        btnAddPhoto.setOnClickListener(v -> pickPhotoLauncher.launch("image/*"));

        btnSave.setOnClickListener(v -> {
            String title = etTitle.getText().toString().trim();
            String exp = etExperience.getText().toString().trim();
            if (TextUtils.isEmpty(title)) {
                etTitle.setError("Enter a title");
                return;
            }
            if (TextUtils.isEmpty(exp)) {
                etExperience.setError("Write your experience");
                return;
            }
            OfflineFirebaseManager.getInstance(this).addJournalEntry(title, exp, savedPhotoPath);
            Toast.makeText(this, "Journal entry saved offline!", Toast.LENGTH_SHORT).show();
            finish();
        });
    }

    private void copyPhotoLocally(Uri uri) {
        File outFile = new File(getFilesDir(), "journal_" + System.currentTimeMillis() + ".jpg");
        try (InputStream in = getContentResolver().openInputStream(uri);
             OutputStream out = new FileOutputStream(outFile)) {
            if (in == null) return;
            byte[] buf = new byte[4096];
            int len;
            while ((len = in.read(buf)) != -1) {
                out.write(buf, 0, len);
            }
            savedPhotoPath = outFile.getAbsolutePath();
            Bitmap bmp = BitmapFactory.decodeFile(savedPhotoPath);
            if (bmp != null) {
                ivPreview.setImageBitmap(bmp);
                ivPreview.setVisibility(View.VISIBLE);
            }
        } catch (IOException e) {
            Toast.makeText(this, "Could not attach photo", Toast.LENGTH_SHORT).show();
        }
    }
}
