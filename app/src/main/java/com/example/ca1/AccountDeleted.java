package com.example.ca1;

import androidx.appcompat.app.AppCompatActivity;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;

public class AccountDeleted extends Activity implements View.OnClickListener {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_account_deleted);
        this.setFinishOnTouchOutside(false);
    }

    @Override
    public void onClick(View v) {
        if (v.getId() == R.id.btnAccountDeletedBack) {
            finishAffinity();
            Intent i = new Intent(this, Register.class);
            startActivity(i);
        }
    }

    @Override
    public void onBackPressed() {
        finishAffinity();
        Intent i = new Intent(this, Register.class);
        startActivity(i);
        super.onBackPressed();
    }
}