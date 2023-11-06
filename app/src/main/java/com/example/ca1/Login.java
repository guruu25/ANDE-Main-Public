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

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class Login extends AppCompatActivity {
    private EditText emailEditText;
    private EditText passwordEditText;
    private Button loginButton;
    private TextView newAcc;
    private static final Pattern PASSWORD_PATTERN = Pattern.compile("^(?=.*[A-Z])(?=.*[a-z])(?=.*\\d).{8,}$");
    private static final String BASE_URL = "jdbc:mysql://aws.connect.psdb.cloud:3306/ande?user=root&password=rootU&serverTimezone=UTC";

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

    private void authenticateUser(final String email, final String password) {
        class AuthenticateUserTask extends AsyncTask<Void, Void, Boolean> {
            @Override
            protected Boolean doInBackground(Void... voids) {
                // Send a request to your server API for user authentication
                try {
                    OkHttpClient client = new OkHttpClient();
                    String apiUrl = BASE_URL + "/login.php"; // Replace with your API endpoint
                    String urlWithParams = apiUrl + "?email=" + email + "&password=" + password;

                    Request request = new Request.Builder()
                            .url(urlWithParams)
                            .build();

                    Response response = client.newCall(request).execute();
                    if (response.isSuccessful()) {
                        String responseBody = response.body().string();
                        return responseBody.equals("success");
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                }
                return false;
            }

            @Override
            protected void onPostExecute(Boolean success) {
                if (success) {
                    // Authentication successful, start the Homepage activity
                    Intent intent = new Intent(Login.this, Homepage.class);
                    startActivity(intent);
                } else {
                    // Authentication failed, show an error message
                    Toast.makeText(Login.this, "Login failed, please try again", Toast.LENGTH_SHORT).show();
                }
            }
        }

        AuthenticateUserTask authenticateUserTask = new AuthenticateUserTask();
        authenticateUserTask.execute();
    }
}
