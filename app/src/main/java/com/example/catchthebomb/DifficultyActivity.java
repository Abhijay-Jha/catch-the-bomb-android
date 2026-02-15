package com.example.catchthebomb;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class DifficultyActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_difficulty);

        SharedPreferences prefs = getSharedPreferences("GameData", MODE_PRIVATE);

        Button easy = findViewById(R.id.easyBtn);
        Button medium = findViewById(R.id.mediumBtn);
        Button hard = findViewById(R.id.hardBtn);

        easy.setOnClickListener(v -> {
            prefs.edit().putString("difficulty", "easy").apply();
            finish();
        });

        medium.setOnClickListener(v -> {
            prefs.edit().putString("difficulty", "medium").apply();
            finish();
        });

        hard.setOnClickListener(v -> {
            prefs.edit().putString("difficulty", "hard").apply();
            finish();
        });
    }
}
