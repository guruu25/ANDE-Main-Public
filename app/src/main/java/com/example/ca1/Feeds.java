package com.example.ca1;


public class Feeds {
    private String foodName;
    private String category;
    private double avgRating;
    private String imageUrl;
    private String description;
    private String documentId;

    // Constructor
    public Feeds(String foodName, String category, double avgRating, String imageUrl, String description,String documentId) {
        this.foodName = foodName;
        this.category = category;
        this.avgRating = avgRating;
        this.imageUrl = imageUrl;
        this.description = description;
        this.documentId=documentId;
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

    public String getImageUrl() {
        return imageUrl;
    }

    public String getDescription() {
        return description;
    }

    public String getDocumentId() { return documentId; }
}