package com.example.aitravelplanneroffline;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;

import androidx.appcompat.app.AppCompatActivity;

public class ShareAppActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_share_app);

        ImageButton btnBack = findViewById(R.id.btnBackFromShare);
        Button btnShareNow = findViewById(R.id.btnShareNow);

        btnBack.setOnClickListener(v -> finish());

        btnShareNow.setOnClickListener(v -> {
            Intent share = new Intent(Intent.ACTION_SEND);
            share.setType("text/plain");
            share.putExtra(Intent.EXTRA_SUBJECT, "AI Travel Planner Offline");
            share.putExtra(Intent.EXTRA_TEXT, "Plan trips 100% offline with AI Travel Planner — powered by on-device AI & Firebase sync!");
            startActivity(Intent.createChooser(share, "Share AI Travel Planner"));
        });
    }
}
