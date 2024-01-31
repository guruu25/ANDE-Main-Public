package com.example.ca1;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class editProfile extends AppCompatActivity {

    private EditText newEmailEditText, newUsernameEditText; // Remove unused newPasswordEditText
    private FirebaseFirestore firestore;

    private SharedPreferences preferences;

    private String currentUserId;
    private static final String TAG = "EditProfile";
    private static final String SHARED_PREFS_FILE = "AppPrefs";
    private static final String USER_DOCUMENT_ID_KEY = "UserDocId";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        firestore = FirebaseFirestore.getInstance();


        preferences = getSharedPreferences(SHARED_PREFS_FILE, Context.MODE_PRIVATE);
        currentUserId = preferences.getString(USER_DOCUMENT_ID_KEY, null);

        ImageView backButton = findViewById(R.id.backArrow);
        Button updateProfileButton = findViewById(R.id.profle_update_btn);
        TextView logoutButton = findViewById(R.id.logout_btn);

        newEmailEditText = findViewById(R.id.profile_change_email);
        newUsernameEditText = findViewById(R.id.profile_change_username);

        backButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Handle back button click, e.g., go back to the previous activity
                Intent intent = new Intent(editProfile.this, MyProfile.class);
                startActivity(intent);
            }
        });

        updateProfileButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Perform input validation
                if (isValidInput()) {
                    // If input is valid, update the user profile
                    updateProfile();
                } else {
                    // If input is not valid, display an error message
                    Toast.makeText(editProfile.this, "Invalid input. Please check your data.", Toast.LENGTH_SHORT).show();
                }
            }
        });

        logoutButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Clear all shared preferences
                SharedPreferences.Editor editor = preferences.edit();
                editor.clear();
                editor.apply();

                // Handle logout button click, e.g., navigate to the login screen
                Intent intent = new Intent(editProfile.this, SplashScreen.class);
                startActivity(intent);

            }
        });
    }

        // Method to perform input validation
    private boolean isValidInput() {
        // Validate new email and username (you can add more validations for other fields)
        String newEmail = newEmailEditText.getText().toString().trim();
        String newUsername = newUsernameEditText.getText().toString().trim();

        if (!isValidEmail(newEmail) || TextUtils.isEmpty(newUsername)) {
            newEmailEditText.setError("Enter a valid email");
            newUsernameEditText.setError("Enter a valid username");
            return false;
        }

        // Add more validation checks for other fields if needed

        return true;
    }


    // Method to update the user profile in the Firebase user database
    private void updateProfile() {
        String newEmail = newEmailEditText.getText().toString().trim();
        String newUsername = newUsernameEditText.getText().toString().trim();

        // Fetch the user document ID

        if (currentUserId != null) {
            Log.d(TAG, "User Document ID: " + currentUserId); // Log the user document ID

            // Update the username directly in Firestore
            Map<String, Object> updates = new HashMap<>();
            updates.put("email", newEmail);
            updates.put("username", newUsername);

            firestore.collection("users").document(currentUserId)
                    .update(updates)
                    .addOnCompleteListener(updateTask -> {
                        if (updateTask.isSuccessful()) {
                            // Username updated successfully
                            Toast.makeText(editProfile.this, "Email and username updated successfully", Toast.LENGTH_SHORT).show();
                            // You can navigate back to the profile activity or perform other actions
                        } else {
                            // Failed to update username
                            Toast.makeText(editProfile.this, "Failed to update username. Please try again.", Toast.LENGTH_SHORT).show();
                        }
                    });
        } else {
            // User or document ID not found
            Toast.makeText(editProfile.this, "User or document ID not found. Please try again.", Toast.LENGTH_SHORT).show();
        }
    }




    // Method to fetch the user document ID from SharedPreferences
    private String getUserDocumentId() {
        // Return the user document ID or null if not found
        return preferences.getString(USER_DOCUMENT_ID_KEY, null);
    }

    // Method to validate the email format
    private boolean isValidEmail(String email) {
        // Add your email validation logic here
        return !TextUtils.isEmpty(email) && android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }
}
