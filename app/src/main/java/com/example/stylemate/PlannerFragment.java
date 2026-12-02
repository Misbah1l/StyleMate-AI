package com.example.stylemate;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;

public class PlannerFragment extends Fragment {

    private static final String WARDROBE_PREFS = "StyleMateWardrobe";
    private static final String WARDROBE_KEY = "clothing_items";

    private static final String OUTFIT_PREFS = "StyleMateOutfits";
    private static final String OUTFIT_KEY = "saved_outfits";

    private final ArrayList<ClothingItem> wardrobeItems = new ArrayList<>();
    private final ArrayList<ClothingItem> selectedItems = new ArrayList<>();
    private final ArrayList<Outfit> savedOutfits = new ArrayList<>();

    private RecyclerView wardrobeRecyclerView;
    private PlannerWardrobeAdapter wardrobeAdapter;

    private EditText outfitNameInput;
    private Spinner occasionSpinner;

    private TextView selectedCount;
    private TextView selectedItemsText;
    private TextView wardrobeEmpty;
    private TextView savedEmpty;

    private LinearLayout savedOutfitsContainer;

    private Button saveButton;

    private int editingOutfitIndex = -1;

    private final String[] occasions = {
            "Everyday",
            "Casual",
            "University",
            "Office",
            "Formal",
            "Party",
            "Wedding",
            "Travel",
            "Date Night"
    };

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {

        return inflater.inflate(
                R.layout.fragment_planner,
                container,
                false
        );
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState) {

        super.onViewCreated(view, savedInstanceState);

        outfitNameInput = view.findViewById(R.id.et_outfit_name);
        occasionSpinner = view.findViewById(R.id.spinner_occasion);

        styleOutfitNameInput();

        selectedCount = view.findViewById(
                R.id.tv_planner_selected_count
        );

        selectedItemsText = view.findViewById(
                R.id.tv_planner_selected_items
        );

        wardrobeEmpty = view.findViewById(
                R.id.tv_planner_wardrobe_empty
        );

        savedEmpty = view.findViewById(
                R.id.tv_saved_outfits_empty
        );

        savedOutfitsContainer = view.findViewById(
                R.id.container_saved_outfits
        );

        saveButton = view.findViewById(
                R.id.btn_save_outfit
        );

        wardrobeRecyclerView = view.findViewById(
                R.id.rv_planner_wardrobe
        );

        setupOccasionSpinner();

        wardrobeAdapter = new PlannerWardrobeAdapter();

        wardrobeRecyclerView.setLayoutManager(
                new GridLayoutManager(requireContext(), 2)
        );

        wardrobeRecyclerView.setNestedScrollingEnabled(false);
        wardrobeRecyclerView.setAdapter(wardrobeAdapter);

        loadWardrobe();
        loadSavedOutfits();

        updateSelectedPreview();
        renderSavedOutfits();

        saveButton.setOnClickListener(v -> saveOutfit());

        view.findViewById(R.id.btn_clear_outfit)
                .setOnClickListener(v -> clearSelection());
    }

    // ---------------- OUTFIT NAME STYLING ----------------

    private void styleOutfitNameInput() {

        outfitNameInput.setTextColor(
                Color.parseColor("#3F3028")
        );

        outfitNameInput.setHintTextColor(
                Color.parseColor("#A58B78")
        );

        outfitNameInput.setTextSize(15);

        outfitNameInput.setTypeface(
                Typeface.create("serif", Typeface.NORMAL)
        );

        outfitNameInput.setHighlightColor(
                Color.parseColor("#D8C5B5")
        );
    }

    // ---------------- OCCASION DROPDOWN ----------------

    private void setupOccasionSpinner() {

        ArrayAdapter<String> adapter = new ArrayAdapter<String>(
                requireContext(),
                android.R.layout.simple_spinner_item,
                occasions
        ) {

            @NonNull
            @Override
            public View getView(
                    int position,
                    @Nullable View convertView,
                    @NonNull ViewGroup parent) {

                TextView selectedView = createOccasionTextView();

                selectedView.setText(getItem(position));

                selectedView.setTypeface(
                        Typeface.create("serif", Typeface.BOLD)
                );

                selectedView.setTextSize(14);

                selectedView.setTextColor(
                        Color.parseColor("#4B382D")
                );

                selectedView.setBackgroundColor(Color.TRANSPARENT);

                return selectedView;
            }

            @NonNull
            @Override
            public View getDropDownView(
                    int position,
                    @Nullable View convertView,
                    @NonNull ViewGroup parent) {

                TextView optionView = createOccasionTextView();

                optionView.setText(getItem(position));
                optionView.setTextSize(15);

                boolean isSelected =
                        position == occasionSpinner.getSelectedItemPosition();

                if (isSelected) {

                    optionView.setTypeface(
                            Typeface.create("serif", Typeface.BOLD)
                    );

                    optionView.setTextColor(
                            Color.parseColor("#4B382D")
                    );

                    optionView.setBackgroundColor(
                            Color.parseColor("#E9DFD2")
                    );

                } else {

                    optionView.setTypeface(
                            Typeface.create("serif", Typeface.NORMAL)
                    );

                    optionView.setTextColor(
                            Color.parseColor("#6B5143")
                    );

                    optionView.setBackgroundColor(Color.WHITE);
                }

                return optionView;
            }
        };

        occasionSpinner.setAdapter(adapter);
    }

    private TextView createOccasionTextView() {

        TextView textView = new TextView(requireContext());

        textView.setGravity(Gravity.CENTER_VERTICAL);

        textView.setPadding(
                dp(14),
                dp(12),
                dp(14),
                dp(12)
        );

        textView.setTextColor(
                Color.parseColor("#4B382D")
        );

        textView.setTypeface(
                Typeface.create("serif", Typeface.NORMAL)
        );

        return textView;
    }

    // ---------------- WARDROBE ----------------

    private void loadWardrobe() {

        wardrobeItems.clear();

        SharedPreferences preferences =
                requireContext().getSharedPreferences(
                        WARDROBE_PREFS,
                        Context.MODE_PRIVATE
                );

        String savedData = preferences.getString(
                WARDROBE_KEY,
                "[]"
        );

        try {

            JSONArray array = new JSONArray(savedData);

            for (int i = 0; i < array.length(); i++) {

                JSONObject object = array.getJSONObject(i);

                String name = object.optString(
                        "name",
                        "Clothing Item"
                );

                String category = object.optString(
                        "category",
                        "Other"
                );

                String uriString = object.optString(
                        "imageUri",
                        ""
                );

                Uri imageUri = null;

                if (!uriString.isEmpty()) {
                    imageUri = Uri.parse(uriString);
                }

                wardrobeItems.add(
                        new ClothingItem(
                                name,
                                category,
                                imageUri
                        )
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        wardrobeAdapter.notifyDataSetChanged();

        wardrobeEmpty.setVisibility(
                wardrobeItems.isEmpty()
                        ? View.VISIBLE
                        : View.GONE
        );

        wardrobeRecyclerView.setVisibility(
                wardrobeItems.isEmpty()
                        ? View.GONE
                        : View.VISIBLE
        );
    }

    private boolean isSelected(ClothingItem item) {

        for (ClothingItem selected : selectedItems) {

            if (sameItem(selected, item)) {
                return true;
            }
        }

        return false;
    }

    private boolean sameItem(
            ClothingItem first,
            ClothingItem second) {

        if (first == null || second == null) {
            return false;
        }

        String firstUri = first.getImageUri() == null
                ? ""
                : first.getImageUri().toString();

        String secondUri = second.getImageUri() == null
                ? ""
                : second.getImageUri().toString();

        return first.getName().equals(second.getName())
                && first.getCategory().equals(second.getCategory())
                && firstUri.equals(secondUri);
    }

    private void toggleItem(ClothingItem item) {

        if (isSelected(item)) {

            for (int i = 0; i < selectedItems.size(); i++) {

                if (sameItem(selectedItems.get(i), item)) {
                    selectedItems.remove(i);
                    break;
                }
            }

        } else {

            selectedItems.add(item);
        }

        wardrobeAdapter.notifyDataSetChanged();

        updateSelectedPreview();
    }

    // ---------------- OUTFIT PREVIEW ----------------

    private void updateSelectedPreview() {

        int count = selectedItems.size();

        if (count == 0) {

            selectedCount.setText("No items selected");

            selectedItemsText.setText(
                    "Select clothing from your wardrobe to build your look."
            );

            return;
        }

        selectedCount.setText(
                count + (count == 1
                        ? " item selected"
                        : " items selected")
        );

        StringBuilder builder = new StringBuilder();

        for (ClothingItem item : selectedItems) {

            builder.append("• ")
                    .append(item.getName())
                    .append("  —  ")
                    .append(item.getCategory())
                    .append("\n");
        }

        selectedItemsText.setText(
                builder.toString().trim()
        );
    }

    private void clearSelection() {

        selectedItems.clear();

        editingOutfitIndex = -1;

        outfitNameInput.setText("");

        occasionSpinner.setSelection(0);

        saveButton.setText("Save Outfit");

        wardrobeAdapter.notifyDataSetChanged();

        updateSelectedPreview();

        Toast.makeText(
                requireContext(),
                "Selection cleared",
                Toast.LENGTH_SHORT
        ).show();
    }

    // ---------------- SAVE OUTFIT ----------------

    private void saveOutfit() {

        if (selectedItems.isEmpty()) {

            Toast.makeText(
                    requireContext(),
                    "Please select at least one clothing item.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        String name = outfitNameInput.getText()
                .toString()
                .trim();

        if (name.isEmpty()) {
            name = "My Outfit " + (savedOutfits.size() + 1);
        }

        String occasion = occasionSpinner
                .getSelectedItem()
                .toString();

        Outfit outfit = new Outfit(
                name,
                occasion,
                new ArrayList<>(selectedItems)
        );

        if (editingOutfitIndex >= 0
                && editingOutfitIndex < savedOutfits.size()) {

            savedOutfits.set(
                    editingOutfitIndex,
                    outfit
            );

            Toast.makeText(
                    requireContext(),
                    "Outfit updated",
                    Toast.LENGTH_SHORT
            ).show();

        } else {

            savedOutfits.add(outfit);

            Toast.makeText(
                    requireContext(),
                    "Outfit saved",
                    Toast.LENGTH_SHORT
            ).show();
        }

        saveSavedOutfits();

        renderSavedOutfits();

        editingOutfitIndex = -1;

        saveButton.setText("Save Outfit");

        outfitNameInput.setText("");
    }

    // ---------------- LOCAL STORAGE ----------------

    private void saveSavedOutfits() {

        try {

            JSONArray array = new JSONArray();

            for (Outfit outfit : savedOutfits) {

                JSONObject object = new JSONObject();

                object.put("name", outfit.name);
                object.put("occasion", outfit.occasion);

                JSONArray itemsArray = new JSONArray();

                for (ClothingItem item : outfit.items) {

                    JSONObject itemObject = new JSONObject();

                    itemObject.put(
                            "name",
                            item.getName()
                    );

                    itemObject.put(
                            "category",
                            item.getCategory()
                    );

                    itemObject.put(
                            "imageUri",
                            item.getImageUri() == null
                                    ? ""
                                    : item.getImageUri().toString()
                    );

                    itemsArray.put(itemObject);
                }

                object.put("items", itemsArray);

                array.put(object);
            }

            SharedPreferences preferences =
                    requireContext().getSharedPreferences(
                            OUTFIT_PREFS,
                            Context.MODE_PRIVATE
                    );

            preferences.edit()
                    .putString(OUTFIT_KEY, array.toString())
                    .apply();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadSavedOutfits() {

        savedOutfits.clear();

        SharedPreferences preferences =
                requireContext().getSharedPreferences(
                        OUTFIT_PREFS,
                        Context.MODE_PRIVATE
                );

        String savedData = preferences.getString(
                OUTFIT_KEY,
                "[]"
        );

        try {

            JSONArray array = new JSONArray(savedData);

            for (int i = 0; i < array.length(); i++) {

                JSONObject object = array.getJSONObject(i);

                String name = object.optString(
                        "name",
                        "My Outfit"
                );

                String occasion = object.optString(
                        "occasion",
                        "Everyday"
                );

                JSONArray itemsArray = object.optJSONArray(
                        "items"
                );

                ArrayList<ClothingItem> items =
                        new ArrayList<>();

                if (itemsArray != null) {

                    for (int j = 0; j < itemsArray.length(); j++) {

                        JSONObject itemObject =
                                itemsArray.getJSONObject(j);

                        String itemName = itemObject.optString(
                                "name",
                                "Clothing Item"
                        );

                        String category = itemObject.optString(
                                "category",
                                "Other"
                        );

                        String uriString = itemObject.optString(
                                "imageUri",
                                ""
                        );

                        Uri imageUri = null;

                        if (!uriString.isEmpty()) {
                            imageUri = Uri.parse(uriString);
                        }

                        items.add(
                                new ClothingItem(
                                        itemName,
                                        category,
                                        imageUri
                                )
                        );
                    }
                }

                savedOutfits.add(
                        new Outfit(
                                name,
                                occasion,
                                items
                        )
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ---------------- SAVED OUTFITS UI ----------------

    private void renderSavedOutfits() {

        savedOutfitsContainer.removeAllViews();

        savedEmpty.setVisibility(
                savedOutfits.isEmpty()
                        ? View.VISIBLE
                        : View.GONE
        );

        for (int i = 0; i < savedOutfits.size(); i++) {

            final int index = i;

            Outfit outfit = savedOutfits.get(i);

            LinearLayout card = new LinearLayout(
                    requireContext()
            );

            card.setOrientation(
                    LinearLayout.VERTICAL
            );

            card.setPadding(
                    dp(16),
                    dp(16),
                    dp(16),
                    dp(14)
            );

            card.setBackground(
                    roundedBackground(
                            Color.WHITE,
                            dp(16),
                            Color.parseColor("#E9DFD2")
                    )
            );

            LinearLayout.LayoutParams cardParams =
                    new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                    );

            cardParams.bottomMargin = dp(12);

            card.setLayoutParams(cardParams);

            TextView title = new TextView(
                    requireContext()
            );

            title.setText(outfit.name);

            title.setTextColor(
                    Color.parseColor("#24211F")
            );

            title.setTextSize(18);

            title.setTypeface(
                    Typeface.SERIF,
                    Typeface.BOLD
            );

            card.addView(title);

            TextView occasion = new TextView(
                    requireContext()
            );

            occasion.setText(
                    outfit.occasion
                            + "  •  "
                            + outfit.items.size()
                            + (outfit.items.size() == 1
                            ? " item"
                            : " items")
            );

            occasion.setTextColor(
                    Color.parseColor("#A58B78")
            );

            occasion.setTextSize(12);

            LinearLayout.LayoutParams occasionParams =
                    new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.WRAP_CONTENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                    );

            occasionParams.topMargin = dp(5);

            card.addView(
                    occasion,
                    occasionParams
            );

            TextView itemNames = new TextView(
                    requireContext()
            );

            StringBuilder names = new StringBuilder();

            for (ClothingItem item : outfit.items) {

                if (names.length() > 0) {
                    names.append("  •  ");
                }

                names.append(item.getName());
            }

            itemNames.setText(names.toString());

            itemNames.setTextColor(
                    Color.parseColor("#6B5143")
            );

            itemNames.setTextSize(13);

            itemNames.setMaxLines(3);

            LinearLayout.LayoutParams namesParams =
                    new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                    );

            namesParams.topMargin = dp(10);

            card.addView(
                    itemNames,
                    namesParams
            );

            LinearLayout actions = new LinearLayout(
                    requireContext()
            );

            actions.setOrientation(
                    LinearLayout.HORIZONTAL
            );

            actions.setGravity(
                    Gravity.END
            );

            LinearLayout.LayoutParams actionsParams =
                    new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                    );

            actionsParams.topMargin = dp(12);

            Button editButton = createActionButton(
                    "Edit",
                    "#E9DFD2",
                    "#6B5143"
            );

            Button deleteButton = createActionButton(
                    "Delete",
                    "#F3E8E2",
                    "#6B5143"
            );

            actions.addView(editButton);

            LinearLayout.LayoutParams deleteParams =
                    new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.WRAP_CONTENT,
                            dp(42)
                    );

            deleteParams.leftMargin = dp(8);

            actions.addView(
                    deleteButton,
                    deleteParams
            );

            card.addView(
                    actions,
                    actionsParams
            );

            editButton.setOnClickListener(v ->
                    editOutfit(index)
            );

            deleteButton.setOnClickListener(v ->
                    deleteOutfit(index)
            );

            savedOutfitsContainer.addView(card);
        }
    }

    private Button createActionButton(
            String text,
            String backgroundColor,
            String textColor) {

        Button button = new Button(
                requireContext()
        );

        button.setText(text);
        button.setAllCaps(false);
        button.setTextSize(13);
        button.setTypeface(null, Typeface.BOLD);

        button.setTextColor(
                Color.parseColor(textColor)
        );

        button.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(
                        Color.parseColor(backgroundColor)
                )
        );

        button.setMinWidth(dp(82));
        button.setMinimumHeight(dp(42));

        return button;
    }

    // ---------------- EDIT / DELETE ----------------

    private void editOutfit(int index) {

        if (index < 0 || index >= savedOutfits.size()) {
            return;
        }

        Outfit outfit = savedOutfits.get(index);

        editingOutfitIndex = index;

        outfitNameInput.setText(outfit.name);

        int occasionIndex = 0;

        for (int i = 0; i < occasions.length; i++) {

            if (occasions[i].equalsIgnoreCase(
                    outfit.occasion
            )) {
                occasionIndex = i;
                break;
            }
        }

        occasionSpinner.setSelection(occasionIndex);

        selectedItems.clear();

        for (ClothingItem savedItem : outfit.items) {

            for (ClothingItem wardrobeItem : wardrobeItems) {

                if (sameItem(savedItem, wardrobeItem)) {

                    selectedItems.add(
                            wardrobeItem
                    );

                    break;
                }
            }
        }

        wardrobeAdapter.notifyDataSetChanged();

        updateSelectedPreview();

        saveButton.setText("Update Outfit");

        Toast.makeText(
                requireContext(),
                "Edit your outfit and press Update Outfit",
                Toast.LENGTH_LONG
        ).show();
    }

    private void deleteOutfit(int index) {

        if (index < 0 || index >= savedOutfits.size()) {
            return;
        }

        savedOutfits.remove(index);

        saveSavedOutfits();

        renderSavedOutfits();

        if (editingOutfitIndex == index) {
            clearSelection();
        } else if (editingOutfitIndex > index) {
            editingOutfitIndex--;
        }

        Toast.makeText(
                requireContext(),
                "Outfit deleted",
                Toast.LENGTH_SHORT
        ).show();
    }

    // ---------------- UI HELPERS ----------------

    private int dp(float value) {

        return (int) (
                value * getResources()
                        .getDisplayMetrics()
                        .density
        );
    }

    private GradientDrawable roundedBackground(
            int color,
            float radius,
            int strokeColor) {

        GradientDrawable drawable =
                new GradientDrawable();

        drawable.setColor(color);

        drawable.setCornerRadius(radius);

        drawable.setStroke(
                dp(1),
                strokeColor
        );

        return drawable;
    }

    // ---------------- OUTFIT MODEL ----------------

    private static class Outfit {

        String name;
        String occasion;
        ArrayList<ClothingItem> items;

        Outfit(
                String name,
                String occasion,
                ArrayList<ClothingItem> items) {

            this.name = name;
            this.occasion = occasion;
            this.items = items;
        }
    }

    // ---------------- WARDROBE SELECTOR ADAPTER ----------------

    private class PlannerWardrobeAdapter
            extends RecyclerView.Adapter<PlannerWardrobeAdapter.ItemViewHolder> {

        @NonNull
        @Override
        public ItemViewHolder onCreateViewHolder(
                @NonNull ViewGroup parent,
                int viewType) {

            LinearLayout card = new LinearLayout(
                    parent.getContext()
            );

            card.setOrientation(
                    LinearLayout.VERTICAL
            );

            card.setPadding(
                    dp(10),
                    dp(10),
                    dp(10),
                    dp(12)
            );

            card.setBackground(
                    roundedBackground(
                            Color.WHITE,
                            dp(14),
                            Color.parseColor("#E9DFD2")
                    )
            );

            RecyclerView.LayoutParams params =
                    new RecyclerView.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                    );

            params.setMargins(
                    dp(4),
                    dp(4),
                    dp(4),
                    dp(8)
            );

            card.setLayoutParams(params);

            ImageView image = new ImageView(
                    parent.getContext()
            );

            image.setScaleType(
                    ImageView.ScaleType.FIT_CENTER
            );

            image.setBackgroundColor(
                    Color.parseColor("#F8F5F0")
            );

            card.addView(
                    image,
                    new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            dp(125)
                    )
            );

            TextView name = new TextView(
                    parent.getContext()
            );

            name.setTextColor(
                    Color.parseColor("#24211F")
            );

            name.setTextSize(13);

            name.setTypeface(
                    null,
                    Typeface.BOLD
            );

            name.setMaxLines(2);

            LinearLayout.LayoutParams nameParams =
                    new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                    );

            nameParams.topMargin = dp(10);

            card.addView(
                    name,
                    nameParams
            );

            TextView category = new TextView(
                    parent.getContext()
            );

            category.setTextColor(
                    Color.parseColor("#A58B78")
            );

            category.setTextSize(11);

            LinearLayout.LayoutParams categoryParams =
                    new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                    );

            categoryParams.topMargin = dp(4);

            card.addView(
                    category,
                    categoryParams
            );

            TextView selection = new TextView(
                    parent.getContext()
            );

            selection.setGravity(
                    Gravity.CENTER
            );

            selection.setTextSize(11);

            selection.setTypeface(
                    null,
                    Typeface.BOLD
            );

            selection.setPadding(
                    dp(6),
                    dp(7),
                    dp(6),
                    dp(7)
            );

            LinearLayout.LayoutParams selectionParams =
                    new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                    );

            selectionParams.topMargin = dp(9);

            card.addView(
                    selection,
                    selectionParams
            );

            return new ItemViewHolder(
                    card,
                    image,
                    name,
                    category,
                    selection
            );
        }

        @Override
        public void onBindViewHolder(
                @NonNull ItemViewHolder holder,
                int position) {

            ClothingItem item =
                    wardrobeItems.get(position);

            boolean selected = isSelected(item);

            holder.name.setText(
                    item.getName()
            );

            holder.category.setText(
                    item.getCategory()
            );

            if (item.getImageUri() != null) {

                try {
                    holder.image.setImageURI(
                            item.getImageUri()
                    );
                } catch (Exception e) {
                    holder.image.setImageDrawable(null);
                }

            } else {

                holder.image.setImageDrawable(null);
            }

            if (selected) {

                holder.selection.setText(
                        "✓  SELECTED"
                );

                holder.selection.setTextColor(
                        Color.WHITE
                );

                holder.selection.setBackground(
                        roundedBackground(
                                Color.parseColor("#6B5143"),
                                dp(9),
                                Color.parseColor("#6B5143")
                        )
                );

                holder.card.setBackground(
                        roundedBackground(
                                Color.parseColor("#F3E8E2"),
                                dp(14),
                                Color.parseColor("#A58B78")
                        )
                );

            } else {

                holder.selection.setText(
                        "+  ADD TO OUTFIT"
                );

                holder.selection.setTextColor(
                        Color.parseColor("#6B5143")
                );

                holder.selection.setBackground(
                        roundedBackground(
                                Color.parseColor("#F8F5F0"),
                                dp(9),
                                Color.parseColor("#E9DFD2")
                        )
                );

                holder.card.setBackground(
                        roundedBackground(
                                Color.WHITE,
                                dp(14),
                                Color.parseColor("#E9DFD2")
                        )
                );
            }

            holder.card.setOnClickListener(v ->
                    toggleItem(item)
            );
        }

        @Override
        public int getItemCount() {
            return wardrobeItems.size();
        }

        class ItemViewHolder extends RecyclerView.ViewHolder {

            LinearLayout card;
            ImageView image;
            TextView name;
            TextView category;
            TextView selection;

            ItemViewHolder(
                    @NonNull View itemView,
                    ImageView image,
                    TextView name,
                    TextView category,
                    TextView selection) {

                super(itemView);

                card = (LinearLayout) itemView;

                this.image = image;
                this.name = name;
                this.category = category;
                this.selection = selection;
            }
        }
    }
}