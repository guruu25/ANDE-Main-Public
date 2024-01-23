package com.example.ca1;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class Login extends AppCompatActivity {
    private EditText emailEditText, passwordEditText;
    private Button loginButton;
    private TextView resetPW, newAcc;
    private ProgressDialog loadingBar;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        mAuth = FirebaseAuth.getInstance();

        emailEditText = findViewById(R.id.emailEditText);
        passwordEditText = findViewById(R.id.passwordEditText);
        loginButton = findViewById(R.id.loginButton);
        resetPW = findViewById(R.id.resetPW);
        newAcc = findViewById(R.id.newAcc);
        loadingBar = new ProgressDialog(this);

        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AllowUserToLogin();
            }
        });

        resetPW.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Implement password reset logic if needed
            }
        });

        newAcc.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Handle new account creation
            }
        });
    }

    private void AllowUserToLogin() {
        String email = emailEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString();
        if (TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
            Toast.makeText(Login.this, "Please enter email and password", Toast.LENGTH_SHORT).show();
            return;
        }

        // Sign out any currently signed-in user
        mAuth.signOut();

        // Show progress dialog
        loadingBar.setTitle("Sign In");
        loadingBar.setMessage("Please wait, logging in...");
        loadingBar.show();

        // Authenticate user using Firebase Authentication
        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    loadingBar.dismiss();
                    if (task.isSuccessful()) {
                        // Authentication successful, proceed to the main activity
                        sendToMainActivity();
                        Toast.makeText(Login.this, "Welcome to Delectables", Toast.LENGTH_SHORT).show();
                    } else {
                        // Authentication failed, show an error message
                        Exception exception = task.getException();
                        Toast.makeText(Login.this, "Error: " + exception.getMessage(), Toast.LENGTH_SHORT).show();
                        exception.printStackTrace(); // Print the exception details for debugging
                    }
                });

    }

    private void sendToMainActivity() {
        Intent mainIntent = new Intent(Login.this, profile.class);
        startActivity(mainIntent);
        finish(); // Close the current activity
    }
}
