package com.example.ca1;

import android.content.Intent;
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

public class AddMyRecipe extends AppCompatActivity {

    private static final int PICK_IMAGE_REQUEST = 1;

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
                startActivityForResult(intent, 3);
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
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data){
        super.onActivityResult(requestCode, resultCode, data);
        if(resultCode == RESULT_OK && data != null){
            Uri selectedImage = data.getData();
            ImageView imageview = findViewById(R.id.imageView);
            imageview.setImageURI(selectedImage);
        }
    }

    private void showToast(String message) {
        // Helper method to show a Toast
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}
