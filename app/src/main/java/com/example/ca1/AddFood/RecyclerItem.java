package com.example.ca1.AddFood;

public class RecyclerItem {
    private int foodId; // Unique identifier for contact
    private String foodName;

    public RecyclerItem(int foodId, String foodName) {
        this.foodId = foodId;
        this.foodName = foodName;
    }

    public int getContactId() {
        return foodId;
    }

    public String getContactName() {
        return foodName;
    }
}
