package com.example.ca1;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class Login extends AppCompatActivity {
    private EditText emailEditText;
    private EditText passwordEditText;
    private Button loginButton;
    private TextView newAcc; // Reference to the "No Account? Join Us!" text view

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Initialize the UI elements
        emailEditText = findViewById(R.id.emailEditText);
        passwordEditText = findViewById(R.id.passwordEditText);
        loginButton = findViewById(R.id.loginButton);
        newAcc = findViewById(R.id.newAcc); // Initialize the "No Account? Join Us!" text view

        // Set a click listener for the login button
        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Get the email and password entered by the user
                String email = emailEditText.getText().toString().trim(); // Remove leading/trailing spaces
                String password = passwordEditText.getText().toString();

                // Add input validation
                if (email.isEmpty() || password.isEmpty()) {
                    Toast.makeText(Login.this, "Please enter both email and password", Toast.LENGTH_SHORT).show();
                    return;
                }

                // You can add your authentication logic here (e.g., check with a backend server)
                if (isValidUser(email, password)) {
                    // Authentication successful, start the Homepage activity
                    Intent intent = new Intent(Login.this, MainActivity.class);
                    startActivity(intent);
                } else {
                    // Authentication failed, show an error message
                    Toast.makeText(Login.this, "Login failed, please try again", Toast.LENGTH_SHORT).show();
                }
            }
        });

        // Set a click listener for the "No Account? Join Us!" text view
        newAcc.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Start the Register activity when clicked
                Intent intent = new Intent(Login.this, Register.class);
                startActivity(intent);
            }
        });
    }

    // Replace this with your actual authentication logic, e.g., checking with a server
    private boolean isValidUser(String email, String password) {
        return email.equals("user") && password.equals("123");
    }
}
