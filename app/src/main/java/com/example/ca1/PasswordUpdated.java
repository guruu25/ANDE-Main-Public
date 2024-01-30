package com.example.ca1;

import androidx.appcompat.app.AppCompatActivity;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;

public class PasswordUpdated extends Activity implements View.OnClickListener {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_password_updated);
        this.setFinishOnTouchOutside(false);
    }

    @Override
    public void onClick(View v) {
        if (v.getId() == R.id.btnPasswordUpdatedOk) {
            finish();
            Intent i = new Intent(this, Settings.class);
            startActivity(i);
        }
    }
    @Override
    public void onBackPressed() {
        finish();
        Intent i = new Intent(this, Settings.class);
        startActivity(i);
        super.onBackPressed();
    }
}