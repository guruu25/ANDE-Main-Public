package com.example.ca1;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.SearchView;
import android.widget.TableLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.target.CustomTarget;
import com.bumptech.glide.request.transition.Transition;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;

public class Homepage extends AppCompatActivity implements View.OnClickListener {

    private String categoryName;
    private SharedPreferences preferences;

    private static final String SHARED_PREFS_FILE = "AppPrefs";
    private static final String USER_DOCUMENT_ID_KEY = "UserDocId";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_homepage);

        preferences = getSharedPreferences(SHARED_PREFS_FILE, Context.MODE_PRIVATE);
        String currentUserId = preferences.getString(USER_DOCUMENT_ID_KEY, null);

        // Find the TextView by its ID
        TextView moreCatTextView = findViewById(R.id.moreCat);
        TextView moreRecipesTextView = findViewById(R.id.more);
        ImageButton wishlistButton = findViewById(R.id.wishlist_page);
        ImageButton notificationButton = findViewById(R.id.notification_btn);
        ImageButton filterButton = findViewById(R.id.filter_btn);
        TableLayout detailsLayout = findViewById(R.id.detailsLayoutCover);
        ImageView foodImg = findViewById(R.id.foodImg);
        ImageButton homeButton = findViewById(R.id.home_btn);
        ImageButton postButton = findViewById(R.id.post_btn);
        ImageButton shoppingBtn = findViewById(R.id.shoppingList_btn);
        ImageButton profileBtn = findViewById(R.id.profile_btn);
        SearchView searchView = findViewById(R.id.search);


        // Set the OnClickListener
        moreCatTextView.setOnClickListener(this);
        moreRecipesTextView.setOnClickListener(this);
        wishlistButton.setOnClickListener(this);
        notificationButton.setOnClickListener(this);
        filterButton.setOnClickListener(this);
        detailsLayout.setOnClickListener(this);
        foodImg.setOnClickListener(this);
        homeButton.setOnClickListener(this);
        postButton.setOnClickListener(this);
        shoppingBtn.setOnClickListener(this);
        profileBtn.setOnClickListener(this);

        fetchAndDisplayRandomRecipe();
        fetchCategoryData();
        fetchAndDisplayChefProfiles(currentUserId);
    }

    private void fetchAndDisplayRandomRecipe() {
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        db.collection("recipes")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        QuerySnapshot querySnapshot = task.getResult();
                        if (querySnapshot != null && !querySnapshot.isEmpty()) {
                            int randomIndex = (int) (Math.random() * querySnapshot.size());
                            DocumentSnapshot randomDocument = querySnapshot.getDocuments().get(randomIndex);

                            // Extract data from the random recipe document
                            String recipeTitle = randomDocument.getString("title");
                            String recipeDescription = randomDocument.getString("description");
                            Double avgRating = randomDocument.getDouble("rating");
                            DocumentReference categoryRef = (DocumentReference) randomDocument.get("category"); // Assuming category is a reference
                            String foodImgUrl = randomDocument.getString("foodImg");

                            // Fetch the category document using the category reference
                            if (categoryRef != null) {
                                categoryRef.get().addOnCompleteListener(categoryTask -> {
                                    if (categoryTask.isSuccessful()) {
                                        DocumentSnapshot categoryDocument = categoryTask.getResult();
                                        if (categoryDocument != null) {
                                            String categoryName = categoryDocument.getString("cat_name");
                                            // Now you have the category name, you can update your UI here
                                            updateUIWithRandomRecipe(recipeTitle, recipeDescription, avgRating, categoryName, foodImgUrl);
                                        }
                                    } else {
                                        Log.e("RandomRecipe", "Error fetching category", categoryTask.getException());
                                    }
                                });
                            }
                        }
                    } else {
                        Log.e("RandomRecipe", "Error fetching recipes", task.getException());
                    }
                });
    }

    private void updateUIWithRandomRecipe(String title, String description, double avgRating, String category, String foodImgUrl) {
        // Update your UI elements with the random recipe details
        TextView recipeTitleTextView = findViewById(R.id.food_name);
        TextView recipeDescriptionTextView = findViewById(R.id.description);
        TextView avgRatingTextView = findViewById(R.id.avgRating);
        TextView categoryTextView = findViewById(R.id.category);
        ImageView foodImgImageView = findViewById(R.id.foodImg);

        recipeTitleTextView.setText(title);
        recipeDescriptionTextView.setText(description);
        avgRatingTextView.setText(String.format("%.2f", avgRating));
        categoryTextView.setText(category);

        // Load the food image using Glide
        if (foodImgUrl != null && !foodImgUrl.isEmpty()) {
            Glide.with(this)
                    .load(foodImgUrl)
                    .into(foodImgImageView);
        }
    }

    private void fetchCategoryData() {
        // Access the Firestore database
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        // Replace "your_user_id" with the actual user ID
        String userId = "6ToGqHklUCz37GIPL80E";

        // Reference to the user's document
        DocumentReference userDocRef = db.collection("users").document(userId);

        // Reference to the "quiz" subcollection within the user's document
        CollectionReference quizCollectionRef = userDocRef.collection("quiz");

        // Query for the first three quiz documents
        quizCollectionRef.limit(3).get().addOnSuccessListener(querySnapshot -> {
            if (!querySnapshot.isEmpty()) {
                // Declare an array to hold the category names
                final String[] categoryNames = new String[3];

                // Iterate through the quiz documents
                int categoryNumber = 0;
                for (DocumentSnapshot quizDocument : querySnapshot.getDocuments()) {
                    // Retrieve the "savedCategory" reference from each quiz document
                    DocumentReference savedCategoryRef = (DocumentReference) quizDocument.get("savedCategory");

                    // Fetch the category document using the reference
                    if (savedCategoryRef != null) {
                        int finalCategoryNumber = categoryNumber;
                        savedCategoryRef.get().addOnSuccessListener(categoryDocumentSnapshot -> {
                            if (categoryDocumentSnapshot.exists()) {
                                // Retrieve the "cat_name" field from the category document
                                String categoryName = categoryDocumentSnapshot.getString("cat_name");

                                // Store the categoryName in the array at the corresponding index
                                categoryNames[finalCategoryNumber] = categoryName;

                                // Check if we have retrieved all three categories
                                if (finalCategoryNumber == 2) {
                                    // Call the UI update method with the retrieved category names
                                    updateUIWithCategoryNames(categoryNames);
                                }
                            }
                        }).addOnFailureListener(e -> {
                            // Handle any errors
                            Log.e("FetchCategoryError", "Error fetching category: " + e.getMessage());
                        });
                    }

                    // Increment the categoryNumber for the next category
                    categoryNumber++;
                }
            }
        }).addOnFailureListener(e -> {
            // Handle any errors
            Log.e("FetchQuizError", "Error fetching quiz: " + e.getMessage());
        });
    }

    private void updateUIWithCategoryNames(String[] categoryNames) {
        // Update your UI elements with the retrieved category names
        TextView catName1TextView = findViewById(R.id.cat_name_1);
        TextView catName2TextView = findViewById(R.id.cat_name_2);
        TextView catName3TextView = findViewById(R.id.cat_name_3);

        // Check if the array contains the category names
        if (categoryNames.length >= 3) {
            catName1TextView.setText(categoryNames[0]);
            catName2TextView.setText(categoryNames[1]);
            catName3TextView.setText(categoryNames[2]);
        }
    }

    private void fetchAndDisplayChefProfiles(String currentUserId) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        // Reference to the "users" collection
        CollectionReference usersCollectionRef = db.collection("users");

        // Fetch all users
        usersCollectionRef.get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                QuerySnapshot querySnapshot = task.getResult();
                if (querySnapshot != null && !querySnapshot.isEmpty()) {
                    // Create a list to store chef profile URLs
                    List<String> chefProfileUrls = new ArrayList<>();

                    // Iterate through the users
                    for (DocumentSnapshot userDocument : querySnapshot.getDocuments()) {
                        String userId = userDocument.getId();

                        // Exclude the currently logged-in user
                        if (!userId.equals(currentUserId)) {
                            // Get the profile picture URL of this user (you'll need to adapt this based on your Firestore schema)
                            String profilePictureUrl = userDocument.getString("profilePicture");

                            // Add the profile picture URL to the list
                            if (profilePictureUrl != null && !profilePictureUrl.isEmpty()) {
                                chefProfileUrls.add(profilePictureUrl);
                            }
                        } else {

                        }
                    }

                    // Call a method to display the chef profile pictures in your layout
                    updateUIWithChefProfiles(chefProfileUrls);
                }
            } else {
                Log.e("FetchChefProfiles", "Error fetching chef profiles", task.getException());
            }
        });
    }

    private void updateUIWithChefProfiles(List<String> chefProfileUrls) {
        // Access the LinearLayout in your layout file where you want to display chef profiles
        LinearLayout chefListLayout = findViewById(R.id.chefListLayout);

        // Calculate the width and height in pixels from dp
        int widthInPixels = (int) (63 * getResources().getDisplayMetrics().density);
        int heightInPixels = (int) (63 * getResources().getDisplayMetrics().density);

        // Iterate through the list of chef profile URLs and create ImageButtons for each chef
        for (int i = 0; i < chefProfileUrls.size(); i++) {
            // Create a new ImageButton with the specified layout parameters
            ImageButton chefImageButton = new ImageButton(this);
            chefImageButton.setId(View.generateViewId()); // Generate a unique ID for each ImageButton
            chefImageButton.setLayoutParams(new LinearLayout.LayoutParams(
                    widthInPixels, // Set the width in pixels
                    heightInPixels // Set the height in pixels
            ));

            // Set a content description for accessibility
            chefImageButton.setContentDescription("Chef " + (i + 1));

            // Load the chef profile picture using Glide and set it as the background
            String profileUrl = chefProfileUrls.get(i);
            if (profileUrl != null && !profileUrl.isEmpty()) {
                Glide.with(this)
                        .load(profileUrl)
                        .into(new CustomTarget<Drawable>() {
                            @Override
                            public void onResourceReady(@NonNull Drawable resource, @Nullable Transition<? super Drawable> transition) {
                                // Set the profile picture as the background
                                chefImageButton.setBackground(resource);
                            }

                            @Override
                            public void onLoadCleared(@Nullable Drawable placeholder) {
                                // Handle when the image load is cleared
                            }
                        });
            }

            // Add the ImageButton to the chefListLayout
            chefListLayout.addView(chefImageButton);
        }
    }


    @Override
    public void onClick(View v) {
        int id = v.getId();

        if (id == R.id.moreCat) {
            Intent i = new Intent(this, Categories.class);
            startActivity(i);
        }
        if (id == R.id.backBtn) {
            Intent i = new Intent(this, Homepage.class);
            startActivity(i);
        }
        if (id == R.id.more) {
            Intent i = new Intent(this, Feed.class);
            startActivity(i);
        }
        if (id == R.id.wishlist_page) {
            Intent i = new Intent(this, Favourites.class);
            startActivity(i);
        }
        if (id == R.id.home_btn) {
            Intent i = new Intent(this, Homepage.class);
            startActivity(i);
        }
        if (id == R.id.post_btn) {
            Intent i = new Intent(this, Homepage.class); // change
            startActivity(i);
        }
        if (id == R.id.shoppingList_btn) {
            Intent i = new Intent(this, Homepage.class); // change
            startActivity(i);
        }
        if (id == R.id.profile_btn) {
            Intent i = new Intent(this, Homepage.class); // change
            startActivity(i);
        }
        if (id == R.id.filter_btn) {
            Intent i = new Intent(this, Filter.class);
            startActivity(i);
        }
        if (id == R.id.notification_btn) {
            Intent i = new Intent(this, Notifications.class);
            startActivity(i);
        }
        if (id == R.id.detailsLayoutCover) {
            Intent i = new Intent(this, RecipeCover.class);
            startActivity(i);
        }
        if (id == R.id.foodImg) {
            Intent i = new Intent(this, RecipeCover.class);
            startActivity(i);
        }
    }
}