package com.example.ca1;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.RatingBar;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class Recipe extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recipe);

        // Initialize views
        ImageButton backArrow = findViewById(R.id.backArrow);
        ImageButton favoriteButton = findViewById(R.id.favoriteButton);
        TextView titleFrenchToast = findViewById(R.id.titleFrenchToast);
        TextView caloriesLabel = findViewById(R.id.caloriesLabel);
        TextView servingSizeLabel = findViewById(R.id.servingSizeLabel);
        RatingBar starRating = findViewById(R.id.starRating);
        TextView timeTakenLabel = findViewById(R.id.timeTakenLabel);
        TextView textRecipeContent = findViewById(R.id.textRecipeContent);
        ScrollView scrollViewRecipe = findViewById(R.id.scrollViewRecipe);
        Button btnStartCooking = findViewById(R.id.btnStartCooking);

        // Set click listeners
        backArrow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Handle back arrow click (you can add your logic here)
                finish(); // Close the activity or navigate back
            }
        });

        favoriteButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Handle favorite button click (you can add your logic here)
                // Change the button color or perform other actions
            }
        });

        btnStartCooking.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Handle Start Cooking button click (you can add your logic here)
                // For example, navigate to the cooking activity
            }
        });

        // Set sample data (you can replace this with your actual data)
        titleFrenchToast.setText("French Toast with Berries");
        caloriesLabel.setText("Calories: 447");
        servingSizeLabel.setText("Serving Size: 1");
        starRating.setRating(4.5f);
        timeTakenLabel.setText("Time Taken: 30 minutes");

        // Set sample recipe content (you can replace this with your actual recipe)
        textRecipeContent.setText(getString(R.string.instructions));
    }
}
