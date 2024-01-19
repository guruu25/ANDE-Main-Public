package com.example.ca1;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

public class ConfirmDeleteAccount extends AppCompatActivity implements View.OnClickListener {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_confirm_delete_account);
    }

    @Override
    public void onClick(View v) {
        if (v.getId() == R.id.btnConfirmDeleteAccNo) {
            Intent i = new Intent(this, Settings.class);
            startActivity(i);
        }

        else if (v.getId() == R.id.btnConfirmDeleteAccYes) {
            //TODO: Implement functionality for account deletion

            // Display "Account deleted successfully!" message
            Intent i = new Intent(this, AccountDeleted.class);
            startActivity(i);
        }
    }
}