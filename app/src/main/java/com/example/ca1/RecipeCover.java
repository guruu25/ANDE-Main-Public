package com.example.ca1;


import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import android.app.Dialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.widget.ImageButton;
import android.widget.ImageView;

import java.util.ArrayList;
import java.util.List;

public class RecipeCover extends AppCompatActivity implements View.OnClickListener {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recipe_cover);

        ImageButton shareBtn = findViewById(R.id.shareBtn);

        shareBtn.setOnClickListener(this);
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();

        if (id == R.id.shareBtn) {
            showCustomShareDialog();
        }

    }

    private void showCustomShareDialog() {
        final Dialog shareDialog = new Dialog(this, android.R.style.Theme_Translucent_NoTitleBar_Fullscreen);


        shareDialog.setContentView(R.layout.custom_share_layout);

        WindowManager.LayoutParams params = shareDialog.getWindow().getAttributes();
        params.flags |= WindowManager.LayoutParams.FLAG_DIM_BEHIND; // This flag dims the background
        params.dimAmount = 0.5f; // Set the amount of dim, 0.5f is 50% dim
        shareDialog.getWindow().setAttributes(params);

        ImageButton facebookShareBtn = shareDialog.findViewById(R.id.facebookShareBtn);
        ImageButton twitterShareBtn = shareDialog.findViewById(R.id.twitterShareBtn);
        ImageButton backBtn = shareDialog.findViewById(R.id.backBtn);


        Drawable drawable = ContextCompat.getDrawable(getApplicationContext(), R.drawable.ic_back_btn);
        drawable.setColorFilter(Color.WHITE, PorterDuff.Mode.SRC_ATOP);
        backBtn.setImageDrawable(drawable);


        backBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Dismiss the dialog when the back button is clicked
                shareDialog.dismiss();
            }
        });


        facebookShareBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Implement sharing to Facebook
                shareToFacebook();
                shareDialog.dismiss(); // Dismiss the dialog when an action is taken
            }
        });

        twitterShareBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Implement sharing to Twitter
                shareToTwitter();
                shareDialog.dismiss(); // Dismiss the dialog when an action is taken
            }
        });

        // ... other buttons' onClick implementations

        // Show the dialog
        shareDialog.show();
    }

    private void shareToFacebook() {
        // Implement your Facebook sharing logic here
        // This might involve using the Facebook SDK or creating an intent for sharing
    }

    private void shareToTwitter() {
        // Implement your Twitter sharing logic here
    }
}