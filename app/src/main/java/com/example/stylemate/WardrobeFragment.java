package com.example.stylemate;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Locale;

public class WardrobeFragment extends Fragment {

    private final ArrayList<ClothingItem> allItems = new ArrayList<>();
    private final ArrayList<ClothingItem> visibleItems = new ArrayList<>();

    private WardrobeAdapter adapter;
    private ActivityResultLauncher<String[]> imagePicker;

    private TextView totalItems, totalCategories, emptyMessage;
    private RecyclerView recyclerView;
    private EditText searchInput;

    private Uri selectedImageUri;
    private String selectedCategory = "All";

    private static final String PREF_NAME = "StyleMateWardrobe";
    private static final String ITEMS_KEY = "clothing_items";

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        imagePicker = registerForActivityResult(
                new ActivityResultContracts.OpenDocument(),
                uri -> {
                    if (uri != null) {
                        selectedImageUri = uri;

                        try {
                            requireContext().getContentResolver()
                                    .takePersistableUriPermission(
                                            uri,
                                            Intent.FLAG_GRANT_READ_URI_PERMISSION
                                    );
                        } catch (SecurityException ignored) {
                        }

                        showClothingDetailsDialog();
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

        return inflater.inflate(
                R.layout.fragment_wardrobe,
                container,
                false
        );
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState) {

        super.onViewCreated(view, savedInstanceState);

        recyclerView = view.findViewById(R.id.rv_wardrobe);
        totalItems = view.findViewById(R.id.tv_total_items);
        totalCategories = view.findViewById(R.id.tv_categories);
        emptyMessage = view.findViewById(R.id.tv_empty_wardrobe);
        searchInput = view.findViewById(R.id.et_search_wardrobe);

        adapter = new WardrobeAdapter(
                visibleItems,
                new WardrobeAdapter.OnItemActionListener() {

                    @Override
                    public void onEdit(ClothingItem item) {
                        editClothingItem(item);
                    }

                    @Override
                    public void onDelete(ClothingItem item) {
                        deleteClothingItem(item);
                    }
                }
        );

        recyclerView.setLayoutManager(
                new GridLayoutManager(requireContext(), 2)
        );

        recyclerView.setAdapter(adapter);

        loadItems();

        Button addButton = view.findViewById(R.id.btn_add_clothing);

        addButton.setOnClickListener(v ->
                imagePicker.launch(new String[]{"image/*"})
        );

        view.findViewById(R.id.btn_all).setOnClickListener(v ->
                filterItems("All")
        );

        view.findViewById(R.id.btn_tops).setOnClickListener(v ->
                filterItems("Tops")
        );

        view.findViewById(R.id.btn_bottoms).setOnClickListener(v ->
                filterItems("Bottoms")
        );

        view.findViewById(R.id.btn_dresses).setOnClickListener(v ->
                filterItems("Dresses")
        );

        view.findViewById(R.id.btn_shoes).setOnClickListener(v ->
                filterItems("Shoes")
        );

        view.findViewById(R.id.btn_accessories).setOnClickListener(v ->
                filterItems("Accessories")
        );

        searchInput.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(
                    CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(
                    CharSequence s, int start, int before, int count) {

                applyFilters();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        filterItems("All");
        updateSummary();
    }

    private LinearLayout createDialogLayout() {

        LinearLayout layout = new LinearLayout(requireContext());
        layout.setOrientation(LinearLayout.VERTICAL);

        int padding = (int) (
                20 * getResources().getDisplayMetrics().density
        );

        layout.setPadding(padding, padding, padding, 0);

        return layout;
    }

    private EditText createInput(String hint) {

        EditText input = new EditText(requireContext());

        input.setHint(hint);
        input.setSingleLine(true);

        return input;
    }

    private void showClothingDetailsDialog() {

        LinearLayout layout = createDialogLayout();

        EditText nameInput = createInput("Clothing name");
        EditText colorInput = createInput("Color (e.g. Black, White, Beige)");
        EditText stylesInput = createInput("Styles (e.g. Casual, Elegant)");
        EditText occasionsInput = createInput(
                "Occasions (e.g. University, Office, Party)"
        );

        layout.addView(nameInput);

        Spinner categorySpinner = createCategorySpinner("Tops");

        layout.addView(categorySpinner);
        layout.addView(colorInput);
        layout.addView(stylesInput);
        layout.addView(occasionsInput);

        ScrollView scrollView = new ScrollView(requireContext());
        scrollView.addView(layout);

        new AlertDialog.Builder(requireContext())
                .setTitle("Add Clothing Item")
                .setMessage("Add details to personalize your AI outfit suggestions.")
                .setView(scrollView)
                .setNegativeButton("Cancel", (dialog, which) -> {
                    selectedImageUri = null;
                })
                .setPositiveButton("Add", (dialog, which) -> {

                    String name = nameInput.getText().toString().trim();

                    if (name.isEmpty()) {
                        name = "Clothing Item";
                    }

                    if (selectedImageUri != null) {

                        ClothingItem item = new ClothingItem(
                                name,
                                categorySpinner.getSelectedItem().toString(),
                                selectedImageUri,
                                colorInput.getText().toString().trim(),
                                stylesInput.getText().toString().trim(),
                                occasionsInput.getText().toString().trim()
                        );

                        allItems.add(item);

                        saveItems();
                        searchInput.setText("");
                        filterItems("All");
                        updateSummary();

                        selectedImageUri = null;
                    }
                })
                .show();
    }

    private Spinner createCategorySpinner(String selectedCategory) {

        Spinner spinner = new Spinner(requireContext());

        String[] categories = {
                "Tops",
                "Bottoms",
                "Dresses",
                "Shoes",
                "Accessories"
        };

        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_spinner_item,
                categories
        );

        spinnerAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinner.setAdapter(spinnerAdapter);

        for (int i = 0; i < categories.length; i++) {

            if (categories[i].equalsIgnoreCase(selectedCategory)) {
                spinner.setSelection(i);
                break;
            }
        }

        return spinner;
    }

    private void editClothingItem(ClothingItem item) {

        LinearLayout layout = createDialogLayout();

        EditText nameInput = createInput("Clothing name");
        nameInput.setText(item.getName());

        EditText colorInput = createInput("Color");
        colorInput.setText(item.getColor());

        EditText stylesInput = createInput("Styles (comma-separated)");
        stylesInput.setText(item.getStyles());

        EditText occasionsInput = createInput("Occasions (comma-separated)");
        occasionsInput.setText(item.getOccasions());

        Spinner categorySpinner = createCategorySpinner(
                item.getCategory()
        );

        layout.addView(nameInput);
        layout.addView(categorySpinner);
        layout.addView(colorInput);
        layout.addView(stylesInput);
        layout.addView(occasionsInput);

        ScrollView scrollView = new ScrollView(requireContext());
        scrollView.addView(layout);

        new AlertDialog.Builder(requireContext())
                .setTitle("Edit Clothing")
                .setView(scrollView)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Save", (dialog, which) -> {

                    String name = nameInput.getText().toString().trim();

                    if (name.isEmpty()) {
                        name = "Clothing Item";
                    }

                    item.setName(name);

                    item.setCategory(
                            categorySpinner.getSelectedItem().toString()
                    );

                    item.setColor(
                            colorInput.getText().toString().trim()
                    );

                    item.setStyles(
                            stylesInput.getText().toString().trim()
                    );

                    item.setOccasions(
                            occasionsInput.getText().toString().trim()
                    );

                    saveItems();
                    searchInput.setText("");
                    filterItems("All");
                    updateSummary();
                })
                .show();
    }

    private void deleteClothingItem(ClothingItem item) {

        new AlertDialog.Builder(requireContext())
                .setTitle("Delete Clothing?")
                .setMessage(
                        "Are you sure you want to remove " +
                                item.getName() +
                                " from your wardrobe?"
                )
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Delete", (dialog, which) -> {

                    allItems.remove(item);

                    saveItems();
                    searchInput.setText("");
                    filterItems("All");
                    updateSummary();
                })
                .show();
    }

    private void saveItems() {

        try {

            JSONArray jsonArray = new JSONArray();

            for (ClothingItem item : allItems) {

                JSONObject object = new JSONObject();

                object.put("name", item.getName());
                object.put("category", item.getCategory());

                object.put(
                        "imageUri",
                        item.getImageUri() == null
                                ? ""
                                : item.getImageUri().toString()
                );

                object.put("color", item.getColor());
                object.put("styles", item.getStyles());
                object.put("occasions", item.getOccasions());

                jsonArray.put(object);
            }

            SharedPreferences preferences =
                    requireContext().getSharedPreferences(
                            PREF_NAME,
                            Context.MODE_PRIVATE
                    );

            preferences.edit()
                    .putString(ITEMS_KEY, jsonArray.toString())
                    .apply();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadItems() {

        allItems.clear();

        SharedPreferences preferences =
                requireContext().getSharedPreferences(
                        PREF_NAME,
                        Context.MODE_PRIVATE
                );

        String savedData = preferences.getString(ITEMS_KEY, "[]");

        try {

            JSONArray jsonArray = new JSONArray(savedData);

            for (int i = 0; i < jsonArray.length(); i++) {

                JSONObject object = jsonArray.getJSONObject(i);

                String name = object.optString("name", "Clothing Item");
                String category = object.optString("category", "Tops");

                Uri imageUri = Uri.parse(
                        object.optString("imageUri", "")
                );

                String color = object.optString("color", "");
                String styles = object.optString("styles", "");
                String occasions = object.optString("occasions", "");

                allItems.add(
                        new ClothingItem(
                                name,
                                category,
                                imageUri,
                                color,
                                styles,
                                occasions
                        )
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void filterItems(String category) {

        selectedCategory = category;
        applyFilters();
    }

    private void applyFilters() {

        visibleItems.clear();

        String query = searchInput.getText()
                .toString()
                .trim()
                .toLowerCase(Locale.ROOT);

        for (ClothingItem item : allItems) {

            boolean matchesCategory =
                    selectedCategory.equals("All") ||
                            item.getCategory().equalsIgnoreCase(selectedCategory);

            boolean matchesSearch =
                    item.getName().toLowerCase(Locale.ROOT).contains(query) ||
                            item.getCategory().toLowerCase(Locale.ROOT).contains(query);

            if (matchesCategory && matchesSearch) {
                visibleItems.add(item);
            }
        }

        adapter.notifyDataSetChanged();

        if (visibleItems.isEmpty()) {

            recyclerView.setVisibility(View.GONE);
            emptyMessage.setVisibility(View.VISIBLE);

            if (allItems.isEmpty()) {

                emptyMessage.setText(
                        "Your wardrobe is waiting for its first piece.\n" +
                                "Tap Add Clothing to get started."
                );

            } else if (!query.isEmpty()) {

                emptyMessage.setText("No matching clothing found.");

            } else {

                emptyMessage.setText("No items found in this category.");
            }

        } else {

            recyclerView.setVisibility(View.VISIBLE);
            emptyMessage.setVisibility(View.GONE);
        }
    }

    private void updateSummary() {

        totalItems.setText(String.valueOf(allItems.size()));

        HashSet<String> categories = new HashSet<>();

        for (ClothingItem item : allItems) {
            categories.add(item.getCategory());
        }

        totalCategories.setText(String.valueOf(categories.size()));
    }
}
