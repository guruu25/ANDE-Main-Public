package com.example.ca1;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;

public class ConfirmLogout extends Activity implements View.OnClickListener {

    private SharedPreferences sharedPreferences;
    private String KEY_USER_DOC_ID = "UserDocId";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_confirm_logout);
    }

    @Override
    public void onClick(View v) {
        if (v.getId() == R.id.btnConfirmLogoutNo) {
            Intent i = new Intent(this, Settings.class);
            startActivity(i);
        }

        else if (v.getId() == R.id.btnConfirmLogoutYes) {
            sharedPreferences = getSharedPreferences("AppPrefs", MODE_PRIVATE);
            SharedPreferences.Editor editor = sharedPreferences.edit();
            // Remove the value associated with the key
            editor.remove(KEY_USER_DOC_ID);
            // Apply the changes
            editor.apply();

            Intent i = new Intent(this, Login.class);
            startActivity(i);
        }
    }
}