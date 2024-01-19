package com.example.ca1;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

public class ChangePassword extends AppCompatActivity implements View.OnClickListener {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_change_password);
    }

    @Override
    public void onClick(View v) {
        if (v.getId() == R.id.btnChangePasswordBack) {
            Intent i = new Intent(this, Settings.class);
            startActivity(i);
        }

        else if (v.getId() == R.id.btnChangePasswordUpdate) {
            //TODO:
            // 1. Validate Password
            // 2. Update Password in Database

            // Re-direct to PasswordUpdatedActivity
            Intent i = new Intent(this, PasswordUpdated.class);
            startActivity(i);
        }
    }
}