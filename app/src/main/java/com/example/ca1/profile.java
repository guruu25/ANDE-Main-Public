package com.example.ca1;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.nfc.Tag;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import com.bumptech.glide.Glide;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class profile extends AppCompatActivity {

    private TextView tvPosts, textPosts, tvFollowers, textFollowers, tvFollowing, textFollowing, usernameTextView;
    private Button editProfileButton;
    private ImageView profilePictureImageView;

    private GridView gridViewPosts;
    private ArrayList<Map<String, String>> postImageUrls; // List to store post image URLs

    private FirebaseFirestore firestore;
    private SharedPreferences preferences;

    private static final String SHARED_PREFS_FILE = "AppPrefs";
    private static final String USER_DOCUMENT_ID_KEY = "UserDocId";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        firestore = FirebaseFirestore.getInstance();

        preferences = getSharedPreferences(SHARED_PREFS_FILE, Context.MODE_PRIVATE);

        // Get the chefDocumentId from the intent
        String chefDocumentId = getIntent().getStringExtra("chefDocumentId");

        tvPosts = findViewById(R.id.tvPosts);
        textPosts = findViewById(R.id.textPosts);
        tvFollowers = findViewById(R.id.tvFollowers);
        textFollowers = findViewById(R.id.textFollowers);
        tvFollowing = findViewById(R.id.tvFollowing);
        textFollowing = findViewById(R.id.textFollowing);
        usernameTextView = findViewById(R.id.username);
        profilePictureImageView = findViewById(R.id.profilePicture);
        editProfileButton = findViewById(R.id.editProfileButton);

        gridViewPosts = findViewById(R.id.gridViewPosts);
        postImageUrls = new ArrayList<>();

        editProfileButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(profile.this, editProfile.class));
            }
        });

        // Use chefDocumentId instead of getUserDocumentId()
        if (chefDocumentId != null) {
            fetchAndDisplayUserData(chefDocumentId);
        } else {
            Log.e("profile", "No chef document ID found in Intent.");
            // Handle the case where there is no chef ID found
        }
    }


    // Method to retrieve the user document ID from SharedPreferences
    private String getUserDocumentId() {
        // Return the user document ID or null if not found
        return preferences.getString(USER_DOCUMENT_ID_KEY, null);
    }

    // Method to fetch and display user data including counts from subcollections
    private void fetchAndDisplayUserData(String userId) {
        firestore.collection("users").document(userId)
                .get()
                .addOnCompleteListener(new OnCompleteListener<DocumentSnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<DocumentSnapshot> task) {
                        if (task.isSuccessful()) {
                            DocumentSnapshot document = task.getResult();
                            if (document.exists()) {
                                // Extract data from the user document
                                String username = document.getString("username");
                                String profilePictureUrl = document.getString("profilePicture");

                                // Fetch the number of posts, followers, and following from subcollections
                                fetchSubcollectionCounts(userId, username, profilePictureUrl);
                            } else {
                                // Document does not exist
                                Log.d("ProfileActivity", "No such user document");
                            }
                        } else {
                            // Task failed with an exception
                            Log.e("ProfileActivity", "Error getting user document", task.getException());
                        }
                    }
                });
    }

    // Method to fetch the number of posts, followers, and following from subcollections
    private void fetchSubcollectionCounts(String userId, String username, String profilePictureUrl) {
        firestore.collection("users").document(userId).collection("posts")
                .get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        if (task.isSuccessful()) {
                            int postsCount = task.getResult().size();

                            // Now fetch the number of followers from the "followers" subcollection
                            fetchSubcollectionCount(userId, "followers", username, profilePictureUrl, postsCount);
                        } else {
                            // Task failed with an exception
                            Log.e("ProfileActivity", "Error getting user posts count", task.getException());
                        }
                    }
                });
    }

    // Method to fetch the number of documents in a specific subcollection
    private void fetchSubcollectionCount(String userId, String subcollectionName, String username, String profilePictureUrl, int postsCount) {
        firestore.collection("users").document(userId).collection(subcollectionName)
                .get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        if (task.isSuccessful()) {
                            int subcollectionCount = task.getResult().size();

                            // Display user data including the posts count and subcollection counts
                            displayUserData(username, String.valueOf(postsCount), String.valueOf(subcollectionCount), profilePictureUrl);
                        } else {
                            // Task failed with an exception
                            Log.e("ProfileActivity", "Error getting user " + subcollectionName + " count", task.getException());
                        }
                    }
                });
    }

    // Method to display user data
    private void displayUserData(String username, String posts, String subcollectionCount, String profilePictureUrl) {
        // Update the views with user data
        tvPosts.setText(posts);
        textPosts.setText("Posts");
        tvFollowers.setText(subcollectionCount);
        textFollowers.setText("Followers");
        tvFollowing.setText(subcollectionCount); // Assuming the "following" count is the same as "followers"
        textFollowing.setText("Following");

        // Set the username in the TextView
        usernameTextView.setText(username);

        // Load profile picture using Glide (you need to add the Glide library to your dependencies)
        Glide.with(this)
                .load(profilePictureUrl)
                .circleCrop()
                .placeholder(R.drawable.placeholder_image) // You can set a placeholder image
                .into(profilePictureImageView);

        // Fetch and display post images in the GridView
        fetchPostImageUrls(getUserDocumentId());
    }


    // Method to fetch post image URLs from the "posts" subcollection
    private void fetchPostImageUrls(String userId) {
        firestore.collection("users").document(userId).collection("posts")
                .get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        if (task.isSuccessful()) {
                            int totalRecipes = task.getResult().size();
                            int fetchedCount = 0;
                            Log.d("fetchRwcipe", "total " + totalRecipes);
                            List<DocumentSnapshot> documents =  task.getResult().getDocuments();

                            for (QueryDocumentSnapshot document : task.getResult()) {
                                Log.d("fetchRwcipe", document.getId() + " => " + document.getData());
                                Map<String, Object> ref = (Map<String, Object>) document.getData();
                                for (Map.Entry<String, Object> item : ref.entrySet()) {
                                    DocumentReference docRef = (DocumentReference) item.getValue();
                                    fetchRecipeImageUrl(docRef.getId(), totalRecipes, ++fetchedCount);

                                }
                            }
                        } else {
                            // Task failed with an exception
                            Log.e("ProfileActivity", "Error getting post document IDs", task.getException());
                        }
                    }
                });
    }

    // Method to fetch the image URL for a specific recipe document ID
    private void fetchRecipeImageUrl(String recipeId, int totalRecipes, int fetchedCount) {
        firestore.collection("recipes").document(recipeId)
                .get()
                .addOnCompleteListener(new OnCompleteListener<DocumentSnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<DocumentSnapshot> task) {
                        if (task.isSuccessful()) {
                            DocumentSnapshot recipeDocument = task.getResult();
                            if (recipeDocument.exists()) {
                                // Assuming the recipes have an "imageUrl" field, adjust it based on your data structure
                                String imageUrl = recipeDocument.getString("foodImg");
                                Map<String, String> recipe = new HashMap<String, String>();
                                recipe.put("recipeId", recipeId);
                                recipe.put("imgUrl", imageUrl);
                                postImageUrls.add(recipe);

                                // Check if all images are fetched
                                if (fetchedCount == totalRecipes) {
                                    setupGridView();
                                }
                            } else {
                                // Recipe document does not exist
                                Log.d("ProfileActivity", "No such recipe document");
                            }
                        } else {
                            // Task failed with an exception
                            Log.e("ProfileActivity", "Error getting recipe document", task.getException());
                        }
                    }
                });
    }



    // Method to set up the GridView with post images
    private void setupGridView() {
        // Create an adapter to populate the GridView with post images
        ArrayAdapter<Map<String, String>> adapter = new ArrayAdapter<Map<String, String>>(this, android.R.layout.simple_list_item_1, postImageUrls) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                ImageView imageView;

                if (convertView == null) {
                    imageView = new ImageView(getContext());

                    imageView.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            Toast.makeText(view.getContext(), postImageUrls.get(position).get("recipeId"), Toast.LENGTH_SHORT).show();
                            Intent mainIntent = new Intent(profile.this, RecipeCover.class);
                            mainIntent.putExtra("recipeDocumentId", postImageUrls.get(position).get("recipeId"));
                            startActivity(mainIntent);

                        }
                    });

                    imageView.setLayoutParams(new GridView.LayoutParams(250, 250)); // Set the desired size
                    imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);
                    imageView.setPadding(4, 4, 4, 4);
                } else {
                    imageView = (ImageView) convertView;
                }

                // Load post image using Glide (add Glide library to dependencies)
                Glide.with(getContext())
                        .load(postImageUrls.get(position).get("imgUrl"))
                        .into(imageView);

                return imageView;
            }
        };

        // Set the adapter to the GridView
        gridViewPosts.setAdapter(adapter);
    }
}
