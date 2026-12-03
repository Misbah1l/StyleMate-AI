package com.example.stylemate;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import com.google.firebase.auth.FirebaseAuth;

import java.util.Locale;

public class ForgotPasswordActivity extends AppCompatActivity {

    private TextInputLayout tilEmail;

    private TextInputEditText etEmail;

    private MaterialButton btnResetPassword;

    private TextView tvBackToLogin;

    private FirebaseAuth firebaseAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        firebaseAuth = FirebaseAuth.getInstance();

        initializeViews();

        applyPlaceholderColors();

        btnResetPassword.setOnClickListener(v -> sendResetEmail());

        tvBackToLogin.setOnClickListener(v -> finish());
    }

    private void initializeViews() {

        tilEmail = findViewById(R.id.til_reset_email);

        etEmail = findViewById(R.id.et_reset_email);

        btnResetPassword = findViewById(R.id.btn_reset_password);

        tvBackToLogin = findViewById(R.id.tv_back_to_login);
    }

    // PLACEHOLDER AND FLOATING LABEL COLORS

    private void applyPlaceholderColors() {

        int softBrown = getColor(R.color.soft_brown);
        int darkBrown = getColor(R.color.dark_brown);

        ColorStateList placeholderColor =
                ColorStateList.valueOf(softBrown);

        ColorStateList floatingLabelColor =
                ColorStateList.valueOf(darkBrown);

        tilEmail.setDefaultHintTextColor(placeholderColor);

        tilEmail.setHintTextColor(floatingLabelColor);
    }

    // SEND PASSWORD RESET EMAIL

    private void sendResetEmail() {

        tilEmail.setError(null);

        String email = etEmail.getText() == null
                ? ""
                : etEmail.getText().toString().trim().toLowerCase(Locale.ROOT);

        if (email.isEmpty()) {

            tilEmail.setError("Please enter your email address");
            etEmail.requestFocus();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {

            tilEmail.setError("Enter a valid email address");
            etEmail.requestFocus();
            return;
        }

        setLoading(true);

        firebaseAuth.sendPasswordResetEmail(email)
                .addOnCompleteListener(task -> {

                    setLoading(false);

                    if (task.isSuccessful()) {

                        Toast.makeText(
                                this,
                                "If an account exists for this email, a reset link will be sent.",
                                Toast.LENGTH_LONG
                        ).show();

                        finish();

                    } else {

                        Toast.makeText(
                                this,
                                "Unable to process your request. Please try again.",
                                Toast.LENGTH_LONG
                        ).show();
                    }
                });
    }

    // LOADING STATE

    private void setLoading(boolean loading) {

        btnResetPassword.setEnabled(!loading);

        btnResetPassword.setText(
                loading ? "SENDING..." : "SEND RESET LINK"
        );
    }
}