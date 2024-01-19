package com.example.ca1;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.view.View;

public class RecipeTimer extends AppCompatActivity implements View.OnClickListener {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recipe_timer);
    }

    @Override
    public void onClick(View v) {
        if (v.getId() == R.id.imgBtnPlay) {

        }
    }

}