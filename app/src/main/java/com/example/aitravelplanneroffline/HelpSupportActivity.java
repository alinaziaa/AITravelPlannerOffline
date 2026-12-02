package com.example.aitravelplanneroffline;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class HelpSupportActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_help_support);

        ImageButton btnBack = findViewById(R.id.btnBackFromHelp);
        TextView tvFaqs = findViewById(R.id.tvHelpFaqs);
        TextView tvChat = findViewById(R.id.tvAiChatHistory);
        EditText etInput = findViewById(R.id.etAiChatInput);
        Button btnSend = findViewById(R.id.btnSendAiChat);
        Button btnContact = findViewById(R.id.btnContactEmail);

        btnBack.setOnClickListener(v -> finish());

        StringBuilder faqText = new StringBuilder();
        for (String faq : OfflineDataCatalog.getFaqs()) {
            faqText.append(faq).append("\n\n");
        }
        tvFaqs.setText(faqText.toString().trim());

        btnContact.setOnClickListener(v ->
                Toast.makeText(this, "Offline support request queued: support@aitravelplanner.app", Toast.LENGTH_SHORT).show());

        btnSend.setOnClickListener(v -> {
            String msg = etInput.getText().toString().trim();
            if (TextUtils.isEmpty(msg)) return;
            String reply = OfflineAiAssistant.answerUserQuery(msg);
            String updated = tvChat.getText().toString()
                    + "\n\nYou: " + msg
                    + "\nAI Assistant: " + reply;
            tvChat.setText(updated);
            etInput.setText("");
        });
    }
}
