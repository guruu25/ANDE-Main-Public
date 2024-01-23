package com.example.ca1.AddFood;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.ca1.R;

import java.util.List;

public class AddIngredients extends AppCompatActivity {

    private EditText editTextIngredient;
    private DatabaseHandler db;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_ingredients);

        editTextIngredient = findViewById(R.id.editTextIngredient);
        Button addIngredientButton = findViewById(R.id.addIngredientButton);
        Button submitButton = findViewById(R.id.submitButton);

        db = new DatabaseHandler(this);

        addIngredientButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Add the ingredient to the database
                String ingredientName = editTextIngredient.getText().toString().trim();
                if (!ingredientName.isEmpty()) {
                    db.addFood(new Contact(ingredientName));
                    editTextIngredient.getText().clear();
                    Toast.makeText(AddIngredients.this, "Ingredient added", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(AddIngredients.this, "Please enter an ingredient", Toast.LENGTH_SHORT).show();
                }
                refreshContactList(); // Refresh the displayed list
            }
        });

        submitButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Start RecycleViewActivity
                Intent intent = new Intent(AddIngredients.this, RecycleViewActivity.class);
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
        List<Contact> contacts = db.getAllFood();

        for (Contact cn : contacts) {
            String log = "Id: " + cn.getID() + " ,Name: " + cn.getName();
            // Writing Contacts to log
            Log.d("Contact: ", log);
        }
    }
}
