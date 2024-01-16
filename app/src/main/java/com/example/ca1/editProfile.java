package com.example.ca1;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class editProfile extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        ImageView backButton = findViewById(R.id.backArrow);
        Button updateProfileButton = findViewById(R.id.profle_update_btn);
        TextView logoutButton = findViewById(R.id.logout_btn);

        backButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Handle back button click, e.g., go back to the previous activity
                Intent intent = new Intent(editProfile.this, profile.class);
                startActivity(intent);
            }
        });

        updateProfileButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Handle update profile button click, e.g., navigate to a profile update activity
                Intent intent = new Intent(editProfile.this, profile.class);
                startActivity(intent);
            }
        });

        logoutButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Handle logout button click, e.g., navigate to the login screen
                Intent intent = new Intent(editProfile.this, SplashScreen.class);
                startActivity(intent);
                // You might want to clear any user session data or perform logout actions
                // depending on your authentication system.
            }
        });
    }
}
