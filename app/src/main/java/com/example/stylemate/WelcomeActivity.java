package com.example.stylemate;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

public class WelcomeActivity extends AppCompatActivity {

    private MaterialButton btnCreateAccount;
    private MaterialButton btnLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_welcome);

        btnCreateAccount = findViewById(R.id.btn_create_account);
        btnLogin = findViewById(R.id.btn_login);

        // Open Sign Up Screen
        btnCreateAccount.setOnClickListener(v -> {

            Intent intent = new Intent(
                    WelcomeActivity.this,
                    SignupActivity.class
            );

            startActivity(intent);
        });

        // Open Login Screen
        btnLogin.setOnClickListener(v -> {

            Intent intent = new Intent(
                    WelcomeActivity.this,
                    LoginActivity.class
            );

            startActivity(intent);
        });
    }
}