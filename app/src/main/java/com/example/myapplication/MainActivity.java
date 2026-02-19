package com.example.myapplication;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class MainActivity extends AppCompatActivity {

    private enum Player {
        X, O
    }

    private Player currentPlayer;
    private Player[][] board;
    private boolean gameOver;

    private TextView turnTextView;
    private TextView resultTextView;
    private Button newGameButton;
    private Button helpButton;
    private List<ImageButton> cells;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        turnTextView = findViewById(R.id.turnTextView);
        resultTextView = findViewById(R.id.resultTextView);
        newGameButton = findViewById(R.id.button);
        helpButton = findViewById(R.id.button2);

        cells = new ArrayList<>();
        cells.add(findViewById(R.id.imageButton2));
        cells.add(findViewById(R.id.imageButton3));
        cells.add(findViewById(R.id.imageButton4));
        cells.add(findViewById(R.id.imageButton5));
        cells.add(findViewById(R.id.imageButton6));
        cells.add(findViewById(R.id.imageButton7));
        cells.add(findViewById(R.id.imageButton8));
        cells.add(findViewById(R.id.imageButton9));
        cells.add(findViewById(R.id.imageButton10));

        newGame(null);
    }

    public void newGame(View view) {
        currentPlayer = Player.X;
        board = new Player[3][3];
        gameOver = false;

        turnTextView.setText("Torn del jugador X");
        resultTextView.setText("");
        newGameButton.setEnabled(false);
        helpButton.setEnabled(true);

        for (ImageButton cell : cells) {
            cell.setImageResource(android.R.color.transparent);
            cell.setEnabled(true);
        }
    }

    public void onCellClicked(View view) {
        if (gameOver) return;

        ImageButton clickedButton = (ImageButton) view;
        int buttonIndex = cells.indexOf(clickedButton);
        int row = buttonIndex / 3;
        int col = buttonIndex % 3;

        if (board[row][col] == null) {
            board[row][col] = currentPlayer;
            if (currentPlayer == Player.X) {
                clickedButton.setImageResource(R.drawable.ic_x);
            } else {
                clickedButton.setImageResource(R.drawable.ic_o);
            }
            clickedButton.setEnabled(false);

            if (checkWin(currentPlayer)) {
                endGame(currentPlayer.toString() + " guanya!");
            } else if (isBoardFull()) {
                endGame("Empat!");
            } else {
                currentPlayer = (currentPlayer == Player.X) ? Player.O : Player.X;
                turnTextView.setText("Torn del jugador " + currentPlayer.toString());
            }
        }
    }

    private boolean checkWin(Player player) {
        // Check rows
        for (int i = 0; i < 3; i++) {
            if (board[i][0] == player && board[i][1] == player && board[i][2] == player) {
                return true;
            }
        }
        // Check columns
        for (int i = 0; i < 3; i++) {
            if (board[0][i] == player && board[1][i] == player && board[2][i] == player) {
                return true;
            }
        }
        // Check diagonals
        if (board[0][0] == player && board[1][1] == player && board[2][2] == player) {
            return true;
        }
        if (board[0][2] == player && board[1][1] == player && board[2][0] == player) {
            return true;
        }
        return false;
    }

    private boolean isBoardFull() {
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                if (board[i][j] == null) {
                    return false;
                }
            }
        }
        return true;
    }

    private void endGame(String message) {
        gameOver = true;
        resultTextView.setText(message);
        newGameButton.setEnabled(true);
        helpButton.setEnabled(false);
    }

    public void onHelpClicked(View view) {
        if (gameOver) return;

        // 1. Check if we can win
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                if (board[i][j] == null) {
                    board[i][j] = currentPlayer;
                    if (checkWin(currentPlayer)) {
                        onCellClicked(cells.get(i * 3 + j));
                        return;
                    }
                    board[i][j] = null;
                }
            }
        }

        // 2. Check if the opponent can win and block them
        Player opponent = (currentPlayer == Player.X) ? Player.O : Player.X;
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                if (board[i][j] == null) {
                    board[i][j] = opponent;
                    if (checkWin(opponent)) {
                        onCellClicked(cells.get(i * 3 + j));
                        return;
                    }
                    board[i][j] = null;
                }
            }
        }

        // 3. Take the center if available
        if (board[1][1] == null) {
            onCellClicked(cells.get(4));
            return;
        }

        // 4. Take a random corner if available
        List<Integer> corners = new ArrayList<>();
        if (board[0][0] == null) corners.add(0);
        if (board[0][2] == null) corners.add(2);
        if (board[2][0] == null) corners.add(6);
        if (board[2][2] == null) corners.add(8);

        if (!corners.isEmpty()) {
            Random rand = new Random();
            onCellClicked(cells.get(corners.get(rand.nextInt(corners.size()))));
            return;
        }

        // 5. Take any available cell
        List<Integer> availableCells = new ArrayList<>();
        for (int i = 0; i < 9; i++) {
            if (board[i / 3][i % 3] == null) {
                availableCells.add(i);
            }
        }

        if (!availableCells.isEmpty()) {
            Random rand = new Random();
            onCellClicked(cells.get(availableCells.get(rand.nextInt(availableCells.size()))));
        }
    }
}