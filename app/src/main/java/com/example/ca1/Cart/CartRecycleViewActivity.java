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

import com.example.ca1.AddFood.AddIngredients;
import com.example.ca1.AddFood.Contact;
import com.example.ca1.AddFood.DatabaseHandler;
import com.example.ca1.AddFood.RecyclerItem;
import com.example.ca1.AddFood.RecyclerItemArrayAdapter;
import com.example.ca1.AddInstructions;
import com.example.ca1.R;

import java.util.ArrayList;
import java.util.List;

public class CartRecycleViewActivity extends AppCompatActivity {
    private RecyclerView mRecyclerView;
    private ArrayList<com.example.ca1.AddFood.RecyclerItem> mContacts = new ArrayList<>();
    private com.example.ca1.AddFood.DatabaseHandler db;
    private Button btnConfirm;
    private ImageButton backButtonFood;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recycle_view);

        db = new DatabaseHandler(this);

        // Fetch contacts data from the database and add to mContacts
        bindContactsData();

        // Add dummy data
        mContacts.add(new com.example.ca1.AddFood.RecyclerItem(1, "BlueBerry"));
        mContacts.add(new com.example.ca1.AddFood.RecyclerItem(2, "Flour"));
        mContacts.add(new com.example.ca1.AddFood.RecyclerItem(2, "Eggs"));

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
        com.example.ca1.AddFood.RecyclerItemArrayAdapter myRecyclerViewAdapter = new com.example.ca1.AddFood.RecyclerItemArrayAdapter(mContacts, new RecyclerItemArrayAdapter.MyRecyclerViewItemClickListener() {

            // Handling clicks
            @Override
            public void onItemClicked(com.example.ca1.AddFood.RecyclerItem contact) {
                Toast.makeText(CartRecycleViewActivity.this, contact.getContactName(), Toast.LENGTH_SHORT).show();
            }
        });

        // Set adapter to RecyclerView
        mRecyclerView.setAdapter(myRecyclerViewAdapter);

        // Reference of Buttons
        btnConfirm = findViewById(R.id.btnConfirm);
        backButtonFood = findViewById(R.id.backButtonFood);

        // Set OnClickListener for Confirm Button
        btnConfirm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Navigate to add_instructions.xml
                Intent intent = new Intent(CartRecycleViewActivity.this, AddInstructions.class);
                startActivity(intent);
            }
        });

        // Set OnClickListener for Back Button
        backButtonFood.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Navigate back to add_ingredients.xml
                Intent intent = new Intent(CartRecycleViewActivity.this, AddIngredients.class);
                startActivity(intent);
            }
        });
    }

    private void bindContactsData() {
        // Fetch contacts from the database
        List<com.example.ca1.AddFood.Contact> contacts = db.getAllFood();

        // Convert contacts to RecyclerItems and add to the list
        for (Contact contact : contacts) {
            mContacts.add(new RecyclerItem(contact.getID(), contact.getName()));
        }
    }
}
