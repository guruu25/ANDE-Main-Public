package com.example.ca1;

import android.app.ProgressDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class Login extends AppCompatActivity {
    private EditText emailEditText, passwordEditText;
    private Button loginButton;
    private TextView resetPW, newAcc;
    private ProgressDialog loadingBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);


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
                Intent mainIntent = new Intent(Login.this, Register.class);
                startActivity(mainIntent);
            }
        });
    }

    private void AllowUserToLogin() {
        String email = emailEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString().trim();
        if (TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
            Toast.makeText(Login.this, "Please enter username and password", Toast.LENGTH_SHORT).show();
            return;
        }

        // Show progress dialog
        loadingBar.setTitle("Login");
        loadingBar.setMessage("Please wait, checking credentials...");
        loadingBar.setCanceledOnTouchOutside(false);
        loadingBar.show();

        // Query Firestore to validate user credentials
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collection("users")
                .whereEqualTo("email", email)
                .whereEqualTo("password", password)
                .get()
                .addOnCompleteListener(task -> {
                    loadingBar.dismiss();
                    if (task.isSuccessful() && !task.getResult().isEmpty()) {
                        // Authentication successful
                        DocumentSnapshot document = task.getResult().getDocuments().get(0);
                        String userDocId = document.getId();
                        // Save the userDocId in SharedPreferences
                        saveUserDocumentId(userDocId);
                        sendToMainActivity();
                        Toast.makeText(Login.this, "Welcome to Delectables", Toast.LENGTH_SHORT).show();
                    } else {
                        // Authentication failed
                        Toast.makeText(Login.this, "Authentication failed. Please check your credentials", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void saveUserDocumentId(String userDocId) {
        SharedPreferences sharedPreferences = getSharedPreferences("AppPrefs", MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString("UserDocId", userDocId);
        editor.apply();
    }

    private void sendToMainActivity() {
        Intent mainIntent = new Intent(Login.this, Homepage.class);
        startActivity(mainIntent);
        finish(); // Close the current activity
    }
}
