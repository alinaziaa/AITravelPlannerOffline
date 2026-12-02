package com.example.aitravelplanneroffline;

import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONObject;

import java.util.List;

public class NotificationsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notifications);

        ImageButton btnBack = findViewById(R.id.btnBackFromNotifications);
        LinearLayout llList = findViewById(R.id.llNotificationsList);

        btnBack.setOnClickListener(v -> finish());

        List<JSONObject> items = OfflineFirebaseManager.getInstance(this).getNotifications();
        for (JSONObject obj : items) {
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setBackgroundResource(R.drawable.bg_card_rounded);
            card.setPadding(36, 30, 36, 30);

            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.bottomMargin = 20;
            card.setLayoutParams(lp);

            TextView tvTitle = new TextView(this);
            tvTitle.setText("🔔  " + obj.optString("title", "Notification"));
            tvTitle.setTextColor(getColor(R.color.text_primary));
            tvTitle.setTextSize(15f);
            tvTitle.getPaint().setFakeBoldText(true);

            TextView tvMsg = new TextView(this);
            tvMsg.setText(obj.optString("message", ""));
            tvMsg.setTextColor(getColor(R.color.text_secondary));
            tvMsg.setTextSize(13f);
            tvMsg.setPadding(0, 8, 0, 6);

            TextView tvTime = new TextView(this);
            tvTime.setText(obj.optString("time", "Just now"));
            tvTime.setTextColor(getColor(R.color.primary_blue));
            tvTime.setTextSize(11f);

            card.addView(tvTitle);
            card.addView(tvMsg);
            card.addView(tvTime);
            llList.addView(card);
        }
    }
}
