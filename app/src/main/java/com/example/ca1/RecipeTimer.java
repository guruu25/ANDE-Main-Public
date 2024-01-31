package com.example.ca1;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.ContextCompat;

import android.animation.ArgbEvaluator;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.AnimationDrawable;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.util.Log;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.CompoundButton;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.Switch;
import android.widget.TextView;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;
import java.util.concurrent.TimeUnit;

public class RecipeTimer extends AppCompatActivity implements View.OnClickListener {

    private String recipeId;
    private int currentInstructionIndex = 0;
    private List<String> instructions;
    private List<Long> instructionTimes;
    boolean autoplayIsOn;
    private SharedPreferences sharedPreferences;
    private static final String SHARED_PREFS_FILE = "AppPrefs";
    private static final String RECIPE_TIMER_AUTOPLAY_KEY = "recipeTimerAutoplay";
    private MediaPlayer mediaPlayer;
    private CustomCountDownTimer countDownTimer;
    private ValueAnimator animator;
    private long remainingTimeMillis = 0;
    // Set time in seconds for Timer
    private int duration;
    private boolean timerIsRunning = false;
    private boolean timerStarted = false;
    private boolean isPaused = false;
    private boolean timerEnded = false;
    private boolean timerManuallyStopped = false;
    ImageButton imgBtnPlay;
    ImageButton imgBtnSkipBack;
    ImageButton imgBtnSkipNext;
    ImageButton imgBtnResetTimer;
    TextView textViewInstructions;
    TextView textViewTimerTime;
    FrameLayout frameLayoutTimerTime;
    Switch switchAutoplayTimer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recipe_timer);

        imgBtnPlay = findViewById(R.id.imgBtnPlay);
        imgBtnResetTimer = findViewById(R.id.imgBtnResetTimer);
        imgBtnSkipBack = findViewById(R.id.imgBtnSkipBack);
        imgBtnSkipNext = findViewById(R.id.imgBtnSkipNext);
        textViewInstructions = findViewById(R.id.textViewTimerInstructions);
        textViewTimerTime = findViewById(R.id.txtViewTimerTime);
        frameLayoutTimerTime = findViewById(R.id.frameLayoutTimerTime);
        switchAutoplayTimer = findViewById(R.id.switchTimerAutoplay);

        // Initialize MediaPlayer with the ringtone from res/raw
        mediaPlayer = MediaPlayer.create(this, R.raw.chime);

        int darkGrey = ContextCompat.getColor(this, R.color.darkgrey);

        imgBtnSkipBack.setEnabled(false);
        imgBtnSkipBack.setBackgroundTintList(ColorStateList.valueOf(darkGrey));

        imgBtnResetTimer.setEnabled(false);
        imgBtnResetTimer.setBackgroundTintList(ColorStateList.valueOf(darkGrey));

        imgBtnPlay.setEnabled(false);
        imgBtnPlay.setBackgroundTintList(ColorStateList.valueOf(darkGrey));

        imgBtnSkipNext.setEnabled(false);
        imgBtnSkipNext.setBackgroundTintList(ColorStateList.valueOf(darkGrey));

        /*
        // Check if there is a saved instance state
        if (savedInstanceState != null) {
            // Restore the remaining time if available
            remainingTimeMillis = savedInstanceState.getLong("remainingTime", 0);
        }
         */

        // Retrieve extras from the Intent
        Bundle extras = getIntent().getExtras();

        if (extras != null) {
            // Check if the key exists in the extras
            if (extras.containsKey("recipeDocumentId")) {
                // Retrieve the value associated with the key
                recipeId = extras.getString("recipeDocumentId");
            }
            else {
                recipeId = null;
            }
        }
        else {
            recipeId = null;
        }

        // Check preferences for Timer Autoplay
        sharedPreferences = getSharedPreferences(SHARED_PREFS_FILE, Context.MODE_PRIVATE);
        autoplayIsOn = sharedPreferences.getBoolean(RECIPE_TIMER_AUTOPLAY_KEY, false);

        switchAutoplayTimer.setChecked(autoplayIsOn);
        if (autoplayIsOn) {
            switchAutoplayTimer.setText("Autoplay On");
        }
        else {
            switchAutoplayTimer.setText("Autoplay Off");
        }
        switchAutoplayTimer.setEnabled(false);

        // Code segment for gradient background animation
        ConstraintLayout constraintLayout = findViewById(R.id.layoutRecipeTimer);

        AnimationDrawable animationDrawable = (AnimationDrawable) constraintLayout.getBackground();
        animationDrawable.setEnterFadeDuration(2500);
        animationDrawable.setExitFadeDuration(5000);
        animationDrawable.start();
        // End background animation code segment

        // Retrieve data from db and display in UI
        fetchRecipeInstructionsAndTime();

        switchAutoplayTimer.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                // Update the autoplayOn flag when the switch state changes
                autoplayIsOn = isChecked;

                if (autoplayIsOn) {
                    switchAutoplayTimer.setText("Autoplay On");
                }
                else {
                    switchAutoplayTimer.setText("Autoplay Off");
                }

                SharedPreferences.Editor editor = sharedPreferences.edit();
                editor.putBoolean(RECIPE_TIMER_AUTOPLAY_KEY, isChecked);
                editor.apply();
            }
        });
    }

    private class CustomCountDownTimer extends CountDownTimer {

        private long millisInFuture;
        private long countDownInterval;

        CustomCountDownTimer(long millisInFuture, long countDownInterval) {
            super(millisInFuture, countDownInterval);
            this.millisInFuture = millisInFuture;
            this.countDownInterval = countDownInterval;
        }

        @Override
        public void onTick(long millisUntilFinished) {
            remainingTimeMillis = millisUntilFinished; // Update remaining time
            if (!isPaused) {
                // Only update UI if not paused
                updateUIText(millisUntilFinished);
            }
        }

        @Override
        public void onFinish() {
            imgBtnPlay.setImageResource(R.drawable.ic_play);
            timerIsRunning = false;
            timerEnded = true;

            Context context = RecipeTimer.this;
            int darkGrey = ContextCompat.getColor(context, R.color.darkgrey);
            imgBtnPlay.setEnabled(false);
            imgBtnPlay.setBackgroundTintList(ColorStateList.valueOf(darkGrey));

            // If the timer finished naturally (counted down to 0)
            if (!timerManuallyStopped) {

                animator = ValueAnimator.ofInt(Color.rgb(255, 0, 0), Color.rgb(13, 10, 96));
                animator.setDuration(1500);
                animator.setEvaluator(new ArgbEvaluator());
                animator.setInterpolator(new DecelerateInterpolator(2));
                animator.setRepeatCount(4);

                animator.addUpdateListener(new ObjectAnimator.AnimatorUpdateListener() {
                    @Override
                    public void onAnimationUpdate(ValueAnimator animation) {
                        int animatedValue = (int) animation.getAnimatedValue();
                        frameLayoutTimerTime.setBackgroundTintList(ColorStateList.valueOf(animatedValue));
                    }
                });

                animator.start();

                playRingtone();
            }
            // Reset the flag for manual timer stop
            timerManuallyStopped = false;
        }
    }

    /*
    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        if (countDownTimer != null) {
            countDownTimer.cancel();
            outState.putLong("remainingTime", remainingTimeMillis);
        }
    }

    @Override
    protected void onRestoreInstanceState(Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
        long savedRemainingTime = savedInstanceState.getLong("remainingTime", 0);
        if (savedRemainingTime > 0) {
            // Recreate the timer if there is remaining time
            countDownTimer = new CustomCountDownTimer(savedRemainingTime, 1000) {
                @Override
                public void onTick(long millisUntilFinished) {
                    if (!isPaused) {
                        updateUIText(millisUntilFinished);
                    }
                }

                @Override
                public void onFinish() {
                    timerIsRunning = false;
                    imgBtnPlay.setImageResource(R.drawable.ic_play);

                    final ValueAnimator animator = ValueAnimator.ofInt(Color.rgb(255, 0, 0), Color.rgb(13, 10, 96));
                    animator.setDuration(1500);
                    animator.setEvaluator(new ArgbEvaluator());
                    animator.setInterpolator(new DecelerateInterpolator(2));
                    animator.setRepeatCount(4);

                    animator.addUpdateListener(new ObjectAnimator.AnimatorUpdateListener() {
                        @Override
                        public void onAnimationUpdate(ValueAnimator animation) {
                            int animatedValue = (int) animation.getAnimatedValue();
                            frameLayoutTimerTime.setBackgroundTintList(ColorStateList.valueOf(animatedValue));
                        }
                    });
                    animator.start();
                }
            };
            countDownTimer.start();
        }
    }
     */

    @Override
    public void onClick(View v) {
        if (v.getId() == R.id.imgBtnPlay) {
            if (!timerIsRunning) {
                if (!timerStarted) {
                    // Start the timer
                    remainingTimeMillis = duration * 1000;
                    updateUIText(remainingTimeMillis);
                    startTimer((remainingTimeMillis > 0) ? remainingTimeMillis : duration * 1000);
                    timerStarted = true;
                    timerIsRunning = true;
                    imgBtnPlay.setImageResource(R.drawable.ic_pause);
                    Log.d("onClick", "Timer started");
                }
                else if (remainingTimeMillis > 0) {
                    // Resume the timer
                    resumeTimer();
                    timerIsRunning = true;
                    imgBtnPlay.setImageResource(R.drawable.ic_pause);
                    Log.d("onClick", "Timer resumed");
                }
            }
            else {
                // Pause the timer
                pauseTimer();
                timerIsRunning = false;
                imgBtnPlay.setImageResource(R.drawable.ic_play);
                Log.d("onClick", "Timer paused");
            }
        }
        else if (v.getId() == R.id.imgBtnResetTimer) {

            if (timerStarted) {
                showResetTimerConfirmationDialog();
            }
        }
        else if (v.getId() == R.id.imgBtnSkipBack) {

            showSkipPreviousConfirmationDialog();
        }
        else if (v.getId() == R.id.imgBtnSkipNext) {

            // Show confirmation dialog
            showSkipNextConfirmationDialog();
        }
    }

    // Ensure to release the MediaPlayer when the activity is destroyed
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
    }

    private void showSkipNextConfirmationDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setMessage("Are you sure you want to skip to the next step?")
                .setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int id) {
                        // User clicked Yes, handle the action
                        // For example, call a method to skip to the next step
                        skipToNextStep();
                    }
                })
                .setNegativeButton("No", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int id) {
                        // User clicked No, do nothing or handle accordingly
                        dialog.dismiss();
                    }
                });
        // Create and show the AlertDialog
        builder.create().show();
    }

    private void showSkipPreviousConfirmationDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setMessage("Are you sure you want to go back to the previous step?")
                .setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int id) {
                        // User clicked Yes, handle the action
                        // For example, call a method to skip to the next step
                        skipToPreviousStep();
                    }
                })
                .setNegativeButton("No", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int id) {
                        // User clicked No, do nothing or handle accordingly
                        dialog.dismiss();
                    }
                });
        // Create and show the AlertDialog
        builder.create().show();
    }

    private void showResetTimerConfirmationDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setMessage("Are you sure you want to reset the timer?")
                .setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int id) {
                        resetTimer();
                    }
                })
                .setNegativeButton("No", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int id) {
                        dialog.dismiss();
                    }
                });
        // Create and show the AlertDialog
        builder.create().show();
    }

    private void resetTimer() {
        timerManuallyStopped = true;

        if (timerIsRunning) {
            imgBtnPlay.setImageResource(R.drawable.ic_play);
            timerIsRunning = false;
        }

        if (timerStarted) {
            timerStarted = false;
        }

        if (timerEnded) {
            cancelAnimatorAndChimeIfNeeded();
            int darkBlue = ContextCompat.getColor(this, R.color.darkblue_translucent);
            frameLayoutTimerTime.setBackgroundTintList(ColorStateList.valueOf(darkBlue));

            imgBtnPlay.setEnabled(true);
            int darkPurple = ContextCompat.getColor(this, R.color.darkpurple);
            imgBtnPlay.setBackgroundTintList(ColorStateList.valueOf(darkPurple));

            timerEnded = false;
        }

        // Cancel the current timer if running or paused
        if (countDownTimer != null) {
            // Cancel the timer
            countDownTimer.cancel();
        }

        timerManuallyStopped = false;

        // Set time for countdown display
        long currentInstructionTime = instructionTimes.get(currentInstructionIndex);
        String time = convertMinutesToFormattedString((int) currentInstructionTime);
        textViewTimerTime.setText(time);

        // Set duration for countdown timer
        duration = (int) (currentInstructionTime * 60);

        // Update the UI with the initial time for the next step
        updateUIText(duration * 1000);
    }

    private void skipToNextStep() {
        timerManuallyStopped = true;

        if (currentInstructionIndex == 0) {
            // Enable imgBtnSkipBack to be clickable
            imgBtnSkipBack.setEnabled(true);
            int darkPurple = ContextCompat.getColor(this, R.color.darkpurple);
            // Set the background tint
            imgBtnSkipBack.setBackgroundTintList(ColorStateList.valueOf(darkPurple));
        }

        if (timerIsRunning) {
            imgBtnPlay.setImageResource(R.drawable.ic_play);
            timerIsRunning = false;
        }

        if (timerStarted) {
            timerStarted = false;
        }

        if (timerEnded) {
            cancelAnimatorAndChimeIfNeeded();
            int darkBlue = ContextCompat.getColor(this, R.color.darkblue_translucent);
            frameLayoutTimerTime.setBackgroundTintList(ColorStateList.valueOf(darkBlue));

            imgBtnPlay.setEnabled(true);
            int darkPurple = ContextCompat.getColor(this, R.color.darkpurple);
            imgBtnPlay.setBackgroundTintList(ColorStateList.valueOf(darkPurple));

            timerEnded = false;
        }

        // Cancel the current timer if running or paused
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }

        timerManuallyStopped = false;

        // Move to the next instruction
        currentInstructionIndex++;

        // Update UI with the next instruction
        textViewInstructions.setText(instructions.get(currentInstructionIndex));

        long currentInstructionTime = instructionTimes.get(currentInstructionIndex);

        // Set duration for countdown timer
        duration = (int) (currentInstructionTime * 60);

        // Update the UI with the initial time for the next step
        updateUIText(duration * 1000);

        if (currentInstructionIndex != 0 && (currentInstructionIndex + 1 == instructions.size() || currentInstructionIndex + 1 == instructionTimes.size())) {

            // Disable imgBtnSkipNext
            imgBtnSkipNext.setEnabled(false);
            int darkGreyColor = ContextCompat.getColor(this, R.color.darkgrey);
            // Set the background tint
            imgBtnSkipNext.setBackgroundTintList(ColorStateList.valueOf(darkGreyColor));
        }
    }

    private void skipToPreviousStep() {
        timerManuallyStopped = true;

        if (currentInstructionIndex != 0 && (currentInstructionIndex + 1 == instructions.size() || currentInstructionIndex + 1 == instructionTimes.size())) {
            // Enable imgBtnSkipNext to be clickable
            imgBtnSkipNext.setEnabled(true);
            int darkPurpleColor = ContextCompat.getColor(this, R.color.darkpurple);
            // Set the background tint
            imgBtnSkipNext.setBackgroundTintList(ColorStateList.valueOf(darkPurpleColor));
        }

        if (timerIsRunning) {
            imgBtnPlay.setImageResource(R.drawable.ic_play);
            timerIsRunning = false;
        }

        if (timerStarted) {
            timerStarted = false;
        }

        if (timerEnded) {
            cancelAnimatorAndChimeIfNeeded();
            int darkBlue = ContextCompat.getColor(this, R.color.darkblue_translucent);
            frameLayoutTimerTime.setBackgroundTintList(ColorStateList.valueOf(darkBlue));

            imgBtnPlay.setEnabled(true);
            int darkPurple = ContextCompat.getColor(this, R.color.darkpurple);
            imgBtnPlay.setBackgroundTintList(ColorStateList.valueOf(darkPurple));

            timerEnded = false;
        }

        // Cancel the current timer if running or paused
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }

        timerManuallyStopped = false;

        // Move to the previous instruction
        currentInstructionIndex--;

        // Update UI with the previous instruction
        textViewInstructions.setText(instructions.get(currentInstructionIndex));

        // Set time for countdown display
        long currentInstructionTime = instructionTimes.get(currentInstructionIndex);

        // Set duration for countdown timer
        duration = (int) (currentInstructionTime * 60);

        // Update the UI with the initial time for the next step
        updateUIText(duration * 1000);

        if (currentInstructionIndex == 0) {
            // Disable imgBtnSkipBack
            imgBtnSkipBack.setEnabled(false);
            int darkGreyColor = ContextCompat.getColor(this, R.color.darkgrey);
            // Set the background tint
            imgBtnSkipBack.setBackgroundTintList(ColorStateList.valueOf(darkGreyColor));
        }
    }

    // A method to update your UI with the current time
    private void updateUIText(long millisUntilFinished) {
        String time = String.format("%02d:%02d:%02d",
                TimeUnit.MILLISECONDS.toHours(millisUntilFinished),
                TimeUnit.MILLISECONDS.toMinutes(millisUntilFinished) -
                        TimeUnit.HOURS.toMinutes(TimeUnit.MILLISECONDS.toHours(millisUntilFinished)),
                TimeUnit.MILLISECONDS.toSeconds(millisUntilFinished) -
                        TimeUnit.MINUTES.toSeconds(TimeUnit.MILLISECONDS.toMinutes(millisUntilFinished)));
        textViewTimerTime.setText(time);
    }

    private void startTimer(long duration) {
        // Reset the isPaused flag
        isPaused = false;
        countDownTimer = new CustomCountDownTimer(duration, 1000);
        countDownTimer.start();
    }

    private void pauseTimer() {
        timerManuallyStopped = true;
        if (countDownTimer != null) {
            countDownTimer.cancel();
            isPaused = true;
            updateUIText(remainingTimeMillis);
        }
        timerManuallyStopped = false;
    }

    private void resumeTimer() {
        if (isPaused) {
            updateUIText(remainingTimeMillis);
            startTimer(remainingTimeMillis);
            isPaused = false;
        }
    }

    public void fetchRecipeInstructionsAndTime() {

        FirebaseFirestore db = FirebaseFirestore.getInstance();

        if (recipeId != null) {
            db.collection("recipes")
                    .document(recipeId)
                    .get()
                    .addOnCompleteListener(new OnCompleteListener<DocumentSnapshot>() {
                        @Override
                        public void onComplete(@NonNull Task<DocumentSnapshot> task) {
                            if (task.isSuccessful()) {
                                DocumentSnapshot document = task.getResult();
                                if (document != null && document.exists()) {
                                    // DocumentSnapshot contains the data of the recipe document

                                    // Access the 'instructions' array
                                    instructions = (List<String>) document.get("instructions");

                                    // Access the 'instructionTime' array
                                    instructionTimes = (List<Long>) document.get("instructionTime");

                                    // Check if 'instructions' and 'instructionTimes' are not null and has at least one element
                                    if (instructions != null && !instructions.isEmpty() && instructionTimes != null && !instructionTimes.isEmpty()) {
                                        // Get the first instruction (at index 0)
                                        String firstInstruction = instructions.get(0);

                                        // Now you can display 'firstInstruction' in your UI
                                        textViewInstructions.setText(firstInstruction);

                                        // Get the first instructionTime (at index 0)
                                        long firstInstructionTime = instructionTimes.get(0);

                                        // Set time for countdown display
                                        String time = convertMinutesToFormattedString((int) firstInstructionTime);
                                        textViewTimerTime.setText(time);

                                        // Set duration for countdown timer
                                        duration = (int) (firstInstructionTime * 60);

                                        Context context = RecipeTimer.this;
                                        int darkPurple = ContextCompat.getColor(context, R.color.darkpurple);

                                        switchAutoplayTimer.setEnabled(true);

                                        imgBtnPlay.setEnabled(true);
                                        imgBtnPlay.setBackgroundTintList(ColorStateList.valueOf(darkPurple));

                                        imgBtnResetTimer.setEnabled(true);
                                        imgBtnResetTimer.setBackgroundTintList(ColorStateList.valueOf(darkPurple));

                                        if (currentInstructionIndex + 1 < instructions.size() && currentInstructionIndex + 1 < instructionTimes.size()) {
                                            imgBtnSkipNext.setEnabled(true);
                                            imgBtnSkipNext.setBackgroundTintList(ColorStateList.valueOf(darkPurple));
                                        }
                                    }
                                    else {
                                        // Handle the case where 'instructions' and/or 'instructionTimes' are null or empty
                                        textViewInstructions.setText("Error loading!");
                                    }
                                } else {
                                    // Handle the case where the document does not exist
                                    textViewInstructions.setText("Error loading!");

                                }
                            } else {
                                // Handle exceptions or errors
                                textViewInstructions.setText("Error loading!");
                                Exception e = task.getException();
                                if (e != null) {
                                    // Log or display the error
                                    Log.d("RecipeTimer Error", e.getMessage());
                                }
                            }
                        }
                    });
        }
        else {
            textViewInstructions.setText("Error loading!");
        }
    }

    private void cancelAnimatorAndChimeIfNeeded() {
        // Check if animator exists and is currently running
        if (animator != null && animator.isRunning()) {
            animator.cancel();
        }

        // Check if mediaPlayer is initialized and is currently playing
        if (mediaPlayer != null && mediaPlayer.isPlaying()) {
            // Stop the ringtone
            mediaPlayer.stop();
            // Reset the MediaPlayer to be ready for another start
            mediaPlayer.reset();
        }
    }

    private String convertMinutesToFormattedString(int totalMinutes) {

        if (totalMinutes < 0) {
            throw new IllegalArgumentException("Timer minutes conversion failure:\nInput should be a non-negative integer");
        }

        int hours = totalMinutes / 60;
        int remainingMinutes = totalMinutes % 60;
        int seconds = 0;

        return String.format("%02d:%02d:%02d", hours, remainingMinutes, seconds);
    }

    private void playRingtone() {
        // Check if mediaPlayer is initialized
        if (mediaPlayer != null) {

            // Set up a completion listener for the MediaPlayer
            mediaPlayer.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
                @Override
                public void onCompletion(MediaPlayer mp) {
                    // The audio playback has completed
                    // Load the next set of instructions and instruction time
                    // if auto-play is enabled
                    if (autoplayIsOn) {
                        if (currentInstructionIndex + 1 < instructions.size() && currentInstructionIndex + 1 < instructionTimes.size()) {
                            loadNextInstructionAndAutoStartTimer();
                        }
                    }
                }
            });

            // Start playing the ringtone
            mediaPlayer.start();
        }
    }

    private void loadNextInstructionAndAutoStartTimer() {

        if (currentInstructionIndex == 0) {
            // Enable imgBtnSkipBack to be clickable
            imgBtnSkipBack.setEnabled(true);
            int darkPurple = ContextCompat.getColor(this, R.color.darkpurple);
            // Set the background tint
            imgBtnSkipBack.setBackgroundTintList(ColorStateList.valueOf(darkPurple));
        }

        // Move to the next instruction
        currentInstructionIndex++;

        // Update UI with the next instruction
        textViewInstructions.setText(instructions.get(currentInstructionIndex));

        // Set time for countdown display
        long currentInstructionTime = instructionTimes.get(currentInstructionIndex);

        // Set duration for countdown timer
        duration = (int) (currentInstructionTime * 60);

        // Update the UI with the initial time for the next step
        updateUIText(duration * 1000);

        if (currentInstructionIndex != 0 && (currentInstructionIndex + 1 == instructions.size() || currentInstructionIndex + 1 == instructionTimes.size())) {
            // Disable imgBtnSkipNext
            imgBtnSkipNext.setEnabled(false);
            int darkGreyColor = ContextCompat.getColor(this, R.color.darkgrey);
            // Set the background tint
            imgBtnSkipNext.setBackgroundTintList(ColorStateList.valueOf(darkGreyColor));
        }

        // Start the timer
        remainingTimeMillis = duration * 1000;
        updateUIText(remainingTimeMillis);

        startTimer((remainingTimeMillis > 0) ? remainingTimeMillis : duration * 1000);
        timerStarted = true;
        timerIsRunning = true;

        imgBtnPlay.setImageResource(R.drawable.ic_pause);

        Context context = RecipeTimer.this;
        int darkPurple = ContextCompat.getColor(context, R.color.darkpurple);
        imgBtnPlay.setBackgroundTintList(ColorStateList.valueOf(darkPurple));

        imgBtnPlay.setEnabled(true);


    }
}