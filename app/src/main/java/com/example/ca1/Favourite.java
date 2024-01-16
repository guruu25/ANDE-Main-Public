package com.example.ca1;


public class Favourite {
    private String foodName;
    private String description;
    private String category;
    private double avgRating;
    private int foodImage; // Resource ID for the image

    // Constructor
    public Favourite(String foodName, String description, String category, double avgRating, int foodImage) {
        this.foodName = foodName;
        this.description = description;
        this.category = category;
        this.avgRating = avgRating;
        this.foodImage = foodImage;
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

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public double getAvgRating() {
        return avgRating;
    }

    public void setAvgRating(double avgRating) {
        this.avgRating = avgRating;
    }

    public int getFoodImage() {
        return foodImage;
    }

    public void setFoodImage(int foodImage) {
        this.foodImage = foodImage;
    }
}
