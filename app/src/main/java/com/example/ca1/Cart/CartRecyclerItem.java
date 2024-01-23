package com.example.ca1.Cart;

public class CartRecyclerItem {
    private int foodId; // Unique identifier for food
    private String foodName;

    public CartRecyclerItem(int foodId, String foodName) {
        this.foodId = foodId;
        this.foodName = foodName;
    }

    public int getFoodId() {
        return foodId;
    }

    public String getFoodName() {
        return foodName;
    }
}
