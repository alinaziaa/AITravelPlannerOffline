package com.example.aitravelplanneroffline;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class SignupActivity extends AppCompatActivity {

    private EditText etSignupName, etSignupEmail, etSignupPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        etSignupName = findViewById(R.id.etSignupName);
        etSignupEmail = findViewById(R.id.etSignupEmail);
        etSignupPassword = findViewById(R.id.etSignupPassword);
        Button btnCreateAccountSubmit = findViewById(R.id.btnCreateAccountSubmit);
        Button btnSignupGoogle = findViewById(R.id.btnSignupGoogle);
        Button btnBackToLogin = findViewById(R.id.btnBackToLoginFromSignup);

        OfflineFirebaseManager fm = OfflineFirebaseManager.getInstance(this);

        btnCreateAccountSubmit.setOnClickListener(v -> {
            String name = etSignupName.getText().toString().trim();
            String email = etSignupEmail.getText().toString().trim();
            String password = etSignupPassword.getText().toString().trim();

            if (TextUtils.isEmpty(name)) {
                etSignupName.setError("Enter your full name");
                etSignupName.requestFocus();
                return;
            }
            if (TextUtils.isEmpty(email)) {
                etSignupEmail.setError("Enter your email");
                etSignupEmail.requestFocus();
                return;
            }
            if (TextUtils.isEmpty(password) || password.length() < 6) {
                etSignupPassword.setError("Minimum 6 characters required");
                etSignupPassword.requestFocus();
                return;
            }

            fm.registerUserOfflineFirst(name, email, password);
            Toast.makeText(this, "Account created & cached offline!", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(this, OtpVerificationActivity.class);
            intent.putExtra(OtpVerificationActivity.EXTRA_EMAIL, email);
            intent.putExtra(OtpVerificationActivity.EXTRA_NEXT_TARGET, "dashboard");
            startActivity(intent);
            finish();
        });

        btnSignupGoogle.setOnClickListener(v -> {
            fm.loginWithGoogleOffline("Traveler", "traveler@offline.app");
            startActivity(new Intent(this, DashboardActivity.class));
            finish();
        });

        btnBackToLogin.setOnClickListener(v -> finish());
    }
}
