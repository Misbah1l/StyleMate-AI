package com.example.stylemate;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class HomeFragment extends Fragment {

    private ImageView profilePhoto;
    private TextView avatarInitial;

    private static final String PREF_NAME = "StyleMateExplore";
    private static final String KEY_PENDING_CATEGORY = "pending_category";

    public HomeFragment() {
        // Required empty constructor
    }

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {

        return inflater.inflate(
                R.layout.activity_home,
                container,
                false
        );
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState) {

        super.onViewCreated(view, savedInstanceState);

        profilePhoto = view.findViewById(
                R.id.iv_home_profile_photo
        );

        avatarInitial = view.findViewById(
                R.id.tv_home_avatar_initial
        );

        // Profile Button
        view.findViewById(R.id.home_profile_button)
                .setOnClickListener(v ->
                        openNavigationTab(R.id.nav_profile)
                );

        // My Digital Wardrobe
        view.findViewById(R.id.wardrobe_card)
                .setOnClickListener(v ->
                        openNavigationTab(R.id.nav_wardrobe)
                );

        // Outfit Planner
        view.findViewById(R.id.planner_card)
                .setOnClickListener(v ->
                        openNavigationTab(R.id.nav_planner)
                );

        // AI Fashion Stylist
        view.findViewById(R.id.ai_stylist_card)
                .setOnClickListener(v -> {

                    requireActivity()
                            .getSupportFragmentManager()
                            .beginTransaction()
                            .replace(
                                    R.id.fragment_container,
                                    new AssistantFragment()
                            )
                            .addToBackStack(null)
                            .commit();
                });

        // AI Clothing Scanner
        view.findViewById(R.id.scanner_card)
                .setOnClickListener(v ->
                        openFeatureScreen("AI Clothing Scanner")
                );

        // VIEW ALL Categories
        view.findViewById(R.id.tv_view_all_categories)
                .setOnClickListener(v ->
                        openExploreCategory("All")
                );

        // Clothing Category
        view.findViewById(R.id.category_clothing)
                .setOnClickListener(v ->
                        openExploreCategory("All")
                );

        // Shoes Category
        view.findViewById(R.id.category_shoes)
                .setOnClickListener(v ->
                        openExploreCategory("Shoes")
                );

        // Accessories Category
        view.findViewById(R.id.category_accessories)
                .setOnClickListener(v ->
                        openExploreCategory("Accessories")
                );

        // Outfits Category
        view.findViewById(R.id.category_outfits)
                .setOnClickListener(v ->
                        openExploreCategory("All")
                );

        loadHomeProfile();
    }

    @Override
    public void onResume() {
        super.onResume();

        if (isAdded() && profilePhoto != null) {
            loadHomeProfile();
        }
    }

    private void loadHomeProfile() {

        if (!isAdded()
                || profilePhoto == null
                || avatarInitial == null) {
            return;
        }

        SharedPreferences preferences =
                requireContext().getSharedPreferences(
                        "StyleMateProfile",
                        Context.MODE_PRIVATE
                );

        String name = preferences.getString(
                "name",
                ""
        );

        String savedUri = preferences.getString(
                "profile_photo",
                null
        );

        // Display user's initial
        if (name != null
                && !name.trim().isEmpty()
                && !name.equals("Your Name")) {

            avatarInitial.setText(
                    name.trim().substring(0, 1).toUpperCase()
            );

        } else {
            avatarInitial.setText("M");
        }

        // Display saved profile photo
        if (savedUri != null && !savedUri.isEmpty()) {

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

    private void openExploreCategory(String category) {

        // Save selected category for ExploreFragment
        SharedPreferences preferences =
                requireContext().getSharedPreferences(
                        PREF_NAME,
                        Context.MODE_PRIVATE
                );

        preferences.edit()
                .putString(KEY_PENDING_CATEGORY, category)
                .apply();

        // Open Explore tab
        openNavigationTab(R.id.nav_explore);
    }

    private void openNavigationTab(int menuItemId) {

        BottomNavigationView navigation =
                requireActivity().findViewById(
                        R.id.bottom_navigation
                );

        if (navigation != null) {
            navigation.setSelectedItemId(menuItemId);
        }
    }

    private void openFeatureScreen(String title) {

        requireActivity()
                .getSupportFragmentManager()
                .beginTransaction()
                .replace(
                        R.id.fragment_container,
                        SectionFragment.newInstance(title)
                )
                .addToBackStack(null)
                .commit();
    }
}