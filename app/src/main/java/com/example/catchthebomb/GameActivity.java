package com.example.catchthebomb;

import android.animation.ObjectAnimator;
import android.content.Context;
import android.content.SharedPreferences;
import android.media.MediaPlayer;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Random;
import android.animation.ObjectAnimator;
import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.RelativeLayout;
import android.widget.ProgressBar;
import android.view.View;





public class GameActivity extends AppCompatActivity {



    ImageView shieldIcon, doubleIcon;
    ProgressBar powerBar;


    RelativeLayout gameLayout;

    TextView scoreText;

    Handler handler = new Handler();
    Random random = new Random();

    int score = 0;
    boolean gameOver = false;

    int spawnDelay = 500;
    int fallDuration = 2000;


    MediaPlayer coinSound, bombSound;
    Vibrator vibrator;

    SharedPreferences prefs;
    int highScore = 0;
    boolean shieldActive = false;
    boolean doubleScoreActive = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        gameLayout = findViewById(R.id.gameLayout);
        scoreText = findViewById(R.id.scoreText);
        shieldIcon = findViewById(R.id.shieldIcon);
        doubleIcon = findViewById(R.id.doubleIcon);
        powerBar = findViewById(R.id.powerBar);

        // ✅ Initialize prefs FIRST
        prefs = getSharedPreferences("GameData", MODE_PRIVATE);
        highScore = prefs.getInt("highScore", 0);

        // ✅ THEN read difficulty
        String difficulty = prefs.getString("difficulty", "medium");

        if (difficulty.equals("easy")) {
            spawnDelay = 700;
            fallDuration = 2500;
        }
        else if (difficulty.equals("hard")) {
            spawnDelay = 350;
            fallDuration = 1200;
        }

        coinSound = MediaPlayer.create(this, R.raw.coin);
        bombSound = MediaPlayer.create(this, R.raw.bomb);

        vibrator = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);

        gameLayout.post(this::startSpawning);
    }


    private void startSpawning() {

        handler.postDelayed(new Runnable() {
            @Override
            public void run() {

                if (!gameOver) {

                    spawnObject();

                    // Progressive difficulty based on score
                    if (score < 20) {
                        spawnDelay = 600;
                        fallDuration = 2200;

                    } else if (score < 40) {
                        spawnDelay = 450;
                        fallDuration = 1800;

                    } else if (score < 60) {
                        spawnDelay = 350;
                        fallDuration = 1500;

                    } else {
                        spawnDelay = 280;
                        fallDuration = 1200;
                    }

                    handler.postDelayed(this, spawnDelay);
                }
            }
        }, spawnDelay);
    }

    private void showPowerUpText(String text) {

        TextView powerText = new TextView(this);
        powerText.setText(text);
        powerText.setTextSize(32);
        powerText.setTextColor(0xFFFFFFFF); // Pure white
        powerText.setGravity(Gravity.CENTER);

        // Strong shadow for visibility
        powerText.setShadowLayer(12f, 0f, 0f, 0xFF000000);

        powerText.setAlpha(0f);
        powerText.setScaleX(0.6f);
        powerText.setScaleY(0.6f);

        RelativeLayout.LayoutParams params =
                new RelativeLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT);

        params.addRule(RelativeLayout.CENTER_IN_PARENT);

        gameLayout.addView(powerText, params);

        // Pop animation
        powerText.animate()
                .alpha(1f)
                .scaleX(1.2f)
                .scaleY(1.2f)
                .setDuration(250)
                .start();

        // Fade out smoothly
        powerText.animate()
                .alpha(0f)
                .setStartDelay(1000)
                .setDuration(600)
                .withEndAction(() -> gameLayout.removeView(powerText))
                .start();
    }

    private void startPowerTimer(boolean isShield) {

        powerBar.setVisibility(View.VISIBLE);
        powerBar.setProgress(100);

        if (isShield) {
            shieldIcon.setVisibility(View.VISIBLE);

        } else {
            doubleIcon.setVisibility(View.VISIBLE);
        }

        Handler timerHandler = new Handler();

        Runnable timerRunnable = new Runnable() {
            int progress = 100;

            @Override
            public void run() {
                progress -= 2;
                powerBar.setProgress(progress);

                if (progress > 0) {
                    timerHandler.postDelayed(this, 100);
                } else {
                    powerBar.setVisibility(View.GONE);
                    shieldIcon.setVisibility(View.GONE);
                    doubleIcon.setVisibility(View.GONE);


                    shieldActive = false;
                    doubleScoreActive = false;
                }
            }
        };

        timerHandler.post(timerRunnable);
    }



    private void spawnObject() {

        ImageView object = new ImageView(this);
        final boolean[] collected = {false};


        int type = random.nextInt(100);

        object.setScaleType(ImageView.ScaleType.FIT_CENTER);


        final boolean isCoin;
        final boolean isBomb;
        final boolean isShield;
        final boolean isDouble;

        if (type < 60) {
            object.setImageResource(R.drawable.coin);
            isCoin = true;
            isBomb = false;
            isShield = false;
            isDouble = false;

        } else if (type < 90) {
            object.setImageResource(R.drawable.bomb);
            isCoin = false;
            isBomb = true;
            isShield = false;
            isDouble = false;

        } else if (type < 95) {
            object.setImageResource(R.drawable.shield);
            isCoin = false;
            isBomb = false;
            isShield = true;
            isDouble = false;
            object.setElevation(20f);
            object.setScaleX(1.2f);
            object.setScaleY(1.2f);


        } else {
            object.setImageResource(R.drawable.double_score);
            isCoin = false;
            isBomb = false;
            isShield = false;
            isDouble = true;
            object.setElevation(20f);
            object.setScaleX(1.2f);
            object.setScaleY(1.2f);

        }


        object.setClickable(true);
        object.setScaleType(ImageView.ScaleType.FIT_CENTER);

        int size = 170;

        RelativeLayout.LayoutParams params =
                new RelativeLayout.LayoutParams(size, size);

        int maxX = gameLayout.getWidth() - size;
        params.leftMargin = random.nextInt(Math.max(maxX, 1));
        params.topMargin = 0;

        object.setLayoutParams(params);
        gameLayout.addView(object);

        object.setOnClickListener(v -> {

            if (gameOver) return;

            if (isCoin) {

                collected[0] = true;  // mark collected

                int points = doubleScoreActive ? 2 : 1;
                score += points;
                scoreText.setText("SCORE " + score);

                coinSound.start();
                gameLayout.removeView(object);

            } else if (isBomb) {

                if (shieldActive) {
                    shieldActive = false;
                    gameLayout.removeView(object);
                } else {
                    bombSound.start();
                    vibrate();
                    showGameOver();
                }

            } else if (isShield) {

                shieldActive = true;
                showPowerUpText("SHIELD ACTIVE!");
                startPowerTimer(true);


                gameLayout.removeView(object);


            } else if (isDouble) {

                doubleScoreActive = true;
                showPowerUpText("DOUBLE SCORE!");
                startPowerTimer(false);


                gameLayout.removeView(object);
                ;
            }
        });


        ObjectAnimator animator =
                ObjectAnimator.ofFloat(object,
                        "translationY",
                        0f,
                        gameLayout.getHeight());

        animator.setDuration(fallDuration);
        animator.start();

        animator.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {

                if (!gameOver && isCoin && !collected[0]) {
                    showGameOver();
                }


                gameLayout.removeView(object);
            }
        });
    }






    private void showGameOver() {

        gameOver = true;
        handler.removeCallbacksAndMessages(null);

        if (score > highScore) {
            highScore = score;
            prefs.edit().putInt("highScore", highScore).apply();
        }

        // Overlay background
        RelativeLayout overlay = new RelativeLayout(this);
        overlay.setBackgroundColor(0xCC000000);

        RelativeLayout.LayoutParams overlayParams =
                new RelativeLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT);

        // Center container
        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(60, 60, 60, 60);
        container.setGravity(Gravity.CENTER_HORIZONTAL);

        RelativeLayout.LayoutParams containerParams =
                new RelativeLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT);

        containerParams.addRule(RelativeLayout.CENTER_IN_PARENT);

        // GAME OVER TEXT
        TextView gameOverText = new TextView(this);
        gameOverText.setText("GAME OVER\nScore: " + score + "\nHigh Score: " + highScore);
        gameOverText.setTextSize(24);
        gameOverText.setTextColor(0xFFFFFFFF);
        gameOverText.setGravity(Gravity.CENTER);

        LinearLayout.LayoutParams textParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT);

        textParams.bottomMargin = 60;

        container.addView(gameOverText, textParams);

        // RETRY BUTTON
        Button retryButton = new Button(this);
        retryButton.setText("RETRY");
        retryButton.setBackgroundColor(0xFF4CAF50);
        retryButton.setTextColor(0xFFFFFFFF);

        LinearLayout.LayoutParams retryParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT);

        retryParams.bottomMargin = 30;

        container.addView(retryButton, retryParams);

        // QUIT BUTTON
        Button quitButton = new Button(this);
        quitButton.setText("QUIT");
        quitButton.setBackgroundColor(0xFFF44336);
        quitButton.setTextColor(0xFFFFFFFF);

        LinearLayout.LayoutParams quitParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT);

        container.addView(quitButton, quitParams);

        overlay.addView(container, containerParams);

        gameLayout.addView(overlay, overlayParams);

        retryButton.setOnClickListener(v -> recreate());
        quitButton.setOnClickListener(v -> finish());
    }


    private void vibrate() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(
                    VibrationEffect.createOneShot(300,
                            VibrationEffect.DEFAULT_AMPLITUDE));
        } else {
            vibrator.vibrate(300);
        }
    }
}
