package com.example.ca1;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;

public class Register extends AppCompatActivity {
    private EditText nameEditText;
    private EditText emailEditText;
    private EditText passwordEditText;
    private EditText confirmPasswordEditText;
    private Button registerButton;
    private TextView loginText;
    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        // Initialize the UI elements
        nameEditText = findViewById(R.id.nameEditText);
        emailEditText = findViewById(R.id.emailEditText);
        passwordEditText = findViewById(R.id.passwordEditText);
        confirmPasswordEditText = findViewById(R.id.confirmPasswordEditText);
        registerButton = findViewById(R.id.registerButton);
        loginText = findViewById(R.id.loginText);

        // Initialize SharedPreferences
        sharedPreferences = getSharedPreferences("MyPrefs", Context.MODE_PRIVATE);

        // Set a click listener for the "Already have an account? Login" text view
        loginText.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Start the Login activity when clicked
                Intent intent = new Intent(Register.this, Login.class);
                startActivity(intent);
            }
        });

        // Set a click listener for the registration button
        registerButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Get the user inputs
                String name = nameEditText.getText().toString();
                String email = emailEditText.getText().toString();
                String password = passwordEditText.getText().toString();
                String confirmPassword = confirmPasswordEditText.getText().toString();

                // Perform registration validation (you can add more validation here)
                if (name.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
                    // Show an error message if any field is empty
                    Toast.makeText(Register.this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
                } else if (!password.equals(confirmPassword)) {
                    // Show an error message if passwords don't match
                    Toast.makeText(Register.this, "Passwords do not match", Toast.LENGTH_SHORT).show();
                } else {
                    // Save the user's name to SharedPreferences
                    saveUserNameToPrefs(name);

                    // Registration successful, create a new user in the "users" collection
                    addUserToFirestore(name, email, confirmPassword);

                    // Navigate to the PreQuiz activity or any other activity as needed
                    Intent intent = new Intent(Register.this, Pre_Quiz.class);
                    startActivity(intent);
                }
            }
        });
    }

    private void saveUserNameToPrefs(String userName) {
        // Save the user's name to SharedPreferences
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString("userName", userName);
        editor.apply();
    }

    private void addUserToFirestore(String name, String email, String password) {
        // Initialize Firestore
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        // Create a new user document in the "users" collection
        Map<String, Object> user = new HashMap<>();
        user.put("name", name);
        user.put("email", email);
        user.put("password", password);
        user.put("profilePicture", "https://firebasestorage.googleapis.com/v0/b/ande-f7f9d.appspot.com/o/chef3.png?alt=media&token=909b0a68-0d5f-4ef6-b8a6-2fa9e34508e8");

        // Add the user document to the collection
        db.collection("users")
                .add(user)
                .addOnSuccessListener(documentReference -> {
                    // Document added successfully
                    Log.d("Register", "User added with ID: " + documentReference.getId());
                })
                .addOnFailureListener(e -> {
                    // Handle errors here
                    Log.e("Register", "Error adding user", e);
                });
    }
}
