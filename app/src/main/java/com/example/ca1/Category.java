package com.example.ca1;

public class Category {
    private String name;
    private int imageResId;

    private String docId;

    // Update the constructor to include the image resource ID
    public Category(String name, int imageResId, String docId) {
        this.name = name;
        this.imageResId = imageResId;
        this.docId = docId;
    }

    public String getName() {
        return name;
    }

    // Getter for the image resource ID
    public int getImageResId() {
        return imageResId;
    }

    public String getDocId() {
        return docId;
    }

}
