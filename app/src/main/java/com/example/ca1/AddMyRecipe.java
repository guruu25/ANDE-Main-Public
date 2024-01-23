package com.example.ca1;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.ca1.AddFood.AddIngredients;

public class AddMyRecipe extends AppCompatActivity {

    private static final int PICK_IMAGE_REQUEST = 1;
    private static final String PREFERENCES_NAME = "MyRecipePreferences";

    private ImageView imageView;
    private EditText editTextFoodName;
    private EditText editTextDescription;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_my_recipe);

        imageView = findViewById(R.id.imageView);
        editTextFoodName = findViewById(R.id.editTextFoodName);
        editTextDescription = findViewById(R.id.editTextDescription);

        Button btnChooseImage = findViewById(R.id.btnChooseImage);
        btnChooseImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Launch the photo picker and let the user choose images
                Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
                startActivityForResult(intent, PICK_IMAGE_REQUEST);
            }
        });

        ImageButton btnAddFood = findViewById(R.id.forwardArrow);
        btnAddFood.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Code to add food (you can save the details in a database, etc.)
                String foodName = editTextFoodName.getText().toString();
                String description = editTextDescription.getText().toString();
                // Handle the image URI accordingly

                // Save data to SharedPreferences
                saveToLocalStorage(foodName, description);

                // For simplicity, this example just shows a Toast
                String message = "Food Name: " + foodName + "\nDescription: " + description;
                showToast(message);

                // Start AddIngredients activity
                Intent intent = new Intent(AddMyRecipe.this, AddIngredients.class);
                startActivity(intent);
            }
        });

        ImageButton btnBack = findViewById(R.id.backArrow);
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Navigate back to Homepage activity
                Intent intent = new Intent(AddMyRecipe.this, Homepage.class);
                startActivity(intent);
            }
        });

        ImageButton btnShowStoredData = findViewById(R.id.forwardArrow);
        btnShowStoredData.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Retrieve data from SharedPreferences
                SharedPreferences preferences = getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE);
                String storedFoodName = preferences.getString("foodName", "");
                String storedDescription = preferences.getString("description", "");

                // Display the stored data in a Toast
                String message = "Stored Food Name: " + storedFoodName + "\nStored Description: " + storedDescription;
                showToast(message);
                Intent intent = new Intent(AddMyRecipe.this, AddIngredients.class);
                startActivity(intent);

            }
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK && data != null) {
            Uri selectedImage = data.getData();
            // Save the image URL to SharedPreferences
            saveToLocalStorage("imageUrl", selectedImage.toString());
            ImageView imageview = findViewById(R.id.imageView);
            imageview.setImageURI(selectedImage);
        }
    }

    private void saveToLocalStorage(String foodName, String description) {
        // Save data to SharedPreferences
        SharedPreferences preferences = getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = preferences.edit();
        editor.putString("foodName", foodName);
        editor.putString("description", description);
        editor.apply();
    }

    private void showToast(String message) {
        // Helper method to show a Toast
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}
