package com.example.stylemate;
import android.content.Intent;

import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class ProfileFragment extends Fragment {

    private SharedPreferences preferences;

    private FirebaseAuth firebaseAuth;
    private FirebaseFirestore firestore;

    private TextView profileName;
    private TextView profileSubtitle;
    private TextView avatarInitial;

    private ImageView profilePhoto;

    private ActivityResultLauncher<String[]> photoPicker;

    private final String[] styleOptions = {
            "Casual Wear",
            "Formal Wear",
            "Streetwear",
            "Traditional Wear",
            "Minimalist",
            "Elegant",
            "Sporty",
            "Vintage"
    };

    public ProfileFragment() {
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        photoPicker = registerForActivityResult(
                new ActivityResultContracts.OpenDocument(),
                uri -> {

                    if (uri != null && isAdded()) {

                        try {
                            requireContext()
                                    .getContentResolver()
                                    .takePersistableUriPermission(
                                            uri,
                                            android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                                    );

                        } catch (Exception ignored) {
                        }

                        preferences.edit()
                                .putString("profile_photo", uri.toString())
                                .apply();

                        loadProfilePhoto();
                    }
                }
        );
    }

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(
                R.layout.fragment_profile,
                container,
                false
        );

        preferences = requireContext().getSharedPreferences(
                "StyleMateProfile",
                android.content.Context.MODE_PRIVATE
        );

        firebaseAuth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();

        profileName = view.findViewById(R.id.tv_profile_name);
        profileSubtitle = view.findViewById(R.id.tv_profile_subtitle);
        avatarInitial = view.findViewById(R.id.tv_avatar_initial);
        profilePhoto = view.findViewById(R.id.iv_profile_photo);

        setupOption(
                view,
                R.id.option_personal_info,
                "Personal Information",
                "♙",
                this::showEditProfileDialog
        );

        setupOption(
                view,
                R.id.option_preferences,
                "Style Preferences",
                "✧",
                this::showStylePreferences
        );

        setupOption(
                view,
                R.id.option_notifications,
                "Notifications",
                "♧",
                this::showNotificationSettings
        );

        setupOption(
                view,
                R.id.option_privacy,
                "Privacy & Security",
                "◇",
                this::showPrivacyDialog
        );

        setupOption(
                view,
                R.id.option_help,
                "Help & Support",
                "?",
                this::showHelpDialog
        );

        view.findViewById(R.id.btn_edit_profile)
                .setOnClickListener(v -> showEditProfileDialog());

        view.findViewById(R.id.option_logout)
                .setOnClickListener(v -> showLogoutDialog());

        view.findViewById(R.id.tv_change_photo)
                .setOnClickListener(v -> openPhotoPicker());

        profilePhoto.setOnClickListener(v -> openPhotoPicker());
        avatarInitial.setOnClickListener(v -> openPhotoPicker());

        loadProfile();
        loadProfilePhoto();

        return view;
    }

    private void setupOption(
            View parent,
            int optionId,
            String title,
            String icon,
            Runnable action) {

        View option = parent.findViewById(optionId);

        TextView titleView = option.findViewById(R.id.option_title);
        TextView iconView = option.findViewById(R.id.option_icon);

        titleView.setText(title);
        iconView.setText(icon);

        option.setOnClickListener(v -> action.run());
    }

    // Load Profile Information

    private void loadProfile() {

        FirebaseUser currentUser = firebaseAuth.getCurrentUser();

        if (currentUser == null) {
            return;
        }

        String uid = currentUser.getUid();

        String email = currentUser.getEmail() == null
                ? ""
                : currentUser.getEmail();

        firestore.collection("users")
                .document(uid)
                .get()
                .addOnSuccessListener(document -> {

                    if (!isAdded()) {
                        return;
                    }

                    String name = document.getString("fullName");
                    String phone = document.getString("phoneNumber");

                    if (name == null || name.trim().isEmpty()) {
                        name = preferences.getString("name", "");
                    }

                    if (name == null || name.trim().isEmpty()) {
                        name = "Your Name";
                    }

                    if (phone == null) {
                        phone = preferences.getString("phone", "");
                    }

                    preferences.edit()
                            .putString("name", name)
                            .putString("email", email)
                            .putString("phone", phone)
                            .apply();

                    updateProfileHeader(name, email);
                })
                .addOnFailureListener(e -> {

                    if (!isAdded()) {
                        return;
                    }

                    String name = preferences.getString(
                            "name",
                            "Your Name"
                    );

                    updateProfileHeader(name, email);
                });
    }

    private void updateProfileHeader(String name, String email) {

        profileName.setText(name);

        if (email == null || email.isEmpty()) {

            profileSubtitle.setText(
                    "Your personal style journey starts here."
            );

        } else {

            profileSubtitle.setText(email);
        }

        if (name != null && !name.trim().isEmpty()
                && !name.equals("Your Name")) {

            avatarInitial.setText(
                    name.trim().substring(0, 1).toUpperCase()
            );
        } else {

            avatarInitial.setText("M");
        }
    }

    // Profile Picture

    private void openPhotoPicker() {

        photoPicker.launch(new String[]{"image/*"});
    }

    private void loadProfilePhoto() {

        String savedUri = preferences.getString(
                "profile_photo",
                null
        );

        if (savedUri != null) {

            try {

                Uri uri = Uri.parse(savedUri);

                profilePhoto.setImageURI(uri);

                profilePhoto.setVisibility(View.VISIBLE);
                avatarInitial.setVisibility(View.GONE);

            } catch (Exception e) {

                profilePhoto.setVisibility(View.GONE);
                avatarInitial.setVisibility(View.VISIBLE);
            }

        } else {

            profilePhoto.setVisibility(View.GONE);
            avatarInitial.setVisibility(View.VISIBLE);
        }
    }

    // Edit Personal Information

    private void showEditProfileDialog() {

        FirebaseUser currentUser = firebaseAuth.getCurrentUser();

        if (currentUser == null) {
            showMessage("Please log in again.");
            return;
        }

        LinearLayout layout = new LinearLayout(requireContext());

        layout.setOrientation(LinearLayout.VERTICAL);

        int padding = dp(20);

        layout.setPadding(padding, dp(8), padding, 0);

        EditText nameInput = new EditText(requireContext());

        nameInput.setHint("Full Name");
        nameInput.setSingleLine(true);
        nameInput.setText(
                preferences.getString("name", "")
        );

        EditText emailInput = new EditText(requireContext());

        emailInput.setHint("Email Address");
        emailInput.setSingleLine(true);
        emailInput.setEnabled(false);
        emailInput.setTextColor(
                requireContext().getColor(R.color.soft_brown)
        );

        emailInput.setText(
                currentUser.getEmail()
        );

        EditText phoneInput = new EditText(requireContext());

        phoneInput.setHint("Phone Number (Optional)");
        phoneInput.setSingleLine(true);
        phoneInput.setInputType(InputType.TYPE_CLASS_PHONE);

        phoneInput.setText(
                preferences.getString("phone", "")
        );

        layout.addView(nameInput);
        layout.addView(emailInput);
        layout.addView(phoneInput);

        new AlertDialog.Builder(requireContext())
                .setTitle("Personal Information")
                .setMessage("Update your account details.")
                .setView(layout)
                .setPositiveButton("Save", (dialog, which) -> {

                    String name = nameInput.getText()
                            .toString().trim();

                    String phone = phoneInput.getText()
                            .toString().trim();

                    if (name.isEmpty()) {

                        showMessage("Please enter your name.");
                        return;
                    }

                    saveProfileInformation(name, phone);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void saveProfileInformation(
            String name,
            String phone) {

        FirebaseUser user = firebaseAuth.getCurrentUser();

        if (user == null) {
            return;
        }

        Map<String, Object> data = new HashMap<>();

        data.put("fullName", name);
        data.put("email", user.getEmail());
        data.put("phoneNumber", phone);

        firestore.collection("users")
                .document(user.getUid())
                .set(data, com.google.firebase.firestore.SetOptions.merge())
                .addOnSuccessListener(unused -> {

                    if (!isAdded()) {
                        return;
                    }

                    preferences.edit()
                            .putString("name", name)
                            .putString("phone", phone)
                            .putString("email", user.getEmail())
                            .apply();

                    updateProfileHeader(name, user.getEmail());

                    showMessage("Profile updated successfully.");
                })
                .addOnFailureListener(e -> {

                    if (isAdded()) {
                        showMessage(
                                "Unable to update profile. Please try again."
                        );
                    }
                });
    }

    // Style Preferences

    private void showStylePreferences() {

        Set<String> saved = preferences.getStringSet(
                "style_preferences",
                new HashSet<>()
        );

        Set<String> selected = new HashSet<>(saved);

        boolean[] checked = new boolean[styleOptions.length];

        for (int i = 0; i < styleOptions.length; i++) {
            checked[i] = selected.contains(styleOptions[i]);
        }

        new AlertDialog.Builder(requireContext())
                .setTitle("Your Style Preferences")
                .setMultiChoiceItems(
                        styleOptions,
                        checked,
                        (dialog, which, isChecked) -> {

                            if (isChecked) {
                                selected.add(styleOptions[which]);
                            } else {
                                selected.remove(styleOptions[which]);
                            }
                        }
                )
                .setPositiveButton("Save", (dialog, which) -> {

                    preferences.edit()
                            .putStringSet(
                                    "style_preferences",
                                    new HashSet<>(selected)
                            )
                            .apply();

                    saveStylePreferences(selected);

                    showMessage("Style preferences saved.");
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void saveStylePreferences(Set<String> selected) {

        FirebaseUser user = firebaseAuth.getCurrentUser();

        if (user == null) {
            return;
        }

        Map<String, Object> data = new HashMap<>();

        data.put(
                "stylePreferences",
                new HashSet<>(selected)
        );

        firestore.collection("users")
                .document(user.getUid())
                .set(
                        data,
                        com.google.firebase.firestore.SetOptions.merge()
                );
    }

    // Notification Settings

    private void showNotificationSettings() {

        boolean enabled = preferences.getBoolean(
                "notifications_enabled",
                true
        );

        String[] options = {
                "Notifications On",
                "Notifications Off"
        };

        new AlertDialog.Builder(requireContext())
                .setTitle("Notification Settings")
                .setSingleChoiceItems(
                        options,
                        enabled ? 0 : 1,
                        (dialog, which) -> {

                            boolean newValue = which == 0;

                            preferences.edit()
                                    .putBoolean(
                                            "notifications_enabled",
                                            newValue
                                    )
                                    .apply();

                            dialog.dismiss();

                            showMessage(
                                    newValue
                                            ? "Notifications enabled."
                                            : "Notifications disabled."
                            );
                        }
                )
                .setNegativeButton("Cancel", null)
                .show();
    }

    // Privacy and Security

    private void showPrivacyDialog() {

        new AlertDialog.Builder(requireContext())
                .setTitle("Privacy & Security")
                .setMessage(
                        "Your account is protected through Firebase Authentication.\n\n"
                                + "Your personal profile information is stored securely "
                                + "in your own Firestore account.\n\n"
                                + "You can also request a password reset."
                )
                .setPositiveButton("Reset Password", (dialog, which) -> {

                    FirebaseUser user = firebaseAuth.getCurrentUser();

                    if (user == null || user.getEmail() == null) {
                        showMessage("Please log in again.");
                        return;
                    }

                    firebaseAuth.sendPasswordResetEmail(user.getEmail())
                            .addOnSuccessListener(unused -> {

                                if (isAdded()) {
                                    showMessage(
                                            "Password reset email sent."
                                    );
                                }
                            })
                            .addOnFailureListener(e -> {

                                if (isAdded()) {
                                    showMessage(
                                            "Unable to send reset email."
                                    );
                                }
                            });
                })
                .setNegativeButton("Close", null)
                .show();
    }

    // Help and Support

    private void showHelpDialog() {

        new AlertDialog.Builder(requireContext())
                .setTitle("Help & Support")
                .setMessage(
                        "Welcome to StyleMate!\n\n"
                                + "Explore fashion collections, manage your "
                                + "digital wardrobe and discover your personal style.\n\n"
                                + "You can manage your profile, update your "
                                + "preferences and reset your password "
                                + "from the Profile section."
                )
                .setPositiveButton("Close", null)
                .show();
    }

    // Logout

    private void showLogoutDialog() {

        new AlertDialog.Builder(requireContext())
                .setTitle("Log Out")
                .setMessage(
                        "Are you sure you want to log out of StyleMate?"
                )
                .setPositiveButton("Log Out", (dialog, which) -> {

                    firebaseAuth.signOut();

                    Intent intent = new android.content.Intent(
                            requireActivity(),
                            WelcomeActivity.class
                    );

                    intent.setFlags(
                            android.content.Intent.FLAG_ACTIVITY_NEW_TASK
                                    | android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK
                    );

                    startActivity(intent);

                    requireActivity().finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showMessage(String message) {

        if (isAdded()) {

            Toast.makeText(
                    requireContext(),
                    message,
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    private int dp(int value) {

        return (int) (
                value * getResources()
                        .getDisplayMetrics().density
        );
    }
}