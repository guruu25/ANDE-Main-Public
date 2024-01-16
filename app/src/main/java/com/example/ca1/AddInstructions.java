package com.example.ca1;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;

import com.example.ca1.AddFood.RecycleViewActivity;

public class AddInstructions extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_instructions);

        ImageButton btnBack = findViewById(R.id.backButtonInstructions);
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Navigate back to RecycleViewActivity
                Intent intent = new Intent(AddInstructions.this, RecycleViewActivity.class);
                startActivity(intent);

            }
        });

        Button postButton = findViewById(R.id.postButton);

        // Set OnClickListener for the Post button
        postButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Create an Intent to navigate back to the homepage
                Intent intent = new Intent(AddInstructions.this, Homepage.class);
                startActivity(intent);

                // Finish the current activity to remove it from the back stack
                finish();
            }
        });
    }
}
