package com.example.aitravelplanneroffline;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONObject;

import java.io.File;
import java.util.List;

public class TravelJournalActivity extends AppCompatActivity {

    private LinearLayout llEmptyState, llEntriesList;
    private ScrollView svEntries;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_travel_journal);

        ImageButton btnBack = findViewById(R.id.btnBackFromJournal);
        Button btnTopAdd = findViewById(R.id.btnTopAddEntry);
        Button btnEmptyAdd = findViewById(R.id.btnEmptyAddEntry);
        llEmptyState = findViewById(R.id.llJournalEmptyState);
        svEntries = findViewById(R.id.svJournalEntries);
        llEntriesList = findViewById(R.id.llJournalEntriesList);

        btnBack.setOnClickListener(v -> finish());
        View.OnClickListener openAdd = v ->
                startActivity(new Intent(this, AddJournalEntryActivity.class));
        btnTopAdd.setOnClickListener(openAdd);
        btnEmptyAdd.setOnClickListener(openAdd);
    }

    @Override
    protected void onResume() {
        super.onResume();
        renderJournal();
    }

    private void renderJournal() {
        List<JSONObject> entries = OfflineFirebaseManager.getInstance(this).getJournalEntries();
        if (entries.isEmpty()) {
            llEmptyState.setVisibility(View.VISIBLE);
            svEntries.setVisibility(View.GONE);
            return;
        }
        llEmptyState.setVisibility(View.GONE);
        svEntries.setVisibility(View.VISIBLE);
        llEntriesList.removeAllViews();

        LayoutInflater inflater = LayoutInflater.from(this);
        for (JSONObject obj : entries) {
            View card = inflater.inflate(R.layout.item_journal_entry, llEntriesList, false);
            ((TextView) card.findViewById(R.id.tvJournalItemTitle)).setText(obj.optString("title", "Trip Memory"));
            ((TextView) card.findViewById(R.id.tvJournalItemBody)).setText(obj.optString("experience", ""));

            ImageView iv = card.findViewById(R.id.ivJournalItemPhoto);
            String photoPath = obj.optString("photoPath", "");
            if (!TextUtils.isEmpty(photoPath)) {
                File f = new File(photoPath);
                if (f.exists()) {
                    Bitmap bmp = BitmapFactory.decodeFile(f.getAbsolutePath());
                    if (bmp != null) {
                        iv.setImageBitmap(bmp);
                        iv.setVisibility(View.VISIBLE);
                    }
                }
            }
            llEntriesList.addView(card);
        }
    }
}
