package com.example.ca1;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class Pre_Quiz extends AppCompatActivity {
    private Button takeQuizButton;
    private TextView greetingTextView;
    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pre_quiz);

        // Initialize views
        takeQuizButton = findViewById(R.id.takeQuizButton);
        greetingTextView = findViewById(R.id.textView2);

        // Initialize SharedPreferences
        sharedPreferences = getSharedPreferences("MyPrefs", Context.MODE_PRIVATE);

        // Set the greeting text dynamically based on the user's name
        updateGreetingText();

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

    private void updateGreetingText() {
        // Retrieve the user's name from SharedPreferences
        String userName = getUserNameFromPrefs();

        // Set the greeting text dynamically
        greetingTextView.setText("Hi " + userName + ",");
    }

    private String getUserNameFromPrefs() {
        // Retrieve the user's name from SharedPreferences
        return sharedPreferences.getString("userName", "");
    }
}
