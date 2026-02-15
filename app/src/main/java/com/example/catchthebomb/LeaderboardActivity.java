package com.example.catchthebomb;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class LeaderboardActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_leaderboard);

        SharedPreferences prefs = getSharedPreferences("GameData", MODE_PRIVATE);
        int highScore = prefs.getInt("highScore", 0);

        TextView highScoreText = findViewById(R.id.highScoreText);
        highScoreText.setText("Your High Score: " + highScore);
    }
}
