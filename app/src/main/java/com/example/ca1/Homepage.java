package com.example.ca1;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TableLayout;
import android.widget.TextView;

public class Homepage extends AppCompatActivity implements View.OnClickListener {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_homepage);


        // Find the TextView by its ID
        TextView moreCatTextView = findViewById(R.id.moreCat);
        TextView moreRecipesTextView = findViewById(R.id.more);
        ImageButton wishlistButton = findViewById(R.id.wishlist_page);
        ImageButton notificationButton = findViewById(R.id.notification_btn);
        ImageButton filterButton = findViewById(R.id.filter_btn);
        TableLayout detailsLayout = findViewById(R.id.detailsLayout);
        ImageView foodImg = findViewById(R.id.foodImg);


        // Set the OnClickListener
        moreCatTextView.setOnClickListener(this);
        moreRecipesTextView.setOnClickListener(this);
        wishlistButton.setOnClickListener(this);
        notificationButton.setOnClickListener(this);
        filterButton.setOnClickListener(this);
        detailsLayout.setOnClickListener(this);
        foodImg.setOnClickListener(this);
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();

        if (id == R.id.moreCat) {
            Intent i = new Intent(this, Categories.class);
            startActivity(i);
        }
        if (id == R.id.backBtn) {
            Intent i = new Intent(this, Homepage.class);
            startActivity(i);
        }
        if (id == R.id.more) {
            Intent i = new Intent(this, Feed.class);
            startActivity(i);
        }
        if (id == R.id.wishlist_page) {
            Intent i = new Intent(this, Favourites.class);
            startActivity(i);
        }
        if (id == R.id.filter_btn) {
            Intent i = new Intent(this, Filter.class);
            startActivity(i);
        }
        if (id == R.id.notification_btn) {
            Intent i = new Intent(this, Notifications.class);
            startActivity(i);
        }
        if (id == R.id.detailsLayout) {
            Intent i = new Intent(this, RecipeCover.class);
            startActivity(i);
        }
        if (id == R.id.foodImg) {
            Intent i = new Intent(this, RecipeCover.class);
            startActivity(i);
        }
    }
}