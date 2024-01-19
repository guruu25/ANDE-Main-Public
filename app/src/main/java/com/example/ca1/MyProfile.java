package com.example.ca1;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import com.example.ca1.Followers.Followers;
import com.example.ca1.Following.Following;

public class MyProfile extends AppCompatActivity implements View.OnClickListener {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_profile);
    }

    @Override
    public void onClick(View v) {
        if (v.getId() == R.id.btnSettings) {
            Intent i = new Intent(this, Settings.class);
            startActivity(i);
        }

        else if (v.getId() == R.id.linearLayoutMyProfileFollowers) {
            Intent i = new Intent(this, Followers.class);
            startActivity(i);
        }

        else if (v.getId() == R.id.linearLayoutMyProfileFollowing) {
            Intent i = new Intent(this, Following.class);
            startActivity(i);
        }
    }
}