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
                // Handle the image URI accordingly

                // Save data to SharedPreferences
                saveToLocalStorage(foodName, description, Calories, PrepTime, ServingSize);



//                 Start AddIngredients activity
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
            Uri selectedImage = data.getData();
            // Save the image URL to SharedPreferences
            String imageUrl = selectedImage.toString();


            // Set the image URI to the ImageView
            ImageView imageView = findViewById(R.id.imageView);

            // Convert the string URL to Uri and set it to the ImageView
            imageView.setImageURI(Uri.parse(imageUrl));
        }
    }





    private void saveToLocalStorage(String foodName, String description, String Calories, String PrepTime, String ServingSize) {
        try {
            // Save data to SharedPreferences
            SharedPreferences preferences = getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE);
            SharedPreferences.Editor editor = preferences.edit();
            editor.putString("foodName", foodName);
            editor.putString("description", description);
            editor.putString("Calories", Calories);
            editor.putString("PrepTime", PrepTime);
            editor.putString("ServingSize", ServingSize);


            // Use apply() for asynchronous save
            editor.apply();

            // Log the values
            Log.d("SaveToLocalStorage", "foodName: " + foodName);
            Log.d("SaveToLocalStorage", "description: " + description);
            Log.d("SaveToLocalStorage", "Calories: " + Calories);
            Log.d("SaveToLocalStorage", "PrepTime: " + PrepTime);
            Log.d("SaveToLocalStorage", "ServingSize: " + ServingSize);

        } catch (Exception e) {
            Log.e("SaveToLocalStorage", "Error saving to SharedPreferences", e);
        }
    }


}
