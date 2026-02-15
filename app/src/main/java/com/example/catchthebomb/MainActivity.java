package com.example.catchthebomb;

import android.animation.ObjectAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.view.animation.LinearInterpolator;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.widget.Button;


public class MainActivity extends AppCompatActivity {

    ImageView homeBg;
    TextView titleText;
    Button startButton, difficultyButton, leaderboardButton, creditsButton;

    @Override

    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        homeBg = findViewById(R.id.homeBg);
        titleText = findViewById(R.id.titleText);
        startButton = findViewById(R.id.startButton);
        difficultyButton = findViewById(R.id.difficultyButton);
        leaderboardButton = findViewById(R.id.leaderboardButton);
        creditsButton = findViewById(R.id.creditsButton);

        // 🌊 Background animation
        ObjectAnimator zoomX =
                ObjectAnimator.ofFloat(homeBg, "scaleX", 1f, 1.1f);
        zoomX.setDuration(6000);
        zoomX.setRepeatCount(ObjectAnimator.INFINITE);
        zoomX.setRepeatMode(ObjectAnimator.REVERSE);
        zoomX.start();

        ObjectAnimator zoomY =
                ObjectAnimator.ofFloat(homeBg, "scaleY", 1f, 1.1f);
        zoomY.setDuration(6000);
        zoomY.setRepeatCount(ObjectAnimator.INFINITE);
        zoomY.setRepeatMode(ObjectAnimator.REVERSE);
        zoomY.start();

        ObjectAnimator floatAnim =
                ObjectAnimator.ofFloat(titleText, "translationY", 0f, -25f);
        floatAnim.setDuration(1500);
        floatAnim.setRepeatCount(ObjectAnimator.INFINITE);
        floatAnim.setRepeatMode(ObjectAnimator.REVERSE);
        floatAnim.start();

        // ✅ Proper button actions
        startButton.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, GameActivity.class)));

        difficultyButton.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, DifficultyActivity.class)));

        leaderboardButton.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, LeaderboardActivity.class)));

        creditsButton.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, CreditsActivity.class)));
    }

}

