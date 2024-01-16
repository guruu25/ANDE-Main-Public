package com.example.ca1.Cart;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.example.ca1.AddFood.Contact;
import com.example.ca1.Cart.CartDatabaseHandler;
import com.example.ca1.Cart.CartRecycleViewActivity;
import com.example.ca1.R;

import java.util.List;

public class addToCart extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_to_cart);



        // Set up button click listeners
        Button listContactsButton = findViewById(R.id.submitButton);
        listContactsButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Start RecycleViewActivity
                Intent intent = new Intent(addToCart.this, CartRecycleViewActivity.class);
                startActivity(intent);
                finish();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh the contact list when the activity is resumed
        refreshContactList();
    }

    private void refreshContactList() {
        CartDatabaseHandler db = new CartDatabaseHandler(this);
        List<com.example.ca1.AddFood.Contact> contacts = db.getAllFood();

        for (Contact cn : contacts) {
            String log = "Id: " + cn.getID() + " ,Name: " + cn.getName();
            // Writing Contacts to log
            Log.d("Contact: ", log);
        }
    }
}
