package com.example.ca1;

import android.annotation.SuppressLint;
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

import androidx.appcompat.app.AppCompatActivity;

import com.example.ca1.AddFood.RecycleViewActivity;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class AddInstructions extends  AppCompatActivity {

    private EditText editTextInstructions;
    private EditText editTextTime;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_instructions);

        editTextInstructions = findViewById(R.id.userInstructionsEditText);
        editTextTime = findViewById(R.id.userTimeEditText);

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
                // Get the instructions and time entered by the user
                String instructions = editTextInstructions.getText().toString();
                String time = editTextTime.getText().toString();

                // Save instructions and time to local storage
                saveToLocalStorage("instructions", instructions);
                saveTimeToLocalStorage("time", time);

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

    private void saveTimeToLocalStorage(String key, String value) {
        // Save time data to SharedPreferences as a comma-separated string
        SharedPreferences preferences = getSharedPreferences("MyRecipePreferences", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = preferences.edit();
        editor.putString(key, value);
        editor.apply();
    }

    private void addRecipeToFirebase() {
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        // Retrieve data from MyListPreferences
        SharedPreferences myListPreferences = getSharedPreferences("MyListPreferences", Context.MODE_PRIVATE);
        Map<String, String> pref = (HashMap<String, String>) myListPreferences.getAll();
        ArrayList<String> ingredients = new ArrayList<>();
        for (Map.Entry<String, String> mymap : pref.entrySet()) {
            String key = mymap.getKey();
            String value = mymap.getValue();
            ingredients.add(mymap.getValue());
            Log.d("mapEntry", key + value);
        }

        SharedPreferences sharedPreferences = getSharedPreferences("MyRecipePreferences", Context.MODE_PRIVATE);
        Map<String, String> rPref = (HashMap<String, String>) sharedPreferences.getAll();
        for (Map.Entry<String, String> rMap : rPref.entrySet()) {
            String key = rMap.getKey();
            String value = rMap.getValue();
            Log.d("recipeEntry", key + ": " + value);
        }

        // Create a new recipe in the "recipes" collection
        DocumentReference newRecipeRef = db.collection("recipes").document();

        // Create a new recipe item with the data
        Map<String, Object> recipeDataMap = new HashMap<>();
        recipeDataMap.put("description", rPref.get("description"));
        recipeDataMap.put("title", rPref.get("foodName"));
        recipeDataMap.put("instructions", rPref.get("instructions"));
        recipeDataMap.put("calories", Double.parseDouble(rPref.get("Calories")));
        recipeDataMap.put("prepTime", Double.parseDouble(rPref.get("PrepTime")));
        recipeDataMap.put("servingPax", Double.parseDouble(rPref.get("ServingSize")));
        recipeDataMap.put("ingredients", ingredients);
        recipeDataMap.put("instructionTime", Double.parseDouble(rPref.get("time")));
        recipeDataMap.put("foodImg", rPref.get("imageUrl"));

        // Hardcoded rating value (4.2) as a double
        recipeDataMap.put("rating", 4.2);

        // Create a reference to the selected category
        if (!rPref.get("selectedCategoryId").isEmpty()) {
            DocumentReference categoryRef = db.collection("categories").document(rPref.get("selectedCategoryId"));
            recipeDataMap.put("category", categoryRef);
        }

        // Add the new item to the recipes collection
        newRecipeRef.set(recipeDataMap)
                .addOnSuccessListener(aVoid -> {
                    // Successfully added to the recipes collection
                    // You can add any further actions or navigate to another screen
                    Log.d("AddToRecipes", "Recipe added successfully " + newRecipeRef.getId());
                })
                .addOnFailureListener(e -> {
                    // Handle any errors here
                    Log.e("AddToRecipes", "Error adding recipe", e);
                });
    }
}
