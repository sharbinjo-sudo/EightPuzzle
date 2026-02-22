package com.eight.puzzle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Collections;

public class MainActivity extends AppCompatActivity {

    private GridLayout gridLayout;
    private ArrayList<Button> tiles;
    private ArrayList<Integer> numbers;
    private TextView stepCounterText;
    private int stepCount = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        gridLayout = findViewById(R.id.gridLayout);
        stepCounterText = findViewById(R.id.stepCounter);
        tiles = new ArrayList<>();

        int screenWidth = getResources().getDisplayMetrics().widthPixels;
        int tileSize = screenWidth / 3 - 60;

        for (int i = 0; i < 9; i++) {
            Button b = new Button(this);
            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width = tileSize;
            params.height = tileSize;
            params.setMargins(8, 8, 8, 8);
            b.setLayoutParams(params);

            b.setTextSize(22);
            b.setAllCaps(false);
            b.setTextColor(Color.WHITE);
            b.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.teal_700));
            b.setElevation(6);

            gridLayout.addView(b);
            tiles.add(b);
        }

        shuffle();

        findViewById(R.id.btnShuffle).setOnClickListener(v -> shuffle());
        findViewById(R.id.btnHint).setOnClickListener(v -> showHint());
    }

    private void shuffle() {
        numbers = new ArrayList<>();
        for (int i = 1; i <= 8; i++) numbers.add(i);
        numbers.add(0);
        Collections.shuffle(numbers);
        stepCount = 0;
        updateStepCounter();
        updateBoard();
        setTileListeners();
    }

    private void setTileListeners() {
        for (Button tile : tiles) {
            tile.setOnClickListener(v -> moveTile(tile));
        }
    }

    private void moveTile(Button tile) {
        int index = tiles.indexOf(tile);
        int emptyIndex = numbers.indexOf(0);

        if (isAdjacent(index, emptyIndex)) {
            Collections.swap(numbers, index, emptyIndex);
            stepCount++;
            updateStepCounter();
            updateBoard();

            if (isSolved()) {
                Toast.makeText(this, "🎉 Solved in " + stepCount + " steps!", Toast.LENGTH_LONG).show();
            }
        }
    }

    private void updateStepCounter() {
        stepCounterText.setText("Steps: " + stepCount);
    }

    private void updateBoard() {
        for (int i = 0; i < 9; i++) {
            int num = numbers.get(i);
            tiles.get(i).setText(num == 0 ? "" : String.valueOf(num));
            tiles.get(i).setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.teal_700));
        }
    }

    private boolean isAdjacent(int a, int b) {
        int rowA = a / 3, colA = a % 3;
        int rowB = b / 3, colB = b % 3;
        return Math.abs(rowA - rowB) + Math.abs(colA - colB) == 1;
    }

    private boolean isSolved() {
        for (int i = 0; i < 8; i++) {
            if (numbers.get(i) != i + 1) return false;
        }
        return numbers.get(8) == 0;
    }

    /** 👇 Hint logic */
    private void showHint() {
        int emptyIndex = numbers.indexOf(0);
        int bestTile = -1;

        for (int i = 0; i < 9; i++) {
            if (numbers.get(i) != 0 && isAdjacent(i, emptyIndex)) {
                int correctRow = (numbers.get(i) - 1) / 3;
                int correctCol = (numbers.get(i) - 1) % 3;
                int currentRow = i / 3;
                int currentCol = i % 3;
                int emptyRow = emptyIndex / 3;
                int emptyCol = emptyIndex % 3;

                int oldDist = Math.abs(currentRow - correctRow) + Math.abs(currentCol - correctCol);
                int newDist = Math.abs(emptyRow - correctRow) + Math.abs(emptyCol - correctCol);
                if (newDist < oldDist) {
                    bestTile = i;
                    break;
                }
            }
        }

        if (bestTile == -1) {
            Toast.makeText(this, "No optimal move found 😅", Toast.LENGTH_SHORT).show();
            return;
        }

        Button hintTile = tiles.get(bestTile);
        hintTile.setBackgroundTintList(ContextCompat.getColorStateList(this, android.R.color.holo_orange_light));

        Toast.makeText(this, "Hint: move this tile!", Toast.LENGTH_SHORT).show();

        new Handler().postDelayed(() ->
                hintTile.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.teal_700)), 1000);
    }
}
