package com.example.aitravelplanneroffline;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;

public class OnboardingActivity extends AppCompatActivity {

    private int step = 0;
    private ImageView ivArt;
    private TextView tvTitle, tvDesc;
    private View dot1, dot2, dot3;
    private Button btnNext;

    private final String[] titles = {
            "Your Smart\nTravel Companion",
            "Discover Amazing\nDestinations",
            "Plan Smarter,\nTravel Better"
    };

    private final String[] descs = {
            "Plan your dream trips with on-device offline AI assistance.",
            "Explore the world with personalized suggestions even without internet.",
            "Get AI-powered itineraries, offline maps, expenses & Firebase sync."
    };

    private final int[] icons = {
            R.drawable.ic_plane_globe,
            R.drawable.ic_landmark_banner,
            R.drawable.ic_travel_planner_logo
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_onboarding);

        ivArt = findViewById(R.id.ivOnboardingArt);
        tvTitle = findViewById(R.id.tvOnboardingTitle);
        tvDesc = findViewById(R.id.tvOnboardingDesc);
        TextView tvSkip = findViewById(R.id.tvSkipOnboarding);
        dot1 = findViewById(R.id.dot1);
        dot2 = findViewById(R.id.dot2);
        dot3 = findViewById(R.id.dot3);
        btnNext = findViewById(R.id.btnGetStarted);

        renderStep();

        btnNext.setOnClickListener(v -> {
            if (step < 2) {
                step++;
                renderStep();
            } else {
                finishOnboarding();
            }
        });

        tvSkip.setOnClickListener(v -> finishOnboarding());

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (step > 0) {
                    step--;
                    renderStep();
                } else {
                    finish();
                }
            }
        });
    }

    private void renderStep() {
        tvTitle.setText(titles[step]);
        tvDesc.setText(descs[step]);
        ivArt.setImageResource(icons[step]);
        btnNext.setText(step == 2 ? getString(R.string.get_started) : getString(R.string.next));

        updateDot(dot1, step == 0);
        updateDot(dot2, step == 1);
        updateDot(dot3, step == 2);
    }

    private void updateDot(View dot, boolean active) {
        dot.setBackgroundResource(active ? R.drawable.bg_chip_selected : R.drawable.bg_chip_unselected);
        ViewGroup.LayoutParams lp = dot.getLayoutParams();
        float density = getResources().getDisplayMetrics().density;
        lp.width = (int) ((active ? 24 : 8) * density);
        dot.setLayoutParams(lp);
    }

    private void finishOnboarding() {
        SharedPreferences prefs = getSharedPreferences(TravelPlannerApp.PREFS_NAME, MODE_PRIVATE);
        prefs.edit().putBoolean("onboarding_done", true).apply();
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }
}
