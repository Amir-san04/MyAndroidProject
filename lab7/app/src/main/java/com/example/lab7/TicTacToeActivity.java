package com.example.lab7;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.tabs.TabLayout;

public class TicTacToeActivity extends AppCompatActivity {

    private Button[] buttons = new Button[9];
    private boolean xTurn = true;
    private int roundCount = 0;
    private int scoreX = 0;
    private int scoreO = 0;

    private TextView tvStatus, tvScoreX, tvScoreO;
    private TabLayout tabLayout;

    private static final String PREFS_NAME = "tictactoe_prefs";
    private static final String KEY_BOARD = "board_state";
    private static final String KEY_TURN = "x_turn";
    private static final String KEY_COUNT = "round_count";
    private static final String KEY_SCORE_X = "score_x";
    private static final String KEY_SCORE_O = "score_o";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tic_tac_toe);

        tvStatus = findViewById(R.id.tvStatus);
        tvScoreX = findViewById(R.id.tvScoreX);
        tvScoreO = findViewById(R.id.tvScoreO);
        tabLayout = findViewById(R.id.tabLayout);

        if (tabLayout != null) {
            tabLayout.getTabAt(1).select();
            tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
                @Override
                public void onTabSelected(TabLayout.Tab tab) {
                    if (tab.getPosition() == 0) {
                        finish();
                    }
                }
                @Override
                public void onTabUnselected(TabLayout.Tab tab) {}
                @Override
                public void onTabReselected(TabLayout.Tab tab) {}
            });
        }

        for (int i = 0; i < 9; i++) {
            String buttonID = "btn" + i;
            int resID = getResources().getIdentifier(buttonID, "id", getPackageName());
            buttons[i] = findViewById(resID);
            final int index = i;
            buttons[i].setOnClickListener(v -> onButtonClick(index));
        }

        findViewById(R.id.btnReset).setOnClickListener(v -> resetGame());
        findViewById(R.id.btnResetScore).setOnClickListener(v -> resetScore());

        loadGameState();
        loadScore();
    }

    private void onButtonClick(int index) {
        if (!buttons[index].getText().toString().equals("")) {
            return;
        }

        if (xTurn) {
            buttons[index].setText("X");
        } else {
            buttons[index].setText("O");
        }

        roundCount++;

        if (checkForWin()) {
            if (xTurn) {
                scoreX++;
                playerWins("X");
            } else {
                scoreO++;
                playerWins("O");
            }
            updateScoreUI();
            saveScore();
        } else if (roundCount == 9) {
            draw();
        } else {
            xTurn = !xTurn;
            updateStatus();
            saveGameState();
        }
    }

    private boolean checkForWin() {
        String[][] field = new String[3][3];
        for (int i = 0; i < 9; i++) {
            field[i / 3][i % 3] = buttons[i].getText().toString();
        }

        for (int i = 0; i < 3; i++) {
            if (field[i][0].equals(field[i][1]) && field[i][0].equals(field[i][2]) && !field[i][0].equals("")) return true;
            if (field[0][i].equals(field[1][i]) && field[0][i].equals(field[2][i]) && !field[0][i].equals("")) return true;
        }

        if (field[0][0].equals(field[1][1]) && field[0][0].equals(field[2][2]) && !field[0][0].equals("")) return true;
        if (field[0][2].equals(field[1][1]) && field[0][2].equals(field[2][0]) && !field[0][2].equals("")) return true;

        return false;
    }

    private void playerWins(String player) {
        tvStatus.setText("Победил " + player + "!");
        disableButtons();
        saveGameState(); 
    }

    private void draw() {
        tvStatus.setText("Ничья!");
        saveGameState();
    }

    private void updateStatus() {
        tvStatus.setText("Ход: " + (xTurn ? "X" : "O"));
    }

    private void updateScoreUI() {
        tvScoreX.setText("X: " + scoreX);
        tvScoreO.setText("O: " + scoreO);
    }

    private void disableButtons() {
        for (Button b : buttons) b.setEnabled(false);
    }

    private void resetGame() {
        for (Button b : buttons) {
            b.setText("");
            b.setEnabled(true);
        }
        roundCount = 0;
        xTurn = true;
        updateStatus();
        saveGameState();
    }

    private void resetScore() {
        scoreX = 0;
        scoreO = 0;
        updateScoreUI();
        saveScore();
        Toast.makeText(this, "Счёт сброшен", Toast.LENGTH_SHORT).show();
    }

    private void saveGameState() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 9; i++) {
            String val = buttons[i].getText().toString();
            sb.append(val.isEmpty() ? "-" : val);
        }
        
        editor.putString(KEY_BOARD, sb.toString());
        editor.putBoolean(KEY_TURN, xTurn);
        editor.putInt(KEY_COUNT, roundCount);
        editor.apply();
    }

    private void loadGameState() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String board = prefs.getString(KEY_BOARD, "---------");
        xTurn = prefs.getBoolean(KEY_TURN, true);
        roundCount = prefs.getInt(KEY_COUNT, 0);

        for (int i = 0; i < 9; i++) {
            char c = board.charAt(i);
            if (c == 'X' || c == 'O') {
                buttons[i].setText(String.valueOf(c));
            } else {
                buttons[i].setText("");
            }
        }

        if (checkForWin()) {
            tvStatus.setText("Игра завершена");
            disableButtons();
        } else if (roundCount == 9) {
            tvStatus.setText("Ничья!");
            disableButtons();
        } else {
            updateStatus();
        }
    }

    private void saveScore() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putInt(KEY_SCORE_X, scoreX);
        editor.putInt(KEY_SCORE_O, scoreO);
        editor.apply();
    }

    private void loadScore() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        scoreX = prefs.getInt(KEY_SCORE_X, 0);
        scoreO = prefs.getInt(KEY_SCORE_O, 0);
        updateScoreUI();
    }
}
