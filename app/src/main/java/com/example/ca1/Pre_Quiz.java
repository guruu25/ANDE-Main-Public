package com.example.ca1;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class Pre_Quiz extends AppCompatActivity {
    private Button takeQuizButton;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pre_quiz);

        // Initialize the "Take Quiz" button
        takeQuizButton = findViewById(R.id.takeQuizButton);

        // Set a click listener for the "Take Quiz" button
        takeQuizButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Navigate to the Quiz activity
                Intent intent = new Intent(Pre_Quiz.this, Quiz.class);
                startActivity(intent);
            }
        });
    }
}
