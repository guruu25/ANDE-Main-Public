package com.example.ca1;


public class Feeds {
    private String foodName;
    private String category;
    private double avgRating;
    private int foodImageResId;
    private String description;

    // Constructor
    public Feeds(String foodName, String category, double avgRating, int foodImageResId, String description) {
        this.foodName = foodName;
        this.category = category;
        this.avgRating = avgRating;
        this.foodImageResId = foodImageResId;
        this.description = description;
    }

    // Getters
    public String getFoodName() {
        return foodName;
    }

    public String getCategory() {
        return category;
    }

    public double getAvgRating() {
        return avgRating;
    }

    public int getFoodImageResId() {
        return foodImageResId;
    }

    public String getDescription() {
        return description;
    }

// Setters (if needed)
//
}