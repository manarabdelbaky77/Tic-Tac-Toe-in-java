package com.example.xo_game;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.xo_game.utils.Utilities;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
    }

    public void choosePlayer(View v) {
        String firstPlayer = "";
        if (v.getId() == R.id.X) {
            firstPlayer = "X";
        } else if (v.getId() == R.id.O) {
            firstPlayer = "O";
        }
        Intent intent = new Intent(MainActivity.this, GameActivity.class);
        intent.putExtra(Utilities.startingPlayer, firstPlayer);
        startActivity(intent);
    }
}