package com.example.ca1;

public class Favourite {
    private String foodName;
    private String description;
    private double avgRating;
    private String foodImg;
    private String categoryName, savedRecipeId;

    public Favourite() {
        // Firestore requires a no-arg constructor
    }

    // Getters and setters
    public String getFoodName() {
        return foodName;
    }

    public void setFoodName(String foodName) {
        this.foodName = foodName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public double getAvgRating() {
        return avgRating;
    }

    public void setAvgRating(double avgRating) {
        this.avgRating = avgRating;
    }

    public String getFoodImg() {
        return foodImg;
    }

    public void setFoodImg(String foodImg) {
        this.foodImg = foodImg;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getSavedRecipeId() {
        ;
        return savedRecipeId;
    }

    public void setSavedRecipeId(String savedRecipeId) {
        this.savedRecipeId = savedRecipeId; // Add this setter method
    }
}
