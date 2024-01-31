package com.example.ca1;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.ca1.AddFood.AddIngredients;

public class AddMyRecipe extends AppCompatActivity {

    private static final int PICK_IMAGE_REQUEST = 1;
    private static final String PREFERENCES_NAME = "MyRecipePreferences";
    private Uri selectedImage; // Store the selected image URI as a class-level variable

    private ImageView imageView;
    private EditText editTextFoodName;
    private EditText editTextDescription;
    private EditText editPrepTime;
    private EditText editServingSize;
    private EditText editCalories;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_my_recipe);

        imageView = findViewById(R.id.imageView);
        editTextFoodName = findViewById(R.id.editTextFoodName);
        editTextDescription = findViewById(R.id.editTextDescription);
        editCalories = findViewById(R.id.editCalories);
        editPrepTime = findViewById(R.id.editPrepTime);
        editServingSize = findViewById(R.id.editServingSize);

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
                Log.d("AddFoodClicked", "Clicked!");
                // Code to add food (you can save the details in a database, etc.)
                String foodName = editTextFoodName.getText().toString();
                String description = editTextDescription.getText().toString();
                String Calories = editCalories.getText().toString();
                String PrepTime = editPrepTime.getText().toString();
                String ServingSize = editServingSize.getText().toString();

                // Retrieve the image URL from the selected image URI
                String imageUrl = getImageUrlFromUri();

                // Save data to SharedPreferences including imageUrl
                saveToLocalStorage(foodName, description, Calories, PrepTime, ServingSize, imageUrl);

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
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK && data != null) {
            selectedImage = data.getData();
            // Set the image URI to the ImageView
            imageView.setImageURI(selectedImage);
            Log.d("imageURL", "onActivityResult: " + selectedImage.toString());
        }
    }

    // Method to retrieve the image URL from the selected image URI
    private String getImageUrlFromUri() {
        if (selectedImage != null) {
            return selectedImage.toString();
        } else {
            return "https://d2dcafd8b62eqh.cloudfront.net/thrive-microsite/multioutlet-home-default-banner.png?&d=600x337.5"; // Handle the case where selectedImage is null
        }
    }

    private void saveToLocalStorage(String foodName, String description, String Calories, String PrepTime, String ServingSize, String imageUrl) {
        try {
            // Save data to SharedPreferences
            SharedPreferences preferences = getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE);
            SharedPreferences.Editor editor = preferences.edit();
            editor.putString("foodName", foodName);
            editor.putString("description", description);
            editor.putString("Calories", Calories);
            editor.putString("PrepTime", PrepTime);
            editor.putString("ServingSize", ServingSize);
            editor.putString("imageUrl", imageUrl);  // Save the imageUrl

            // Use apply() for asynchronous save
            editor.apply();

            // Log the values
            Log.d("SaveToLocalStorage", "foodName: " + foodName);
            Log.d("SaveToLocalStorage", "description: " + description);
            Log.d("SaveToLocalStorage", "Calories: " + Calories);
            Log.d("SaveToLocalStorage", "PrepTime: " + PrepTime);
            Log.d("SaveToLocalStorage", "ServingSize: " + ServingSize);
            Log.d("SaveToLocalStorage", "imageUrl: " + imageUrl);

        } catch (Exception e) {
            Log.e("SaveToLocalStorage", "Error saving to SharedPreferences", e);
        }
    }
}
