package com.example.ca1;

import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.io.IOException;
import java.util.regex.Pattern;

public class Login extends AppCompatActivity {
    private EditText emailEditText;
    private EditText passwordEditText;
    private Button loginButton;
    private TextView newAcc;
    private static final Pattern PASSWORD_PATTERN = Pattern.compile("^(?=.*[A-Z])(?=.*[a-z])(?=.*\\d).{8,}$");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        emailEditText = findViewById(R.id.emailEditText);
        passwordEditText = findViewById(R.id.passwordEditText);
        loginButton = findViewById(R.id.loginButton);
        newAcc = findViewById(R.id.newAcc);

        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String email = emailEditText.getText().toString().trim();
                String password = passwordEditText.getText().toString();

                if (TextUtils.isEmpty(email) || !isValidEmail(email)) {
                    Toast.makeText(Login.this, "Please enter a valid email address", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (TextUtils.isEmpty(password) || !isValidPassword(password)) {
                    Toast.makeText(Login.this, "Password must be at least 8 characters long and contain an uppercase letter, a lowercase letter, and a digit.", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Send a request to your server-side API for authentication
                authenticateUser(email, password);
            }
        });

        newAcc.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Start the Register activity when clicked
                Intent intent = new Intent(Login.this, Register.class);
                startActivity(intent);
            }
        });
    }

    private boolean isValidEmail(CharSequence email) {
        return !TextUtils.isEmpty(email) && Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }

    private boolean isValidPassword(String password) {
        return PASSWORD_PATTERN.matcher(password).matches();
    }

    // This is where you would add your server-side authentication logic
    private void authenticateUser(final String email, final String password) {
        // Replace this with your actual authentication logic, e.g., checking with a server
        boolean authenticationResult = isValidUser(email, password);

        if (authenticationResult) {
            // Authentication successful, start the Homepage activity
            Intent intent = new Intent(Login.this, Homepage.class);
            startActivity(intent);
        } else {
            // Authentication failed, show an error message
            Toast.makeText(Login.this, "Login failed, please try again", Toast.LENGTH_SHORT).show();
        }
    }

    // Replace this with your actual authentication logic, e.g., checking with a server
    private boolean isValidUser(String email, String password) {
        return email.equals("user") && password.equals("123");
    }
}
