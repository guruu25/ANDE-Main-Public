package com.example.ca1;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class profile extends AppCompatActivity {

    private TextView tvPosts, textPosts, tvFollowers, textFollowers, tvFollowing, textFollowing;
    private Button editProfileButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        // Initialize views
        tvPosts = findViewById(R.id.tvPosts);
        textPosts = findViewById(R.id.textPosts);
        tvFollowers = findViewById(R.id.tvFollowers);
        textFollowers = findViewById(R.id.textFollowers);
        tvFollowing = findViewById(R.id.tvFollowing);
        textFollowing = findViewById(R.id.textFollowing);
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

        // Fetch and display user data (you need to implement this logic)
        // For now, let's assume some sample data
        displayUserData("YourUsername", "250", "300", "400");
    }

    // Method to display user data
    private void displayUserData(String username, String posts, String followers, String following) {
        // Update the views with user data
        tvPosts.setText(posts);
        textPosts.setText("Posts");
        tvFollowers.setText(followers);
        textFollowers.setText("Followers");
        tvFollowing.setText(following);
        textFollowing.setText("Following");

        // Set the username in the TextView
        TextView usernameTextView = findViewById(R.id.username);
        usernameTextView.setText(username);
    }
}
