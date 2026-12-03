package com.example.stylemate;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.os.CancellationSignal;
import android.util.Patterns;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.credentials.Credential;
import androidx.credentials.CredentialManager;
import androidx.credentials.CredentialManagerCallback;
import androidx.credentials.CustomCredential;
import androidx.credentials.GetCredentialRequest;
import androidx.credentials.GetCredentialResponse;
import androidx.credentials.exceptions.GetCredentialException;

import com.google.android.libraries.identity.googleid.GetGoogleIdOption;
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.GoogleAuthProvider;

import java.util.Locale;
import java.util.concurrent.Executor;

public class LoginActivity extends AppCompatActivity {

    private TextInputLayout tilEmail, tilPassword;

    private TextInputEditText etEmail, etPassword;

    private MaterialButton btnLogin, btnGoogleLogin;

    private TextView tvForgotPassword, tvCreateAccount;

    private FirebaseAuth firebaseAuth;

    private CredentialManager credentialManager;

    private Executor mainExecutor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        firebaseAuth = FirebaseAuth.getInstance();

        credentialManager = CredentialManager.create(this);

        mainExecutor = command -> runOnUiThread(command);

        initializeViews();

        applyPlaceholderColors();

        btnLogin.setOnClickListener(v -> loginUser());

        btnGoogleLogin.setOnClickListener(v -> signInWithGoogle());

        tvForgotPassword.setOnClickListener(v -> {
            startActivity(new Intent(
                    LoginActivity.this,
                    ForgotPasswordActivity.class
            ));
        });

        tvCreateAccount.setOnClickListener(v -> {
            startActivity(new Intent(
                    LoginActivity.this,
                    SignupActivity.class
            ));
            finish();
        });
    }

    private void initializeViews() {

        tilEmail = findViewById(R.id.til_login_email);
        tilPassword = findViewById(R.id.til_login_password);

        etEmail = findViewById(R.id.et_login_email);
        etPassword = findViewById(R.id.et_login_password);

        btnLogin = findViewById(R.id.btn_login);

        btnGoogleLogin = findViewById(R.id.btn_google_login);

        tvForgotPassword = findViewById(R.id.tv_forgot_password);
        tvCreateAccount = findViewById(R.id.tv_create_account);
    }

    // PLACEHOLDER AND FLOATING LABEL COLORS

    private void applyPlaceholderColors() {

        int softBrown = getColor(R.color.soft_brown);
        int darkBrown = getColor(R.color.dark_brown);

        ColorStateList placeholderColor =
                ColorStateList.valueOf(softBrown);

        ColorStateList floatingLabelColor =
                ColorStateList.valueOf(darkBrown);

        TextInputLayout[] inputLayouts = {
                tilEmail,
                tilPassword
        };

        for (TextInputLayout inputLayout : inputLayouts) {

            inputLayout.setDefaultHintTextColor(placeholderColor);

            inputLayout.setHintTextColor(floatingLabelColor);
        }
    }

    // EMAIL AND PASSWORD LOGIN

    private void loginUser() {

        tilEmail.setError(null);
        tilPassword.setError(null);

        String email = getText(etEmail).toLowerCase(Locale.ROOT);
        String password = getText(etPassword);

        if (email.isEmpty()) {
            tilEmail.setError("Please enter your email");
            etEmail.requestFocus();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError("Enter a valid email address");
            etEmail.requestFocus();
            return;
        }

        if (password.isEmpty()) {
            tilPassword.setError("Please enter your password");
            etPassword.requestFocus();
            return;
        }

        setLoading(true);

        firebaseAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {

                    setLoading(false);

                    if (task.isSuccessful()) {

                        showMessage("Welcome back to StyleMate!");

                        openHomeScreen();

                    } else {

                        String error = task.getException() != null
                                ? task.getException().getMessage()
                                : "Login failed. Please try again.";

                        showMessage(error);
                    }
                });
    }

    // GOOGLE SIGN-IN

    private void signInWithGoogle() {

        setGoogleLoading(true);

        GetGoogleIdOption googleIdOption =
                new GetGoogleIdOption.Builder()
                        .setFilterByAuthorizedAccounts(false)
                        .setServerClientId(
                                getString(R.string.default_web_client_id)
                        )
                        .build();

        GetCredentialRequest request =
                new GetCredentialRequest.Builder()
                        .addCredentialOption(googleIdOption)
                        .build();

        credentialManager.getCredentialAsync(
                this,
                request,
                new CancellationSignal(),
                mainExecutor,
                new CredentialManagerCallback<GetCredentialResponse,
                        GetCredentialException>() {

                    @Override
                    public void onResult(GetCredentialResponse result) {

                        handleGoogleCredential(result.getCredential());
                    }

                    @Override
                    public void onError(GetCredentialException e) {

                        setGoogleLoading(false);

                        showMessage(
                                "Google Sign-In cancelled or failed. Please try again."
                        );
                    }
                }
        );
    }

    private void handleGoogleCredential(Credential credential) {

        if (credential instanceof CustomCredential
                && credential.getType().equals(
                GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL)) {

            GoogleIdTokenCredential googleCredential =
                    GoogleIdTokenCredential.createFrom(
                            ((CustomCredential) credential).getData()
                    );

            firebaseAuthWithGoogle(googleCredential.getIdToken());

        } else {

            setGoogleLoading(false);

            showMessage("Invalid Google credential. Please try again.");
        }
    }

    private void firebaseAuthWithGoogle(String idToken) {

        AuthCredential credential =
                GoogleAuthProvider.getCredential(idToken, null);

        firebaseAuth.signInWithCredential(credential)
                .addOnCompleteListener(this, task -> {

                    setGoogleLoading(false);

                    if (task.isSuccessful()) {

                        showMessage("Welcome to StyleMate!");

                        openHomeScreen();

                    } else {

                        String error = task.getException() != null
                                ? task.getException().getMessage()
                                : "Google Sign-In failed.";

                        showMessage(error);
                    }
                });
    }

    // NAVIGATION

    private void openHomeScreen() {

        Intent intent = new Intent(
                LoginActivity.this,
                HomeActivity.class
        );

        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK |
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);

        finish();
    }

    // HELPER METHODS

    private String getText(TextInputEditText editText) {

        return editText.getText() == null
                ? ""
                : editText.getText().toString().trim();
    }

    private void setLoading(boolean loading) {

        btnLogin.setEnabled(!loading);

        btnLogin.setText(
                loading ? "SIGNING IN..." : "LOGIN"
        );
    }

    private void setGoogleLoading(boolean loading) {

        btnGoogleLogin.setEnabled(!loading);

        btnGoogleLogin.setText(
                loading ? "CONNECTING..." : "Continue with Google"
        );
    }

    private void showMessage(String message) {

        Toast.makeText(
                this,
                message,
                Toast.LENGTH_LONG
        ).show();
    }
}