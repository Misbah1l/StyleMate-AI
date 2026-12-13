package com.example.stylemate;

import android.net.Uri;

public class ClothingItem {

    private String name;
    private String category;
    private Uri imageUri;

    private String color;
    private String styles;
    private String occasions;

    // Original constructor - backward compatibility
    public ClothingItem(String name, String category, Uri imageUri) {

        this(name, category, imageUri, "", "", "");
    }

    // Extended constructor
    public ClothingItem(
            String name,
            String category,
            Uri imageUri,
            String color,
            String styles,
            String occasions
    ) {

        this.name = name;
        this.category = category;
        this.imageUri = imageUri;

        this.color = color;
        this.styles = styles;
        this.occasions = occasions;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public Uri getImageUri() {
        return imageUri;
    }

    public String getColor() {
        return color;
    }

    public String getStyles() {
        return styles;
    }

    public String getOccasions() {
        return occasions;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public void setImageUri(Uri imageUri) {
        this.imageUri = imageUri;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public void setStyles(String styles) {
        this.styles = styles;
    }

    public void setOccasions(String occasions) {
        this.occasions = occasions;
    }
}