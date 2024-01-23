package com.example.ca1;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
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
//                uploadDataToFirebase();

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

//    private void uploadDataToFirebase() {
//        // Retrieve data from local storage
//        SharedPreferences preferences = getSharedPreferences("MyRecipePreferences", Context.MODE_PRIVATE);
//
//        // Ensure that the values are available before retrieving
//        String foodName = preferences.getString("foodName", "");
//        String description = preferences.getString("description", "");
//        String imageUrl = preferences.getString("imageUrl", "");
//        String instructions = preferences.getString("instructions", "");
//
//        // Check if any of the values is empty before proceeding
//        if (!foodName.isEmpty() && !description.isEmpty() && !imageUrl.isEmpty() && !instructions.isEmpty()) {
//            // Upload data to Firebase
//            FirebaseDatabase database = FirebaseDatabase.getInstance();
//            DatabaseReference recipesRef = database.getReference("recipes");
//
//            Recipe recipe = new Recipe(foodName, description, imageUrl, instructions);
//            recipesRef.push().setValue(recipe);
//
//            // Clear data from local storage after uploading
//            preferences.edit().clear().apply();
//        } else {
//            // Handle the case where one or more values are empty
//            Toast.makeText(this, "Please fill in all the details before posting.", Toast.LENGTH_SHORT).show();
//        }
//    }
}
