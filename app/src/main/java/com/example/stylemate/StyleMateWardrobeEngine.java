package com.example.stylemate;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class StyleMateWardrobeEngine {

    private static final String PREF_NAME = "StyleMateWardrobe";
    private static final String ITEMS_KEY = "clothing_items";

    private String lastOutfit = "";

    private static class WardrobeItem {

        String name;
        String category;
        String color;
        String styles;
        String occasions;

        WardrobeItem(
                String name,
                String category,
                String color,
                String styles,
                String occasions
        ) {
            this.name = name;
            this.category = category;
            this.color = color;
            this.styles = styles;
            this.occasions = occasions;
        }
    }

    // Read actual saved wardrobe from SharedPreferences
    private List<WardrobeItem> loadWardrobe(Context context) {

        List<WardrobeItem> items = new ArrayList<>();

        SharedPreferences preferences =
                context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);

        String savedData = preferences.getString(ITEMS_KEY, "[]");

        try {

            JSONArray array = new JSONArray(savedData);

            for (int i = 0; i < array.length(); i++) {

                JSONObject object = array.getJSONObject(i);

                String name = object.optString("name", "");
                String category = object.optString("category", "");
                String color = object.optString("color", "");
                String styles = object.optString("styles", "");
                String occasions = object.optString("occasions", "");

                if (!name.trim().isEmpty()) {

                    items.add(new WardrobeItem(
                            name,
                            category,
                            color,
                            styles,
                            occasions
                    ));
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return items;
    }

    // Main recommendation method
    public String recommendOutfit(
            Context context,
            String requestedStyle,
            String occasion
    ) {

        List<WardrobeItem> wardrobe = loadWardrobe(context);

        if (wardrobe.isEmpty()) {
            return "Your wardrobe is currently empty. Add some clothing items first!";
        }

        requestedStyle = normalize(requestedStyle);
        occasion = normalize(occasion);

        List<WardrobeItem> tops = getCategory(wardrobe, "tops");
        List<WardrobeItem> bottoms = getCategory(wardrobe, "bottoms");
        List<WardrobeItem> dresses = getCategory(wardrobe, "dresses");
        List<WardrobeItem> shoes = getCategory(wardrobe, "shoes");
        List<WardrobeItem> accessories =
                getCategory(wardrobe, "accessories");

        List<WardrobeItem> outfit = new ArrayList<>();

        // Try dress-based outfit first
        WardrobeItem selectedDress =
                getBestItem(dresses, requestedStyle, occasion);

        if (selectedDress != null) {

            outfit.add(selectedDress);

        } else {

            // Otherwise create a top and bottom combination
            WardrobeItem selectedTop =
                    getBestItem(tops, requestedStyle, occasion);

            WardrobeItem selectedBottom =
                    getBestItem(bottoms, requestedStyle, occasion);

            if (selectedTop != null) {
                outfit.add(selectedTop);
            }

            if (selectedBottom != null) {
                outfit.add(selectedBottom);
            }
        }

        if (outfit.isEmpty()) {

            return "I couldn't find suitable outfits in your wardrobe. "
                    + "Try adding tops, bottoms or dresses.";
        }

        // Add matching shoes
        WardrobeItem selectedShoes =
                getBestItem(shoes, requestedStyle, occasion);

        if (selectedShoes != null) {
            outfit.add(selectedShoes);
        }

        // Add an optional accessory
        WardrobeItem selectedAccessory =
                getBestItem(accessories, requestedStyle, occasion);

        if (selectedAccessory != null) {
            outfit.add(selectedAccessory);
        }

        // Avoid suggesting exactly the same outfit consecutively
        String currentOutfit = createOutfitKey(outfit);

        if (currentOutfit.equals(lastOutfit)) {

            Collections.reverse(outfit);

            currentOutfit = createOutfitKey(outfit);
        }

        lastOutfit = currentOutfit;

        return formatRecommendation(
                outfit,
                requestedStyle,
                occasion
        );
    }

    // Filter wardrobe by category
    private List<WardrobeItem> getCategory(
            List<WardrobeItem> wardrobe,
            String category
    ) {

        List<WardrobeItem> result = new ArrayList<>();

        for (WardrobeItem item : wardrobe) {

            if (normalize(item.category).equals(category)) {
                result.add(item);
            }
        }

        return result;
    }

    // Select the most suitable item
    private WardrobeItem getBestItem(
            List<WardrobeItem> items,
            String requestedStyle,
            String occasion
    ) {

        if (items.isEmpty()) {
            return null;
        }

        List<WardrobeItem> sortedItems = new ArrayList<>(items);

        sortedItems.sort(new Comparator<WardrobeItem>() {

            @Override
            public int compare(WardrobeItem first, WardrobeItem second) {

                int firstScore =
                        calculateScore(first, requestedStyle, occasion);

                int secondScore =
                        calculateScore(second, requestedStyle, occasion);

                return Integer.compare(secondScore, firstScore);
            }
        });

        return sortedItems.get(0);
    }

    // Calculate item suitability score
    private int calculateScore(
            WardrobeItem item,
            String requestedStyle,
            String occasion
    ) {

        int score = 0;

        if (!requestedStyle.isEmpty()) {

            if (containsValue(item.styles, requestedStyle)) {
                score += 15;
            }
        }

        if (!occasion.isEmpty()) {

            if (containsValue(item.occasions, occasion)) {
                score += 20;
            }
        }

        if (!item.color.trim().isEmpty()) {
            score += 3;
        }

        return score;
    }

    // Check comma-separated metadata
    private boolean containsValue(String values, String target) {

        if (values == null || values.trim().isEmpty()) {
            return false;
        }

        String[] parts = values.split(",");

        for (String part : parts) {

            if (normalize(part).equals(normalize(target))) {
                return true;
            }
        }

        return false;
    }

    // Generate a key to identify an outfit
    private String createOutfitKey(List<WardrobeItem> outfit) {

        List<String> names = new ArrayList<>();

        for (WardrobeItem item : outfit) {
            names.add(item.name);
        }

        Collections.sort(names);

        return names.toString();
    }

    // Format final chatbot response
    private String formatRecommendation(
            List<WardrobeItem> outfit,
            String requestedStyle,
            String occasion
    ) {

        StringBuilder response = new StringBuilder();

        response.append(
                "Based on your saved wardrobe, here is an outfit suggestion:\n"
        );

        if (!requestedStyle.isEmpty()) {

            response.append("Requested Style: ")
                    .append(capitalize(requestedStyle))
                    .append("\n");
        }

        if (!occasion.isEmpty()) {

            response.append("Occasion: ")
                    .append(capitalize(occasion))
                    .append("\n");
        }

        response.append("\n");

        for (WardrobeItem item : outfit) {

            response.append("- ")
                    .append(item.name);

            if (!item.color.trim().isEmpty()) {

                response.append(" (")
                        .append(item.color)
                        .append(")");
            }

            response.append("\n");
        }

        response.append(
                "\nThis suggestion uses items from your saved wardrobe."
        );

        return response.toString();
    }

    private String normalize(String value) {

        if (value == null) {
            return "";
        }

        return value.trim()
                .toLowerCase(Locale.ROOT)
                .replace("_", " ")
                .replace("-", " ");
    }

    private String capitalize(String value) {

        if (value == null || value.isEmpty()) {
            return "";
        }

        return value.substring(0, 1).toUpperCase(Locale.ROOT)
                + value.substring(1);
    }

    // Get wardrobe summary
    public String getWardrobeSummary(Context context) {

        List<WardrobeItem> wardrobe = loadWardrobe(context);

        if (wardrobe.isEmpty()) {
            return "Your wardrobe is currently empty.";
        }

        StringBuilder response = new StringBuilder();

        response.append("Here is your wardrobe summary:\n\n");

        response.append("Total Items: ")
                .append(wardrobe.size())
                .append("\n\n");

        String[] categories = {
                "Tops",
                "Bottoms",
                "Dresses",
                "Shoes",
                "Accessories"
        };

        for (String category : categories) {

            int count = 0;

            for (WardrobeItem item : wardrobe) {

                if (normalize(item.category)
                        .equals(normalize(category))) {

                    count++;
                }
            }

            response.append(category)
                    .append(": ")
                    .append(count)
                    .append("\n");
        }

        return response.toString();
    }
}