package com.example.ca1;


import android.app.Dialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.target.CustomTarget;
import com.bumptech.glide.request.transition.Transition;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.List;

public class RecipeCover extends AppCompatActivity implements View.OnClickListener {

    private FirebaseFirestore db = FirebaseFirestore.getInstance();
    private ImageView foodImage;
    private TextView foodName, category, description, avgRating, textViewSeeAll, seeAllReview;
    private ImageButton btnRateExperience;
    private ImageButton shareBtn;
    private LinearLayout moreLikeThisLayout;
    private String recipeTitle;
    private String categoryDocumentId;

    private String recipeDescription;
    private String recipeInstructions;
    private String recipeImageUrl;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recipe_cover);

        // Initialize your UI components
        foodImage = findViewById(R.id.foodImg);
        foodName = findViewById(R.id.food_name);
        category = findViewById(R.id.category);
        description = findViewById(R.id.description);
        avgRating = findViewById(R.id.avgRating);
        shareBtn = findViewById(R.id.shareBtn);
        moreLikeThisLayout = findViewById(R.id.moreLikeThisLayout);
        textViewSeeAll=findViewById(R.id.textViewSeeAll);
        seeAllReview=findViewById(R.id.seeAllReview);
        btnRateExperience=findViewById(R.id.btnRateExperience);



        shareBtn.setOnClickListener(this);
        foodImage.setOnClickListener(this);
        seeAllReview.setOnClickListener(this);
        btnRateExperience.setOnClickListener(this);
        textViewSeeAll.setOnClickListener(this);


        // Get the document ID from the intent
        String documentId = getIntent().getStringExtra("recipeDocumentId");

        // Fetch the recipe data from Firestore using the document ID
        if (documentId != null && !documentId.isEmpty()) {
            db.collection("recipes").document(documentId)
                    .get()
                    .addOnSuccessListener(documentSnapshot -> {
                        if (documentSnapshot.exists()) {
                            // Call a method to update UI with the retrieved data
                            updateUIWithRecipeData(documentSnapshot);

                            fetchAndDisplayReviews(documentId);
                        } else {
                            // Handle the case where the document does not exist
                            Toast.makeText(RecipeCover.this, "No recipe found with ID: " + documentId, Toast.LENGTH_SHORT).show();
                        }
                    })
                    .addOnFailureListener(e -> {
                        // Handle any errors here
                        Toast.makeText(RecipeCover.this, "Error getting recipe details: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });

            fetchCategoryAndRelatedRecipes(documentId);
        }
    }


    private void fetchCategoryAndRelatedRecipes(String recipeDocumentId) {
        db.collection("recipes").document(recipeDocumentId).get()
                .addOnSuccessListener(recipeDocument -> {
                    if (recipeDocument.exists()) {
                        DocumentReference categoryRef = recipeDocument.getDocumentReference("category");
                        if (categoryRef != null) {
                            // Now fetch the category document
                            categoryRef.get().addOnSuccessListener(categoryDocument -> {
                                if (categoryDocument.exists()) {
                                    // Set the category name in the UI
                                    category.setText(categoryDocument.getString("cat_name"));

                                    // Now that we have the category document, fetch the document ID
                                    categoryDocumentId = categoryDocument.getId();
                                    fetchRecipesByCategory(categoryDocumentId, recipeDocumentId);
                                } else {
                                    category.setText("Unknown Category");
                                }
                            });
                        }
                    }
                });
    }

    private void fetchRecipesByCategory(String categoryId, String excludeRecipeId) {

        db.collection("recipes")
                .whereEqualTo("category", db.collection("categories").document(categoryId))
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    for (DocumentSnapshot document : queryDocumentSnapshots) {
                        if (document.getId().equals(excludeRecipeId)) continue;

                        String imageUrl = document.getString("foodImg");
                        String recipeDocumentId = document.getId();// Get the document ID to pass to the click listener
                        Log.d("idhorrible", "fetchRecipesByCategory: " + recipeDocumentId);

                        if (imageUrl != null && !imageUrl.isEmpty()) {
                            // Add the image to the moreLikeThisLayout and set the click listener
                            addImageToScrollView(imageUrl, recipeDocumentId); // Pass the document ID here
                        }
                    }
                })
                .addOnFailureListener(e -> {
                    // Add log statement for debugging
                    Log.e("RecipeCover", "Error fetching recipes by category: " + e.getMessage());
                });
    }

    private void addImageToScrollView(String imageUrl, String recipeDocumentId) { // Added recipeDocumentId as a parameter
        ImageView imageView = new ImageView(this);
        int imageSize = getResources().getDimensionPixelSize(R.dimen.image_size);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(imageSize, imageSize);
        layoutParams.setMargins(10, 0, 10, 0);
        imageView.setLayoutParams(layoutParams);
        imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);

        Glide.with(this)
                .load(imageUrl)
                .into(imageView);

        imageView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Create an intent to navigate to the RecipeCover page
                Intent intent = new Intent(RecipeCover.this, RecipeCover.class);

                // Pass the recipe's document ID as an extra to the intent
                intent.putExtra("recipeDocumentId", recipeDocumentId);


                // Start the RecipeCover activity with the intent
                startActivity(intent);
            }
        });

        moreLikeThisLayout.addView(imageView);
    }


    private void fetchAndDisplayReviews(String recipeId) {
        LinearLayout reviewsLayout = findViewById(R.id.reviewAndRate);

        // Limit the query to only fetch one review
        db.collection("reviews").whereEqualTo("food", db.document("recipes/" + recipeId))
                .limit(1) // Add this line to limit the query to only one document
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    // Clear previous views
                    reviewsLayout.removeAllViews();

                    // Check if we have at least one review
                    if (!queryDocumentSnapshots.isEmpty()) {
                        DocumentSnapshot reviewDocument = queryDocumentSnapshots.getDocuments().get(0);

                        // Extract review data
                        String reviewId = reviewDocument.getId();
                        String reviewText = reviewDocument.getString("reviewText");
                        Number likes = reviewDocument.getLong("likes");
                        DocumentReference userRef = reviewDocument.getDocumentReference("user");

                        userRef.get().addOnSuccessListener(userDocument -> {
                            // Extract user data
                            String userName = userDocument.getString("username");
                            String userProfilePicUrl = userDocument.getString("profilePicture");

                            // Dynamically create the review layout and pass the reviewId
                            View reviewLayout = createReviewLayout(reviewId, userName, reviewText, likes, userProfilePicUrl);

                            // Add the layout to the main layout
                            reviewsLayout.addView(reviewLayout);
                        }).addOnFailureListener(e -> {
                            Log.e("fetchAndDisplayReviews", "Error fetching user data for review ID: " + reviewId, e);
                        });
                    } else {
                        // Handle the case where there are no reviews
                        Log.d("fetchAndDisplayReviews", "No reviews found for this recipe");
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e("fetchAndDisplayReviews", "Error fetching reviews", e);
                });
    }


    private View createReviewLayout(String reviewId, String userName, String reviewText, Number likes, String userProfilePicUrl) {
        // Main container for the review
        LinearLayout reviewContainer = new LinearLayout(this);
        reviewContainer.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams containerParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        containerParams.setMargins(convertDpToPx(10), convertDpToPx(10), convertDpToPx(10), convertDpToPx(10));
        reviewContainer.setLayoutParams(containerParams);
        reviewContainer.setGravity(Gravity.CENTER_VERTICAL);

        // ImageView for the user's avatar
        ImageView avatarImageView = new ImageView(this);
        LinearLayout.LayoutParams avatarParams = new LinearLayout.LayoutParams(
                convertDpToPx(60),
                convertDpToPx(60)
        );
        avatarParams.setMargins(0, 0, convertDpToPx(16), 0);
        avatarImageView.setLayoutParams(avatarParams);
        Glide.with(this).load(userProfilePicUrl).into(avatarImageView);
        reviewContainer.addView(avatarImageView);

        // Vertical layout for the text views
        LinearLayout textContainer = new LinearLayout(this);
        textContainer.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams textContainerParams = new LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
        );
        textContainer.setLayoutParams(textContainerParams);

        // TextView for the user's name
        TextView userNameTextView = new TextView(this);
        userNameTextView.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        userNameTextView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        userNameTextView.setText(userName);
        textContainer.addView(userNameTextView);

        // TextView for the review text
        TextView reviewTextView = new TextView(this);
        reviewTextView.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        reviewTextView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        reviewTextView.setText(reviewText);
        textContainer.addView(reviewTextView);

        // Add text container to main container
        reviewContainer.addView(textContainer);

        // LinearLayout for like button and likes count
        LinearLayout likeContainer = new LinearLayout(this);
        LinearLayout.LayoutParams likeContainerParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        likeContainer.setLayoutParams(likeContainerParams);
        likeContainer.setGravity(Gravity.CENTER_VERTICAL);

        // ImageView for the like button
        ImageView likeImageView = new ImageView(this);
        likeImageView.setImageResource(R.drawable.ic_like_btn); // Default icon
        LinearLayout.LayoutParams likeImageParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        likeImageParams.setMargins(0, 0, convertDpToPx(8), 0);
        likeImageView.setLayoutParams(likeImageParams);
        likeImageView.setTag(0); // Tag to keep track of like state

        // TextView for the likes count
        TextView likesTextView = new TextView(this);
        likesTextView.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        likesTextView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        likesTextView.setText(String.valueOf(likes.intValue()));

        // Set the OnClickListener for the like button
        likeImageView.setOnClickListener(view -> {
            DocumentReference reviewRef = db.collection("reviews").document(reviewId);
            boolean isLiked = (int) likeImageView.getTag() == 1;
            int currentLikes = Integer.parseInt(likesTextView.getText().toString());
            if (isLiked) {
                // Decrease likes count
                currentLikes -= 1;
                likeImageView.setImageResource(R.drawable.ic_like_btn); // Default icon
                likeImageView.setTag(0); // Not liked
            } else {
                // Increase likes count
                currentLikes += 1;
                likeImageView.setImageResource(R.drawable.ic_like_btn_red); // Liked icon
                likeImageView.setTag(1); // Liked
            }
            likesTextView.setText(String.valueOf(currentLikes));

            // Update Firestore
            reviewRef.update("likes", currentLikes).addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    Log.d("ReviewLike", "Review like count updated in Firestore.");
                } else {
                    Log.e("ReviewLike", "Failed to update review like count.", task.getException());
                }
            });
        });


        // Add the like button and likes count to the like container
        likeContainer.addView(likeImageView);
        likeContainer.addView(likesTextView);

        // Add the like container to the main container
        reviewContainer.addView(likeContainer);

        return reviewContainer;
    }

    private int convertDpToPx(int dp) {
        Resources resources = this.getResources();
        return (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                dp,
                resources.getDisplayMetrics()
        );
    }


    @Override
    public void onClick(View v) {
        if (v.getId() == R.id.shareBtn) {
            showCustomShareDialog();
        }
        if (v.getId() == R.id.foodImg) {
            String documentId = getIntent().getStringExtra("recipeDocumentId");
            Intent intent = new Intent(RecipeCover.this, Recipe.class);
            intent.putExtra("recipeDocumentId", documentId);
            Log.d("idsucks", "documnetId" + documentId);
            startActivity(intent);
        }
        if (v.getId() == R.id.textViewSeeAll) {
            Intent intent = new Intent(RecipeCover.this, Feed.class);
            intent.putExtra("categoryDocId", categoryDocumentId);
            startActivity(intent);
        }
        if (v.getId() == R.id.seeAllReview) {
            String documentId = getIntent().getStringExtra("recipeDocumentId");
            Intent intent = new Intent(RecipeCover.this, Homepage.class);
            intent.putExtra("recipe_id", documentId);
            startActivity(intent);
        }
        if (v.getId() == R.id.btnRateExperience) {
            String documentId = getIntent().getStringExtra("recipeDocumentId");
            Intent intent = new Intent(RecipeCover.this, Homepage.class);
            intent.putExtra("recipe_id", documentId);
            startActivity(intent);
        }
    }

    private void updateUIWithRecipeData(DocumentSnapshot document) {
        // Set the data to your UI components
        foodName.setText(document.getString("title"));
        description.setText(document.getString("description"));
        avgRating.setText(String.format("%s", document.getDouble("rating")));

        recipeTitle = document.getString("title");
        recipeDescription = document.getString("description");
        recipeImageUrl = document.getString("foodImg");
        List<String> instructionsList = (List<String>) document.get("instructions"); // Assuming 'instructions' is a field in your Firestore document
        recipeInstructions = convertListToString(instructionsList);

        foodName.setText(recipeTitle);
        description.setText(recipeDescription);
        avgRating.setText(String.format("%s", document.getDouble("rating")));
        Glide.with(this).load(recipeImageUrl).into(foodImage);


        // For the image, you can use a library like Glide to load the image
        String imageUrl = document.getString("foodImg");
        Glide.with(this).load(imageUrl).into(foodImage);


        // Fetch the category name using the category reference
        DocumentReference categoryRef = document.getDocumentReference("category");
        if (categoryRef != null) {
            categoryRef.get()
                    .addOnSuccessListener(categoryDocument -> {
                        if (categoryDocument.exists()) {
                            category.setText(categoryDocument.getString("cat_name"));
                        } else {
                            category.setText("Unknown Category");
                        }
                    })
                    .addOnFailureListener(e -> category.setText("Error loading category"));
        } else {
            category.setText("No Category");
        }
    }

    private String convertListToString(List<String> list) {
        StringBuilder stringBuilder = new StringBuilder();
        if (list != null) {
            for (String item : list) {
                stringBuilder.append(item).append("\n");
            }
        }
        return stringBuilder.toString();
    }

    private void showCustomShareDialog() {
        final Dialog shareDialog = new Dialog(this, android.R.style.Theme_Translucent_NoTitleBar_Fullscreen);


        shareDialog.setContentView(R.layout.custom_share_layout);

        WindowManager.LayoutParams params = shareDialog.getWindow().getAttributes();
        params.flags |= WindowManager.LayoutParams.FLAG_DIM_BEHIND; // This flag dims the background
        params.dimAmount = 0.5f; // Set the amount of dim, 0.5f is 50% dim
        shareDialog.getWindow().setAttributes(params);

        ImageButton telegramShareBtn = shareDialog.findViewById(R.id.telegramShareBtn);
        ImageButton twitterShareBtn = shareDialog.findViewById(R.id.twitterShareBtn);
        ImageButton backBtn = shareDialog.findViewById(R.id.backBtn);


        Drawable drawable = ContextCompat.getDrawable(getApplicationContext(), R.drawable.ic_back_btn);
        drawable.setColorFilter(Color.WHITE, PorterDuff.Mode.SRC_ATOP);
        backBtn.setImageDrawable(drawable);

        // Update the UI components with the recipe details
        ImageView dialogFoodImage = shareDialog.findViewById(R.id.foodImg);
        TextView dialogFoodName = shareDialog.findViewById(R.id.food_name);
        TextView dialogDescription = shareDialog.findViewById(R.id.description);

        Glide.with(this).load(recipeImageUrl).into(dialogFoodImage);
        dialogFoodName.setText(recipeTitle);
        dialogDescription.setText(recipeDescription);
        backBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Dismiss the dialog when the back button is clicked
                shareDialog.dismiss();
            }
        });


        telegramShareBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Implement sharing to Facebook
                shareRecipe("telegram");
                shareDialog.dismiss(); // Dismiss the dialog when an action is taken
            }
        });

        // Show the dialog
        shareDialog.show();
    }

    private void shareRecipe(String platform) {
        String shareText = recipeTitle + "\n\n" + recipeDescription + "\n\nInstructions:\n" + recipeInstructions;

        Glide.with(this)
                .asBitmap()
                .load(recipeImageUrl)
                .into(new CustomTarget<Bitmap>() {
                    @Override
                    public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                        Uri imageUri = saveImageForSharing(resource, "recipe_image.png");

                        Intent shareIntent = new Intent(Intent.ACTION_SEND);
                        shareIntent.setType("image/*");
                        shareIntent.putExtra(Intent.EXTRA_SUBJECT, recipeTitle);
                        shareIntent.putExtra(Intent.EXTRA_TEXT, shareText);
                        shareIntent.putExtra(Intent.EXTRA_STREAM, imageUri);
                        shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

                        // Check if the user has the app installed and start the activity
                        if (isAppInstalled(platform)) {
                            shareIntent.setPackage(getPlatformPackage(platform)); // Get the package name of the platform
                            startActivity(Intent.createChooser(shareIntent, "Share Recipe via"));
                        } else {
                            Toast.makeText(RecipeCover.this, "App not installed", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onLoadCleared(@Nullable Drawable placeholder) {
                    }
                });
    }

    private boolean isAppInstalled(String platform) {
        PackageManager pm = getPackageManager();
        try {
            pm.getPackageInfo(getPlatformPackage(platform), PackageManager.GET_ACTIVITIES);
            return true;
        } catch (PackageManager.NameNotFoundException e) {
            return false;
        }
    }

    private String getPlatformPackage(String platform) {
        if ("telegram".equals(platform)) {
            return "org.telegram.messenger";
        } else if ("whatsapp".equals(platform)) {
            return "com.whatsapp";
        } else if ("facebook".equals(platform)) {
            return "com.facebook.katana";
        } else if ("twitter".equals(platform)) {
            return "com.twitter.android";
        } else if ("instagram".equals(platform)) {
            return "com.instagram.android";
        }
        // ... add more platforms as needed ...

        return ""; // Default to no package if platform not recognized
    }


    private Uri saveImageForSharing(Bitmap bitmap, String filename) {
        // Create a path inside your app's cache directory
        File cachePath = new File(getExternalCacheDir(), "share");
        if (!cachePath.exists()) {
            cachePath.mkdirs(); // Make the directory if it doesn't exist
        }

        // Now create the image file inside the "share" directory
        File imageFile = new File(cachePath, filename);
        try (FileOutputStream out = new FileOutputStream(imageFile)) {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out); // PNG is lossless
            out.flush();
        } catch (IOException e) {
            Log.e("RecipeCover", "Error saving image for sharing", e);
            return null;
        }

        // Check if the file exists before attempting to get the URI
        if (imageFile.exists()) {
            Log.d("RecipeCover", "Image file exists: " + imageFile.getAbsolutePath());
            // Get a URI for the file using FileProvider
            Uri imageUri = FileProvider.getUriForFile(this, getApplicationContext().getPackageName() + ".provider", imageFile);
            return imageUri;
        } else {
            Log.e("RecipeCover", "Image file does not exist.");
            // Handle the case where the image file wasn't created properly
            return null;
        }
    }



}