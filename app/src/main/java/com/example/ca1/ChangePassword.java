package com.example.ca1;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.regex.Pattern;

public class ChangePassword extends AppCompatActivity implements View.OnClickListener {

    String loggedInUserId;
    private SharedPreferences sharedPreferences;
    private static final String SHARED_PREFS_FILE = "AppPrefs";
    private static final String USER_DOCUMENT_ID_KEY = "UserDocId";
    EditText passwordEditText;
    EditText confirmPasswordEditText;
    private static final Pattern PASSWORD_PATTERN = Pattern.compile("^(?=.*[A-Z])(?=.*[a-z])(?=.*\\d).{8,}$");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_change_password);
        passwordEditText = findViewById(R.id.editTextChangePwNewPw);
        confirmPasswordEditText = findViewById(R.id.editTextChangePwConfirmPw);

        sharedPreferences = getSharedPreferences(SHARED_PREFS_FILE, Context.MODE_PRIVATE);
        loggedInUserId = sharedPreferences.getString(USER_DOCUMENT_ID_KEY, null);
    }

    @Override
    public void onClick(View v) {
        if (v.getId() == R.id.btnChangePasswordBack) {
            Intent i = new Intent(this, Settings.class);
            startActivity(i);
        }

        else if (v.getId() == R.id.btnChangePasswordUpdate) {

            // Get the user inputs
            String newPassword = passwordEditText.getText().toString();
            String confirmPassword = confirmPasswordEditText.getText().toString();

            // Perform registration validation (you can add more validation here)
            if (newPassword.isEmpty() || confirmPassword.isEmpty()) {
                // Show an error message if any field is empty
                Toast.makeText(ChangePassword.this, "Please fill in all fields", Toast.LENGTH_LONG).show();
            }
            else if (!newPassword.equals(confirmPassword)) {
                // Show an error message if passwords don't match
                Toast.makeText(ChangePassword.this, "Passwords do not match", Toast.LENGTH_LONG).show();
            }
            else if (!isValidPassword(newPassword)) {
                // Show an error message if password does not meet criteria
                Toast.makeText(ChangePassword.this, "Password must be at least 8 characters long and contain an uppercase letter, a lowercase letter, and a digit.", Toast.LENGTH_LONG).show();
            }
            else {
                FirebaseFirestore db = FirebaseFirestore.getInstance();

                // Get the reference to the user document in the 'users' collection
                DocumentReference userRef = db.collection("users").document(loggedInUserId);

                // Update the 'password' field
                userRef.update("password", newPassword)
                        .addOnSuccessListener(new OnSuccessListener<Void>() {
                            @Override
                            public void onSuccess(Void aVoid) {
                                // Password update successful

                                // Re-direct to PasswordUpdatedActivity
                                Intent i = new Intent(ChangePassword.this, PasswordUpdated.class);
                                startActivity(i);
                            }
                        })
                        .addOnFailureListener(new OnFailureListener() {
                            @Override
                            public void onFailure(@NonNull Exception e) {
                                // Show error message
                                Toast.makeText(ChangePassword.this, "Failed to update password", Toast.LENGTH_LONG).show();
                            }
                        });
            }
        }
    }

    private boolean isValidPassword(String password) {
        return PASSWORD_PATTERN.matcher(password).matches();
    }
}