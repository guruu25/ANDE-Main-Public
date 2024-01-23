package com.example.ca1;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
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

    private EditText newEmailEditText, newPasswordEditText, newUsernameEditText; // Add other EditText fields as needed

    private FirebaseFirestore firestore;
    private FirebaseUser currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        firestore = FirebaseFirestore.getInstance();
        currentUser = FirebaseAuth.getInstance().getCurrentUser();

        ImageView backButton = findViewById(R.id.backArrow);
        Button updateProfileButton = findViewById(R.id.profle_update_btn);
        TextView logoutButton = findViewById(R.id.logout_btn);

        newEmailEditText = findViewById(R.id.profile_change_email);
        newUsernameEditText = findViewById(R.id.profile_change_username);

        backButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Handle back button click, e.g., go back to the previous activity
                Intent intent = new Intent(editProfile.this, profile.class);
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
                // Handle logout button click, e.g., navigate to the login screen
                Intent intent = new Intent(editProfile.this, SplashScreen.class);
                startActivity(intent);
                // You might want to clear any user session data or perform logout actions
                // depending on your authentication system.
            }
        });
    }

    // Method to perform input validation
    private boolean isValidInput() {
        // Validate new email, password, and username (you can add more validations for other fields)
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

        // Create a map with the updated user data
        Map<String, Object> updatedData = new HashMap<>();
        updatedData.put("username", newUsername);

        // Update the user email
        currentUser.updateEmail(newEmail)
                .addOnCompleteListener(new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {
                        if (task.isSuccessful()) {
                            // Email updated successfully, now update the username
                            firestore.collection("users").document(currentUser.getUid())
                                    .update(updatedData)
                                    .addOnCompleteListener(new OnCompleteListener<Void>() {
                                        @Override
                                        public void onComplete(@NonNull Task<Void> task) {
                                            if (task.isSuccessful()) {
                                                // Username updated successfully
                                                Toast.makeText(editProfile.this, "Email and username updated successfully", Toast.LENGTH_SHORT).show();
                                                // You can navigate back to the profile activity or perform other actions
                                            } else {
                                                // Failed to update username
                                                Toast.makeText(editProfile.this, "Failed to update username. Please try again.", Toast.LENGTH_SHORT).show();
                                            }
                                        }
                                    });
                        } else {
                            // Failed to update email
                            Toast.makeText(editProfile.this, "Failed to update email. Please try again.", Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }

    // Method to validate the email format
    private boolean isValidEmail(String email) {
        // Add your email validation logic here
        return !TextUtils.isEmpty(email) && android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }

    // Method to validate the password using regex
    private boolean isValidPassword(String password) {
        // Use your preferred password validation regex
        // For example, requiring at least 8 characters, including one uppercase letter, one lowercase letter, and one digit
        String passwordRegex = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)[a-zA-Z\\d]{8,}$";
        return password.matches(passwordRegex);
    }
}
