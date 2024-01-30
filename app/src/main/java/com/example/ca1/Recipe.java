package com.example.ca1;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;

public class Recipe extends AppCompatActivity {

    private FirebaseFirestore firestore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recipe);

        // Initialize Firebase Firestore
        firestore = FirebaseFirestore.getInstance();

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
        TextView ingredients = findViewById(R.id.ingredientsLabel);
        ImageView foodpic = findViewById(R.id.titleImage);

        // Set click listeners
        backArrow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        favoriteButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Handle favorite button click
                // Add your logic to update the favorite status in Firestore
            }
        });

        btnStartCooking.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Handle Start Cooking button click
                // Add your logic to navigate to the cooking activity
                String documentId = getIntent().getStringExtra("recipeDocumentId");
                Log.d("HELBI", documentId);
                Intent intent = new Intent(Recipe.this, RecipeTimer.class);
                intent.putExtra("recipeDocumentId", documentId);
                startActivity(intent);
            }
        });

        // Retrieve data from Firestore
        String documentId = getIntent().getStringExtra("recipeDocumentId");
        Log.d("idnew", "onCreate: " + documentId);
        firestore.collection("recipes").document(documentId)
                .get()
                .addOnCompleteListener(new OnCompleteListener<DocumentSnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<DocumentSnapshot> task) {
                        if (task.isSuccessful()) {
                            DocumentSnapshot document = task.getResult();
                            if (document.exists()) {
                                // Extract data from the document and set it to your views
                                titleFrenchToast.setText(document.getString("title"));
                                caloriesLabel.setText("Calories: " + document.getDouble("calories"));
                                servingSizeLabel.setText("Serving Size: " + document.getDouble("servingPax"));
                                starRating.setRating(Float.parseFloat(document.getDouble("rating").toString()));
                                timeTakenLabel.setText("Time Taken: " + document.getDouble("prepTime"));
                                textRecipeContent.setText(formatInstructions(document.get("instructions")));
                                ingredients.setText(formatInstructions(document.get("ingredients")));
                                String imageUrl = document.getString("foodImg");
                                Glide.with(Recipe.this)
                                        .load(imageUrl)
                                        .into(foodpic);

                                // Log success
                                Log.d("RecipeActivity", "DocumentSnapshot data retrieved successfully");
                            } else {
                                // Document does not exist
                                Log.d("RecipeActivity", "No such document");
                            }
                        } else {
                            // Task failed with an exception
                            Log.e("RecipeActivity", "Error getting document", task.getException());
                        }
                    }
                });
    }
    private String formatInstructions(Object instructions) {
        if (instructions instanceof List) {
            StringBuilder formattedInstructions = new StringBuilder();
            List<String> instructionList = (List<String>) instructions;

            for (int i = 0; i < instructionList.size(); i++) {
                formattedInstructions.append((i + 1) + ". " + instructionList.get(i) + "\n");
            }

            return formattedInstructions.toString();
        }

        return "";
    }

}
