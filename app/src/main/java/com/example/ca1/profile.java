package com.example.ca1;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

public class profile extends AppCompatActivity {

    private TextView tvPosts, textPosts, tvFollowers, textFollowers, tvFollowing, textFollowing, usernameTextView;
    private Button editProfileButton;
    private ImageView profilePictureImageView;

    private FirebaseFirestore firestore;
    private static final String USER_DOCUMENT_ID_KEY = "psnsxQtlzapfggMKaHc4";
    private SharedPreferences preferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        // Retrieve user document ID from intent
        String userDocumentId = getIntent().getStringExtra("userDocumentId");

        // Initialize Firebase Firestore
        firestore = FirebaseFirestore.getInstance();

        // Initialize SharedPreferences
        preferences = getSharedPreferences("your_preference_file_key", Context.MODE_PRIVATE);

        // Store user document ID in SharedPreferences
        storeUserDocumentIdInLocalStorage(userDocumentId);

        // Initialize views
        tvPosts = findViewById(R.id.tvPosts);
        textPosts = findViewById(R.id.textPosts);
        tvFollowers = findViewById(R.id.tvFollowers);
        textFollowers = findViewById(R.id.textFollowers);
        tvFollowing = findViewById(R.id.tvFollowing);
        textFollowing = findViewById(R.id.textFollowing);
        usernameTextView = findViewById(R.id.username);
        profilePictureImageView = findViewById(R.id.profilePicture);
        editProfileButton = findViewById(R.id.editProfileButton);

        // Set click listener for the "Edit Profile" button
        editProfileButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Handle the click on "Edit Profile" button
                Intent intent = new Intent(profile.this, editProfile.class);
                startActivity(intent);
            }
        });

        // Fetch and display user data
        fetchAndDisplayUserData(userDocumentId);
    }

    // Method to fetch and display user data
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

                                // Now, fetch the number of posts from the "recipes" collection
                                fetchUserPostsCount(userId, username, profilePictureUrl);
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

    // Method to fetch the number of posts from the "recipes" collection
    private void fetchUserPostsCount(String userId, String username, String profilePictureUrl) {
        firestore.collection("recipes")
                .whereEqualTo("userId", userId)
                .get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        if (task.isSuccessful()) {
                            int postsCount = task.getResult().size();

                            // Fetch the number of followers and following from the user document
                            fetchFollowersAndFollowing(userId, username, profilePictureUrl, postsCount);
                        } else {
                            // Task failed with an exception
                            Log.e("ProfileActivity", "Error getting user posts count", task.getException());
                        }
                    }
                });
    }

    // Method to fetch the number of followers and following from the user document
    private void fetchFollowersAndFollowing(String userId, String username, String profilePictureUrl, int postsCount) {
        firestore.collection("users").document(userId)
                .get()
                .addOnCompleteListener(new OnCompleteListener<DocumentSnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<DocumentSnapshot> task) {
                        if (task.isSuccessful()) {
                            DocumentSnapshot document = task.getResult();
                            if (document.exists()) {
                                // Extract data from the user document
                                String followers = String.valueOf(document.getLong("followers"));
                                String following = String.valueOf(document.getLong("following"));

                                // Display user data including the posts count, followers, and following
                                displayUserData(username, String.valueOf(postsCount), followers, following, profilePictureUrl);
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

    // Method to display user data
    private void displayUserData(String username, String posts, String followers, String following, String profilePictureUrl) {
        // Update the views with user data
        tvPosts.setText(posts);
        textPosts.setText("Posts");
        tvFollowers.setText(followers);
        textFollowers.setText("Followers");
        tvFollowing.setText(following);
        textFollowing.setText("Following");

        // Set the username in the TextView
        usernameTextView.setText(username);

        // Load profile picture using Glide (you need to add the Glide library to your dependencies)
        Glide.with(this)
                .load(profilePictureUrl)
                .circleCrop()
                .placeholder(R.drawable.placeholder_image) // You can set a placeholder image
                .error(R.drawable.error_image) // You can set an error image
                .into(profilePictureImageView);
    }

    // Method to store user document ID in SharedPreferences
    private void storeUserDocumentIdInLocalStorage(String userDocumentId) {
        SharedPreferences.Editor editor = preferences.edit();
        editor.putString(USER_DOCUMENT_ID_KEY, userDocumentId);
        editor.apply();
    }
}
