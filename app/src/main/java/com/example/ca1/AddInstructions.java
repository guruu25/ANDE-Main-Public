package com.example.ca1;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

//import com.example.ca1.AddFood.Recipe;
import com.example.ca1.AddFood.RecycleViewActivity;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;
//import com.google.firebase.database.DatabaseReference;
//import com.google.firebase.database.FirebaseDatabase;

public class AddInstructions extends AppCompatActivity {

    private EditText editTextInstructions;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_instructions);

        editTextInstructions = findViewById(R.id.userInstructionsEditText);

        ImageButton btnBack = findViewById(R.id.backButtonInstructions);
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Navigate back to RecycleViewActivity
                Intent intent = new Intent(AddInstructions.this, RecycleViewActivity.class);
                startActivity(intent);
            }
        });

        Button postButton = findViewById(R.id.postButton);

        // Set OnClickListener for the Post button
        postButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Get the instructions entered by the user
                String instructions = editTextInstructions.getText().toString();

                // Save instructions to local storage
                saveToLocalStorage("instructions", instructions);

                // Upload all data to Firebase
                addRecipeToFirebase();

                // Create an Intent to navigate back to the homepage
                Intent intent = new Intent(AddInstructions.this, Homepage.class);
                startActivity(intent);

                // Finish the current activity to remove it from the back stack
                finish();
            }
        });

        // Set Enter key listener for the EditText
        editTextInstructions.setOnEditorActionListener(new EditText.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int actionId, KeyEvent keyEvent) {
                if (actionId == EditorInfo.IME_ACTION_DONE || (keyEvent != null && keyEvent.getKeyCode() == KeyEvent.KEYCODE_ENTER)) {
                    // Append a new line character when Enter key is pressed
                    editTextInstructions.append("\n");
                    return true;
                }
                return false;
            }
        });
    }

    private void saveToLocalStorage(String key, String value) {
        // Save data to SharedPreferences
        SharedPreferences preferences = getSharedPreferences("MyRecipePreferences", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = preferences.edit();
        editor.putString(key, value);
        editor.apply();
    }



    private void addRecipeToFirebase() {
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        // Retrieve data from MyListPreferences
        String myListData = getMyListData();

        // Retrieve data from MyRecipePreferences
        String myRecipeData = getMyRecipeData();

        // Concatenate data from both preferences
        String concatenatedData = myListData + myRecipeData;

        // Log the concatenated data
        Log.d("ConcatenatedData", concatenatedData);

        // Create a new recipe in the "recipes" collection
        DocumentReference newRecipeRef = db.collection("recipes").document();

        // Create a new recipe item with the concatenated data
        Map<String, Object> recipeData = new HashMap<>();
        recipeData.put("concatenatedData", concatenatedData);

        // Add the new item to the recipes collection
        newRecipeRef.set(recipeData)
                .addOnSuccessListener(aVoid -> {
                    // Successfully added to the recipes collection
                    // You can add any further actions or navigate to another screen
                    Log.d("AddToRecipes", "Recipe added successfully");
                })
                .addOnFailureListener(e -> {
                    // Handle any errors here
                    Log.e("AddToRecipes", "Error adding recipe", e);
                });
    }


    // Example method to retrieve data from MyListPreferences
    private String getMyListData() {
        SharedPreferences sharedPreferences = getSharedPreferences("MyListPreferences", Context.MODE_PRIVATE);
        return "MyListData";
    }

    // Example method to retrieve data from MyRecipePreferences
    private String getMyRecipeData() {
        SharedPreferences sharedPreferences = getSharedPreferences("MyRecipePreferences", Context.MODE_PRIVATE);
        return "MyRecipeData";
    }


}
