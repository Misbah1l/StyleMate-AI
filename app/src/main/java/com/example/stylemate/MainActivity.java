package com.example.stylemate;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;

public class MainActivity extends AppCompatActivity {

    private FirebaseAuth firebaseAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        firebaseAuth = FirebaseAuth.getInstance();

        new Handler(Looper.getMainLooper()).postDelayed(() -> {

            Intent intent;

            if (firebaseAuth.getCurrentUser() != null) {

                // User is already logged in
                intent = new Intent(
                        MainActivity.this,
                        HomeActivity.class
                );

            } else {

                // User needs to login or create account
                intent = new Intent(
                        MainActivity.this,
                        WelcomeActivity.class
                );
            }

            startActivity(intent);
            finish();

        }, 2500);
    }
}