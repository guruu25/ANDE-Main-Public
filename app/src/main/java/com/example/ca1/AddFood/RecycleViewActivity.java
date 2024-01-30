package com.example.ca1.AddFood;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ca1.AddCategory;
import com.example.ca1.AddInstructions;
import com.example.ca1.R;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class RecycleViewActivity extends AppCompatActivity {
    private RecyclerView mRecyclerView;
    private ArrayList<RecyclerItem> mContacts = new ArrayList<>();
    private DatabaseHandler db;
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
//        mContacts.add(new RecyclerItem(1, "BlueBerry"));
//        mContacts.add(new RecyclerItem(2, "Flour"));
//        mContacts.add(new RecyclerItem(2, "Eggs"));

        setUIRef();
    }

    private void setUIRef() {
        // Reference of RecyclerView
        mRecyclerView = findViewById(R.id.myFoodList);

        // Linear Layout Manager
        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(RecycleViewActivity.this, RecyclerView.VERTICAL, false);

        // Set Layout Manager to RecyclerView
        mRecyclerView.setLayoutManager(linearLayoutManager);

        // Create adapter
        RecyclerItemArrayAdapter myRecyclerViewAdapter = new RecyclerItemArrayAdapter(mContacts, new RecyclerItemArrayAdapter.MyRecyclerViewItemClickListener() {

            // Handling clicks
            @Override
            public void onItemClicked(RecyclerItem contact) {
                Toast.makeText(RecycleViewActivity.this, contact.getContactName(), Toast.LENGTH_SHORT).show();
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
                // Save the list to local storage
                saveListToLocal();

                // Show a message with the data stored in SharedPreferences
                showMessageFromLocalStorage();

                // Navigate to add_instructions.xml
                Intent intent = new Intent(RecycleViewActivity.this, AddCategory.class);
                startActivity(intent);
            }
        });

        // Set OnClickListener for Back Button
        backButtonFood.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Navigate back to add_ingredients.xml
                Intent intent = new Intent(RecycleViewActivity.this, AddIngredients.class);
                startActivity(intent);
            }
        });
    }

    private void bindContactsData() {
        // Fetch contacts from the database
        List<Contact> contacts = db.getAllFood();

        // Convert contacts to RecyclerItems and add to the list
        for (Contact contact : contacts) {
            mContacts.add(new RecyclerItem(contact.getID(), contact.getName()));
        }
    }

    private void saveListToLocal() {
        // Save the list to SharedPreferences
        SharedPreferences preferences = getSharedPreferences("MyListPreferences", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = preferences.edit();

        for (RecyclerItem i : mContacts) {
            Log.d("localStorageBefore", i.getContactName());
        }

        // Iterate through the list and save each item
        for (RecyclerItem item : mContacts) {
            editor.putString("ingredient_" + item.getContactId(), item.getContactName());
        }

        for (RecyclerItem i : mContacts) {
            Log.d("localStorageAfter", i.getContactName());
        }

        // Apply the changes
        editor.apply();
    }

    private void showMessageFromLocalStorage() {
        // Display a Toast message with the data stored in SharedPreferences
        SharedPreferences preferences = getSharedPreferences("MyListPreferences", Context.MODE_PRIVATE);
        Map<String, ?> allEntries = preferences.getAll();

        StringBuilder message = new StringBuilder("Data stored in SharedPreferences:\n");

        for (Map.Entry<String, ?> entry : allEntries.entrySet()) {
            message.append(entry.getKey()).append(": ").append(entry.getValue()).append("\n");
        }

        Toast.makeText(this, message.toString(), Toast.LENGTH_LONG).show();
    }
}
