package com.example.ca1.Cart;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.ca1.Homepage;
import com.example.ca1.R;

import java.util.List;

public class addToCart extends AppCompatActivity {

    private EditText editTextCartItem;
    private CartDatabaseHandler db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_to_cart);

        editTextCartItem = findViewById(R.id.editTextCartItem);
        Button addCartItemButton = findViewById(R.id.addCartItemButton);
        Button viewCartButton = findViewById(R.id.viewCartButton);
        ImageButton backButton = findViewById(R.id.backButtonFood);

        db = new CartDatabaseHandler(this);

        addCartItemButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Add the item to the cart
                String cartItemName = editTextCartItem.getText().toString().trim();
                if (!cartItemName.isEmpty()) {
                    db.addFoodToBuy(new Contact(cartItemName));
                    editTextCartItem.getText().clear();
                    Toast.makeText(addToCart.this, "Item added to cart", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(addToCart.this, "Please enter an item", Toast.LENGTH_SHORT).show();
                }
                refreshContactList(); // Refresh the displayed list
            }
        });

        viewCartButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Start CartRecycleViewActivity to view the cart
                Intent intent = new Intent(addToCart.this, CartRecycleViewActivity.class);
                startActivity(intent);
            }
        });

        backButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Start CartRecycleViewActivity to view the cart
                Intent intent = new Intent(addToCart.this, Homepage.class);
                startActivity(intent);
            }
        });
    }


    @Override
    protected void onResume() {
        super.onResume();
        // Refresh the cart item list when the activity is resumed
        refreshContactList();
    }

    private void refreshContactList() {
        List<Contact> cartItems = db.getAllFood();

        for (Contact cn : cartItems) {
            String log = "Id: " + cn.getID() + " ,Name: " + cn.getName();
            // Writing Cart Items to log
            Log.d("CartItem: ", log);
        }
    }
}
