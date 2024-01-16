package com.example.ca1;

public class Category {
    private String name;
    private int imageResId; // Drawable resource ID for the background image

    // Update the constructor to include the image resource ID
    public Category(String name, int imageResId) {
        this.name = name;
        this.imageResId = imageResId;
    }

    public String getName() {
        return name;
    }

    // Getter for the image resource ID
    public int getImageResId() {
        return imageResId;
    }
}
