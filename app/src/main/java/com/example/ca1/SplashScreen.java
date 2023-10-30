package com.example.ca1;

import android.content.Intent;
import android.os.Bundle;
import android.view.animation.ScaleAnimation;
import android.view.animation.Animation;
import android.widget.TextView;


import androidx.appcompat.app.AppCompatActivity;

public class SplashScreen extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Launch the layout -> activity_splash_screen.xml
        setContentView(R.layout.activity_splash_screen);

        // Find the TextView
        TextView textView = findViewById(R.id.textView3);

        // Create the scale animation
        Animation animation = new ScaleAnimation(
                1.0f, 1.2f, // Start and end scale X
                1.0f, 1.2f, // Start and end scale Y
                Animation.RELATIVE_TO_SELF, 0.5f, // Pivot point X (center)
                Animation.RELATIVE_TO_SELF, 0.5f  // Pivot point Y (center)
        );
        animation.setDuration(1000); // Animation duration in milliseconds
        animation.setRepeatMode(Animation.REVERSE); // Reverse the animation
        animation.setRepeatCount(Animation.INFINITE); // Repeat indefinitely

        textView.startAnimation(animation); // Start the animation

        Thread splashThread = new Thread() {
            public void run() {
                try {
                    // Sleep time in milliseconds (3000 = 3sec)
                    sleep(3000);
                } catch (InterruptedException e) {
                    // Trace the error
                    e.printStackTrace();
                } finally {
                    // Launch the MainActivity class
                    Intent intent = new Intent(SplashScreen.this, Login.class);
                    startActivity(intent);
                }
            }
        };
        // Start the thread
        splashThread.start();
    }

}
