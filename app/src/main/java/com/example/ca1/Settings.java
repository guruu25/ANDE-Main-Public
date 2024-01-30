package com.example.ca1;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

public class Settings extends AppCompatActivity implements View.OnClickListener {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);
    }

    @Override
    public void onClick(View v) {
        if (v.getId() == R.id.btnSettingsBack) {
            Intent i = new Intent(this, MyProfile.class);
            startActivity(i);
        }

        else if (v.getId() == R.id.btnChangePassword) {
            Intent i = new Intent(this, ChangePassword.class);
            startActivity(i);
        }

        else if (v.getId() == R.id.btnTakeQuizAgain) {
            Intent i = new Intent(this, Quiz.class);
            startActivity(i);
        }

        else if (v.getId() == R.id.btnLogout) {
            Intent i = new Intent(this, ConfirmLogout.class);
            startActivity(i);
        }

        else if (v.getId() == R.id.btnDeleteAccount) {
            Intent i = new Intent(this, ConfirmDeleteAccount.class);
            startActivity(i);
        }
    }
}