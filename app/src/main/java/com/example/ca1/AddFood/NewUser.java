package com.example.ca1.AddFood;

import static com.example.ca1.R.*;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;

import androidx.appcompat.app.AppCompatActivity;

public class NewUser extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(layout.activity_add_ingredients);

        EditText enterName = findViewById(id.editTextIngredient);
        Button submitButton = findViewById(id.submitButton);
        ImageButton backButton = findViewById(id.backButtonFood);

        submitButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String name = enterName.getText().toString().trim();

                // Check if the name is not empty before inserting into the database
                if (!name.isEmpty()) {
                    DatabaseHandler db = new DatabaseHandler(NewUser.this);
                    db.addFood(new Contact(name));
                    // Navigate back to MainActivity after adding the user
                    Intent intent = new Intent(NewUser.this, com.example.ca1.AddFood.AddIngredients.class);
                    startActivity(intent);
                    finish(); // Close AddUserActivity to prevent stacking activities
                }
            }
        });

        backButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Navigate back to MainActivity without adding the user
                Intent intent = new Intent(NewUser.this, com.example.ca1.AddFood.AddIngredients.class);
                startActivity(intent);
                finish(); // Close AddUserActivity to prevent stacking activities
            }
        });
    }
}
