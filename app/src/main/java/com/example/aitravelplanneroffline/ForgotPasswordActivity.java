package com.example.aitravelplanneroffline;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class ForgotPasswordActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        EditText etResetEmail = findViewById(R.id.etResetEmail);
        TextView tvResetStatus = findViewById(R.id.tvResetStatus);
        Button btnSendResetLink = findViewById(R.id.btnSendResetLink);
        Button btnBackToLogin = findViewById(R.id.btnBackToLoginFromReset);
        ImageButton btnBackArrow = findViewById(R.id.btnBackArrowReset);

        btnBackArrow.setOnClickListener(v -> finish());
        btnBackToLogin.setOnClickListener(v -> finish());

        btnSendResetLink.setOnClickListener(v -> {
            String email = etResetEmail.getText().toString().trim();
            if (TextUtils.isEmpty(email)) {
                etResetEmail.setError("Enter email address");
                etResetEmail.requestFocus();
                return;
            }

            OfflineFirebaseManager.getInstance(this).recordPasswordReset(email, "123456");
            tvResetStatus.setText("Verification code 123456 prepared offline (syncs when online).");
            Toast.makeText(this, "OTP screen opening for " + email, Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(this, OtpVerificationActivity.class);
            intent.putExtra(OtpVerificationActivity.EXTRA_EMAIL, email);
            intent.putExtra(OtpVerificationActivity.EXTRA_NEXT_TARGET, "login");
            startActivity(intent);
        });
    }
}
