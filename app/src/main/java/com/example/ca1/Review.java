package com.example.ca1;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.provider.ContactsContract;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;

public class Review extends AppCompatActivity {

    private Button buttonIdEatAgain;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_review);

        // Find the back arrow button by ID
        ImageButton backButton = findViewById(R.id.backButton);

        // Set OnClickListener for the back arrow button
        backButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Handle the click on the back arrow button
                finish(); // This will finish the current activity and go back to the previous one
            }
        });

       buttonIdEatAgain = findViewById(R.id.buttonIdEatAgain);

       buttonIdEatAgain.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Handle the click on the "I'd Eat Again" button
                // Change the color when clicked (for example, to red)
                buttonIdEatAgain.setBackgroundColor(Color.RED);
            }
        });

        // Find the post review button by ID
        Button postReviewButton = findViewById(R.id.buttonPostReview);

        // Set OnClickListener for the post review button
        postReviewButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Handle the click on the post review button
                // You can add your logic here to post the review or navigate to the next activity
                // For example:
                Intent intent = new Intent(Review.this, profile.class);
                startActivity(intent);
            }
        });
    }
}
