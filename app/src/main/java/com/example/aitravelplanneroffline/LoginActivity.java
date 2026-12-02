package com.example.aitravelplanneroffline;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    private EditText etLoginEmail, etLoginPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etLoginEmail = findViewById(R.id.etLoginEmail);
        etLoginPassword = findViewById(R.id.etLoginPassword);
        Button btnLogin = findViewById(R.id.btnLogin);
        Button btnContinueGoogle = findViewById(R.id.btnContinueGoogle);
        TextView tvGoToSignup = findViewById(R.id.tvGoToSignup);
        TextView tvForgotPassword = findViewById(R.id.tvForgotPassword);

        OfflineFirebaseManager fm = OfflineFirebaseManager.getInstance(this);

        btnLogin.setOnClickListener(v -> {
            String email = etLoginEmail.getText().toString().trim();
            String password = etLoginPassword.getText().toString().trim();

            if (TextUtils.isEmpty(email)) {
                etLoginEmail.setError("Enter email");
                etLoginEmail.requestFocus();
                return;
            }
            if (TextUtils.isEmpty(password)) {
                etLoginPassword.setError("Enter password");
                etLoginPassword.requestFocus();
                return;
            }

            boolean ok = fm.loginUserOfflineFirst(email, password);
            if (!ok) {
                etLoginPassword.setError("Incorrect password for saved offline account");
                etLoginPassword.requestFocus();
                return;
            }

            Toast.makeText(this, "Signed in (Offline & Firebase Sync Ready)", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, DashboardActivity.class));
            finish();
        });

        btnContinueGoogle.setOnClickListener(v -> {
            fm.loginWithGoogleOffline("Traveler", "traveler@offline.app");
            Toast.makeText(this, "Signed in with Offline Profile", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, DashboardActivity.class));
            finish();
        });

        tvGoToSignup.setOnClickListener(v ->
                startActivity(new Intent(this, SignupActivity.class)));

        tvForgotPassword.setOnClickListener(v ->
                startActivity(new Intent(this, ForgotPasswordActivity.class)));
    }
}
