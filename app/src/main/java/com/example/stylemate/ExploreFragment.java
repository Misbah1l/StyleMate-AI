package com.example.stylemate;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ExploreFragment extends Fragment {

    private RecyclerView recyclerView;
    private EditText searchInput;
    private TextView emptyMessage;

    private ExploreAdapter adapter;

    private final List<ExploreAdapter.ExploreItem> allItems =
            new ArrayList<>();

    private String selectedCategory = "All";

    private Button[] categoryButtons;

    private final String[] categories = {
            "All", "Tops", "Bottoms",
            "Dresses", "Shoes", "Accessories"
    };

    private static final String PREF_NAME = "StyleMateExplore";
    private static final String KEY_PENDING_CATEGORY = "pending_category";

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {

        return inflater.inflate(
                R.layout.fragment_explore,
                container,
                false
        );
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState) {

        super.onViewCreated(view, savedInstanceState);

        recyclerView = view.findViewById(R.id.rv_explore);
        searchInput = view.findViewById(R.id.et_explore_search);
        emptyMessage = view.findViewById(R.id.tv_explore_empty);

        recyclerView.setLayoutManager(
                new GridLayoutManager(requireContext(), 2)
        );

        recyclerView.setNestedScrollingEnabled(false);

        loadFashionItems();

        adapter = new ExploreAdapter(allItems);
        recyclerView.setAdapter(adapter);

        setupCategoryButtons(view);
        setupSearch();

        applyPendingCategory();
        updateCategoryAppearance();
        applyFilters();
    }

    @Override
    public void onResume() {
        super.onResume();

        if (isAdded() && adapter != null) {
            applyPendingCategory();
            updateCategoryAppearance();
            applyFilters();
        }
    }

    private void applyPendingCategory() {

        SharedPreferences preferences =
                requireContext().getSharedPreferences(
                        PREF_NAME,
                        Context.MODE_PRIVATE
                );

        String pendingCategory = preferences.getString(
                KEY_PENDING_CATEGORY,
                null
        );

        if (pendingCategory != null) {

            for (String category : categories) {

                if (category.equalsIgnoreCase(pendingCategory)) {
                    selectedCategory = category;
                    break;
                }
            }

            preferences.edit()
                    .remove(KEY_PENDING_CATEGORY)
                    .apply();
        }
    }

    private void loadFashionItems() {

        allItems.clear();

        // TOPS

        allItems.add(new ExploreAdapter.ExploreItem(
                "White Blouse",
                "Tops",
                "A timeless white blouse for elegant everyday styling.",
                R.drawable.explore_white_blouse
        ));

        allItems.add(new ExploreAdapter.ExploreItem(
                "Linen Shirt",
                "Tops",
                "A relaxed linen shirt for effortless casual looks.",
                R.drawable.explore_linen_shirt
        ));

        allItems.add(new ExploreAdapter.ExploreItem(
                "Knit Sweater",
                "Tops",
                "A cozy knit sweater for comfortable seasonal outfits.",
                R.drawable.explore_knit_sweater
        ));

        allItems.add(new ExploreAdapter.ExploreItem(
                "Basic Top",
                "Tops",
                "A versatile basic top for minimal everyday outfits.",
                R.drawable.explore_basic_top
        ));

        // BOTTOMS

        allItems.add(new ExploreAdapter.ExploreItem(
                "Wide-Leg Trousers",
                "Bottoms",
                "Elegant wide-leg trousers for a polished appearance.",
                R.drawable.explore_wide_trousers
        ));

        allItems.add(new ExploreAdapter.ExploreItem(
                "Straight Jeans",
                "Bottoms",
                "Classic straight jeans for relaxed daily styling.",
                R.drawable.explore_straight_jeans
        ));

        allItems.add(new ExploreAdapter.ExploreItem(
                "Pleated Skirt",
                "Bottoms",
                "A graceful pleated skirt for versatile looks.",
                R.drawable.explore_pleated_skirt
        ));

        allItems.add(new ExploreAdapter.ExploreItem(
                "Cargo Pants",
                "Bottoms",
                "Modern cargo pants with a casual street-style feel.",
                R.drawable.explore_cargo_pants
        ));

        // DRESSES

        allItems.add(new ExploreAdapter.ExploreItem(
                "Floral Midi Dress",
                "Dresses",
                "A charming floral dress for graceful occasions.",
                R.drawable.explore_floral_midi
        ));

        allItems.add(new ExploreAdapter.ExploreItem(
                "Satin Maxi Dress",
                "Dresses",
                "An elegant satin maxi dress for special moments.",
                R.drawable.explore_satin_maxi
        ));

        allItems.add(new ExploreAdapter.ExploreItem(
                "Shirt Dress",
                "Dresses",
                "A sophisticated shirt dress for effortless styling.",
                R.drawable.explore_shirt_dress
        ));

        allItems.add(new ExploreAdapter.ExploreItem(
                "A-Line Dress",
                "Dresses",
                "A classic A-line dress with a timeless silhouette.",
                R.drawable.explore_a_line_dress
        ));

        // SHOES

        allItems.add(new ExploreAdapter.ExploreItem(
                "White Sneakers",
                "Shoes",
                "Minimal white sneakers for comfortable everyday wear.",
                R.drawable.explore_white_sneakers
        ));

        allItems.add(new ExploreAdapter.ExploreItem(
                "Classic Heels",
                "Shoes",
                "Elegant classic heels for refined outfits.",
                R.drawable.explore_classic_heels
        ));

        allItems.add(new ExploreAdapter.ExploreItem(
                "Ballet Flats",
                "Shoes",
                "Delicate ballet flats for timeless everyday styling.",
                R.drawable.explore_ballet_flats
        ));

        allItems.add(new ExploreAdapter.ExploreItem(
                "Ankle Boots",
                "Shoes",
                "Stylish ankle boots for modern seasonal outfits.",
                R.drawable.explore_ankle_boots
        ));

        // ACCESSORIES

        allItems.add(new ExploreAdapter.ExploreItem(
                "Tote Bag",
                "Accessories",
                "A spacious tote bag for practical everyday elegance.",
                R.drawable.explore_tote_bag
        ));

        allItems.add(new ExploreAdapter.ExploreItem(
                "Shoulder Bag",
                "Accessories",
                "A sophisticated shoulder bag to complete your look.",
                R.drawable.explore_shoulder_bag
        ));

        allItems.add(new ExploreAdapter.ExploreItem(
                "Gold Necklace",
                "Accessories",
                "A delicate gold necklace for a subtle finishing touch.",
                R.drawable.explore_gold_necklace
        ));

        allItems.add(new ExploreAdapter.ExploreItem(
                "Sunglasses",
                "Accessories",
                "Classic sunglasses for a polished fashion statement.",
                R.drawable.explore_sunglasses
        ));
    }

    private void setupCategoryButtons(View view) {

        categoryButtons = new Button[]{
                view.findViewById(R.id.btn_explore_all),
                view.findViewById(R.id.btn_explore_tops),
                view.findViewById(R.id.btn_explore_bottoms),
                view.findViewById(R.id.btn_explore_dresses),
                view.findViewById(R.id.btn_explore_shoes),
                view.findViewById(R.id.btn_explore_accessories)
        };

        for (int i = 0; i < categoryButtons.length; i++) {

            final String category = categories[i];

            categoryButtons[i].setOnClickListener(v -> {

                selectedCategory = category;

                updateCategoryAppearance();
                applyFilters();
            });
        }

        updateCategoryAppearance();
    }

    private void updateCategoryAppearance() {

        if (categoryButtons == null) {
            return;
        }

        for (int i = 0; i < categoryButtons.length; i++) {

            boolean selected =
                    categories[i].equals(selectedCategory);

            int backgroundColor = selected
                    ? R.color.dark_brown
                    : R.color.beige;

            int textColor = selected
                    ? R.color.white
                    : R.color.dark_brown;

            categoryButtons[i].setBackgroundTintList(
                    ContextCompat.getColorStateList(
                            requireContext(),
                            backgroundColor
                    )
            );

            categoryButtons[i].setTextColor(
                    ContextCompat.getColor(
                            requireContext(),
                            textColor
                    )
            );
        }
    }

    private void setupSearch() {

        searchInput.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(
                    CharSequence s,
                    int start,
                    int count,
                    int after) {
            }

            @Override
            public void onTextChanged(
                    CharSequence s,
                    int start,
                    int before,
                    int count) {

                applyFilters();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    private void applyFilters() {

        if (adapter == null || searchInput == null) {
            return;
        }

        String query = searchInput.getText()
                .toString()
                .trim()
                .toLowerCase(Locale.ROOT);

        List<ExploreAdapter.ExploreItem> filteredItems =
                new ArrayList<>();

        for (ExploreAdapter.ExploreItem item : allItems) {

            boolean matchesCategory =
                    selectedCategory.equals("All")
                            || item.category.equalsIgnoreCase(
                            selectedCategory
                    );

            boolean matchesSearch =
                    item.title.toLowerCase(Locale.ROOT).contains(query)
                            || item.category.toLowerCase(Locale.ROOT)
                            .contains(query)
                            || item.description.toLowerCase(Locale.ROOT)
                            .contains(query);

            if (matchesCategory && matchesSearch) {
                filteredItems.add(item);
            }
        }

        adapter.updateItems(filteredItems);

        if (filteredItems.isEmpty()) {

            recyclerView.setVisibility(View.GONE);
            emptyMessage.setVisibility(View.VISIBLE);

        } else {

            recyclerView.setVisibility(View.VISIBLE);
            emptyMessage.setVisibility(View.GONE);
        }
    }
}