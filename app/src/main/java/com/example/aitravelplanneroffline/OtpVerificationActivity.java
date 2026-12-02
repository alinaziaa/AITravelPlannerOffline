package com.example.aitravelplanneroffline;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class OtpVerificationActivity extends AppCompatActivity {

    public static final String EXTRA_EMAIL = "otp_email";
    public static final String EXTRA_NEXT_TARGET = "otp_next_target";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_otp_verification);

        ImageButton btnBack = findViewById(R.id.btnBackFromOtp);
        TextView tvSubtitle = findViewById(R.id.tvOtpSubtitle);
        TextView tvResend = findViewById(R.id.tvResendOtp);
        Button btnVerify = findViewById(R.id.btnVerifyOtp);

        EditText[] boxes = new EditText[]{
                findViewById(R.id.etOtp1),
                findViewById(R.id.etOtp2),
                findViewById(R.id.etOtp3),
                findViewById(R.id.etOtp4),
                findViewById(R.id.etOtp5),
                findViewById(R.id.etOtp6)
        };

        String email = getIntent().getStringExtra(EXTRA_EMAIL);
        String nextTarget = getIntent().getStringExtra(EXTRA_NEXT_TARGET);
        if (!TextUtils.isEmpty(email)) {
            tvSubtitle.setText("Enter the 6 digit code sent to\n" + email);
        }

        for (int i = 0; i < boxes.length; i++) {
            final int idx = i;
            boxes[i].addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    if (s.length() == 1 && idx < boxes.length - 1) {
                        boxes[idx + 1].requestFocus();
                    }
                }

                @Override
                public void afterTextChanged(Editable s) { }
            });
        }

        btnBack.setOnClickListener(v -> finish());

        tvResend.setOnClickListener(v ->
                Toast.makeText(this, "Offline verification code: 123456", Toast.LENGTH_SHORT).show());

        btnVerify.setOnClickListener(v -> {
            StringBuilder code = new StringBuilder();
            for (EditText box : boxes) {
                code.append(box.getText().toString().trim());
            }
            if (code.length() < 6) {
                Toast.makeText(this, "Please enter all 6 digits (demo: 123456)", Toast.LENGTH_SHORT).show();
                return;
            }
            Toast.makeText(this, "Verified successfully!", Toast.LENGTH_SHORT).show();
            if ("login".equals(nextTarget)) {
                Intent intent = new Intent(this, LoginActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
            } else {
                Intent intent = new Intent(this, DashboardActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
            }
            finish();
        });
    }
}
