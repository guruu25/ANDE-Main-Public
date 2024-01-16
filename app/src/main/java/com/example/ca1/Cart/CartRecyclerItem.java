package com.example.ca1.Cart;

public class CartRecyclerItem {
    private int foodId; // Unique identifier for contact
    private String foodName;

    public CartRecyclerItem(int foodId, String foodName) {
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
