package com.example.ca1.Cart;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ca1.Cart.CartDatabaseHandler;
import com.example.ca1.Cart.CartRecyclerItem;
import com.example.ca1.Cart.CartRecyclerItemArrayAdapter;
import com.example.ca1.R;
import com.example.ca1.Homepage;

import java.util.ArrayList;
import java.util.List;

public class CartRecycleViewActivity extends AppCompatActivity {
    private RecyclerView mRecyclerView;
    private ArrayList<CartRecyclerItem> mItems = new ArrayList<>();
    private CartDatabaseHandler db;
    private Button btnConfirm;
    private ImageButton backButtonFood;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart_recycle_view);

        db = new CartDatabaseHandler(this);

        // Fetch food data from the database and add to mItems
        // Update the method call
        bindCartFoodData();


        // Add dummy data
//        mItems.add(new CartRecyclerItem(1, "BlueBerry"));
//        mItems.add(new CartRecyclerItem(2, "Flour"));
//        mItems.add(new CartRecyclerItem(3, "Eggs"));

        setUIRef();
    }

    private void setUIRef() {
        // Reference of RecyclerView
        mRecyclerView = findViewById(R.id.myFoodList);

        // Linear Layout Manager
        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(CartRecycleViewActivity.this, RecyclerView.VERTICAL, false);

        // Set Layout Manager to RecyclerView
        mRecyclerView.setLayoutManager(linearLayoutManager);

        // Create adapter
        CartRecyclerItemArrayAdapter myRecyclerViewAdapter = new CartRecyclerItemArrayAdapter(mItems, new CartRecyclerItemArrayAdapter.MyRecyclerViewItemClickListener() {

            // Handling clicks
            @Override
            public void onItemClicked(CartRecyclerItem item) {
                Toast.makeText(CartRecycleViewActivity.this, item.getFoodName(), Toast.LENGTH_SHORT).show();
            }
        });

        // Set adapter to RecyclerView
        mRecyclerView.setAdapter(myRecyclerViewAdapter);

        // Reference of Buttons
        btnConfirm = findViewById(R.id.btnConfirm);
        backButtonFood = findViewById(R.id.backButtonFood);

        Button btnClear = findViewById(R.id.btnClear);
        btnClear.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Handle the click event for btnClear
                clearCartItems();
            }
        });

        // Set OnClickListener for Confirm Button
        btnConfirm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Navigate to add_instructions.xml
                Intent intent = new Intent(CartRecycleViewActivity.this, Homepage.class);
                startActivity(intent);
            }
        });



        // Set OnClickListener for Back Button
        backButtonFood.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Navigate back to add_ingredients.xml
                Intent intent = new Intent(CartRecycleViewActivity.this, addToCart.class);
                startActivity(intent);
            }
        });
    }

    private void bindCartFoodData() {
        // Fetch food items from the database
        List<Contact> contacts = db.getAllFood();

        // Clear the existing list before adding new items
        mItems.clear();

        // Convert food items to RecyclerItems and add to the list
        for (Contact contact : contacts) {
            mItems.add(new CartRecyclerItem(contact.getID(), contact.getName()));
        }
    }

    private void clearCartItems() {
        // Implement the logic to clear cart items from the database and update the UI
        db.clearAllFood();
        bindCartFoodData(); // Refresh the displayed list
        Toast.makeText(CartRecycleViewActivity.this, "Cart cleared", Toast.LENGTH_SHORT).show();
    }
}
