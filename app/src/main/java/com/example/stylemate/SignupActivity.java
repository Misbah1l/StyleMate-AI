package com.example.stylemate;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.os.CancellationSignal;
import android.text.TextUtils;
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
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.GoogleAuthProvider;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import java.util.HashMap;
import java.util.Map;
import java.util.Locale;
import java.util.concurrent.Executor;

public class SignupActivity extends AppCompatActivity {

    private TextInputLayout tilFullName, tilEmail, tilPhone,
            tilPassword, tilConfirmPassword;

    private TextInputEditText etFullName, etEmail, etPhone,
            etPassword, etConfirmPassword;

    private MaterialButton btnSignup, btnGoogleSignup;

    private TextView tvAlreadyAccount;

    private FirebaseAuth firebaseAuth;
    private FirebaseFirestore firestore;

    private CredentialManager credentialManager;
    private Executor mainExecutor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        firebaseAuth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();

        credentialManager = CredentialManager.create(this);
        mainExecutor = command -> runOnUiThread(command);

        initializeViews();
        applyPlaceholderColors();

        btnSignup.setOnClickListener(v -> createAccount());

        btnGoogleSignup.setOnClickListener(v -> signUpWithGoogle());

        tvAlreadyAccount.setOnClickListener(v -> {
            startActivity(new Intent(
                    SignupActivity.this,
                    LoginActivity.class
            ));
            finish();
        });
    }

    private void initializeViews() {

        tilFullName = findViewById(R.id.til_full_name);
        tilEmail = findViewById(R.id.til_email);
        tilPhone = findViewById(R.id.til_phone);
        tilPassword = findViewById(R.id.til_password);
        tilConfirmPassword = findViewById(R.id.til_confirm_password);

        etFullName = findViewById(R.id.et_full_name);
        etEmail = findViewById(R.id.et_email);
        etPhone = findViewById(R.id.et_phone);
        etPassword = findViewById(R.id.et_password);
        etConfirmPassword = findViewById(R.id.et_confirm_password);

        btnSignup = findViewById(R.id.btn_signup);
        btnGoogleSignup = findViewById(R.id.btn_google_signup);

        tvAlreadyAccount = findViewById(R.id.tv_already_account);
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
                tilFullName,
                tilEmail,
                tilPhone,
                tilPassword,
                tilConfirmPassword
        };

        for (TextInputLayout inputLayout : inputLayouts) {

            // Placeholder color inside the input field
            inputLayout.setDefaultHintTextColor(placeholderColor);

            // Floating label color
            inputLayout.setHintTextColor(floatingLabelColor);
        }
    }

    // EMAIL AND PASSWORD SIGN-UP

    private void createAccount() {

        clearErrors();

        String fullName = getText(etFullName);
        String email = getText(etEmail).toLowerCase(Locale.ROOT);
        String phone = getText(etPhone);
        String password = getText(etPassword);
        String confirmPassword = getText(etConfirmPassword);

        if (TextUtils.isEmpty(fullName)) {
            tilFullName.setError("Please enter your full name");
            etFullName.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(email)) {
            tilEmail.setError("Please enter your email");
            etEmail.requestFocus();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError("Please enter a valid email address");
            etEmail.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(password)) {
            tilPassword.setError("Please enter a password");
            etPassword.requestFocus();
            return;
        }

        if (password.length() < 8) {
            tilPassword.setError(
                    "Password must contain at least 8 characters"
            );
            etPassword.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(confirmPassword)) {
            tilConfirmPassword.setError("Please confirm your password");
            etConfirmPassword.requestFocus();
            return;
        }

        if (!password.equals(confirmPassword)) {
            tilConfirmPassword.setError("Passwords do not match");
            etConfirmPassword.requestFocus();
            return;
        }

        setLoading(true);

        firebaseAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {

                    if (task.isSuccessful()) {

                        FirebaseUser currentUser =
                                firebaseAuth.getCurrentUser();

                        if (currentUser == null) {
                            setLoading(false);
                            showMessage(
                                    "Account created, but session could not be started."
                            );
                            return;
                        }

                        saveUserProfile(
                                currentUser.getUid(),
                                fullName,
                                email,
                                phone
                        );

                    } else {

                        setLoading(false);

                        String error = task.getException() != null
                                ? task.getException().getMessage()
                                : "Account creation failed.";

                        showMessage(error);
                    }
                });
    }

    // GOOGLE SIGN-UP

    private void signUpWithGoogle() {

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
                                "Google Sign-Up cancelled or failed. Please try again."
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

            authenticateGoogleUser(
                    googleCredential.getIdToken()
            );

        } else {

            setGoogleLoading(false);

            showMessage("Invalid Google credential.");
        }
    }

    private void authenticateGoogleUser(String idToken) {

        AuthCredential credential =
                GoogleAuthProvider.getCredential(idToken, null);

        firebaseAuth.signInWithCredential(credential)
                .addOnCompleteListener(this, task -> {

                    if (task.isSuccessful()) {

                        FirebaseUser currentUser =
                                firebaseAuth.getCurrentUser();

                        if (currentUser == null) {
                            setGoogleLoading(false);
                            showMessage("Unable to retrieve Google account.");
                            return;
                        }

                        String fullName = currentUser.getDisplayName() != null
                                ? currentUser.getDisplayName()
                                : "";

                        String email = currentUser.getEmail() != null
                                ? currentUser.getEmail()
                                : "";

                        saveGoogleProfile(
                                currentUser.getUid(),
                                fullName,
                                email
                        );

                    } else {

                        setGoogleLoading(false);

                        String error = task.getException() != null
                                ? task.getException().getMessage()
                                : "Google authentication failed.";

                        showMessage(error);
                    }
                });
    }

    // SAVE GOOGLE USER PROFILE

    private void saveGoogleProfile(
            String userId,
            String fullName,
            String email
    ) {

        Map<String, Object> user = new HashMap<>();

        user.put("fullName", fullName);
        user.put("email", email);
        user.put("createdAt", System.currentTimeMillis());

        firestore.collection("users")
                .document(userId)
                .set(user, SetOptions.merge())
                .addOnSuccessListener(unused -> {

                    setGoogleLoading(false);

                    showMessage("Welcome to StyleMate!");

                    openHomeScreen();
                })
                .addOnFailureListener(e -> {

                    setGoogleLoading(false);

                    showMessage(
                            "Google account authenticated, but profile could not be saved: "
                                    + e.getMessage()
                    );
                });
    }

    // SAVE EMAIL SIGN-UP PROFILE

    private void saveUserProfile(
            String userId,
            String fullName,
            String email,
            String phone
    ) {

        Map<String, Object> user = new HashMap<>();

        user.put("fullName", fullName);
        user.put("email", email);
        user.put("phoneNumber", phone);
        user.put("createdAt", System.currentTimeMillis());

        firestore.collection("users")
                .document(userId)
                .set(user)
                .addOnSuccessListener(unused -> {

                    setLoading(false);

                    showMessage(
                            "Your StyleMate account has been created!"
                    );

                    openHomeScreen();
                })
                .addOnFailureListener(e -> {

                    setLoading(false);

                    showMessage(
                            "Account created, but profile could not be saved. "
                                    + e.getMessage()
                    );
                });
    }

    // NAVIGATION

    private void openHomeScreen() {

        Intent intent = new Intent(
                SignupActivity.this,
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

    private void clearErrors() {

        tilFullName.setError(null);
        tilEmail.setError(null);
        tilPassword.setError(null);
        tilConfirmPassword.setError(null);
    }

    private void setLoading(boolean loading) {

        btnSignup.setEnabled(!loading);

        btnSignup.setText(
                loading ? "CREATING ACCOUNT..." : "CREATE ACCOUNT"
        );
    }

    private void setGoogleLoading(boolean loading) {

        btnGoogleSignup.setEnabled(!loading);

        btnGoogleSignup.setText(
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