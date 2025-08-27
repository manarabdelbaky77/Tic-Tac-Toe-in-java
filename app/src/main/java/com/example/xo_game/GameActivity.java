package com.example.xo_game;

import android.app.Dialog;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;

import com.example.xo_game.utils.Utilities;

// multithreading
public class GameActivity extends AppCompatActivity {
    // there is one and only one main thread for the whole app and still alive till the app ends
    // two main components that makes main/ui thread alive: 1- Looper 2- Message queue
    String choice = "";
    int mins = 0;
    int secs = 0;
    TextView counter, player;
    String firstPlayerSign = "";
    String secondPlayerSign = "";
    boolean isFirstPlayerTurn = true;
    String[] board = new String[9];
    ConstraintLayout boardContainer;
    Runnable timerRunnable = null;
    androidx.appcompat.app.AlertDialog dialog ;
    private Handler mainHandler = new Handler(Looper.getMainLooper());

    // main thread.  ---> UI initialization or changes on it
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);
        initViews();
        Intent intent = getIntent();
        choice = intent.getStringExtra(Utilities.startingPlayer);
        firstPlayerSign = choice;
        secondPlayerSign = choice.equals("X") ? "O" : "X";
        startTimer();
    }

    private void initViews() {
        counter = findViewById(R.id.counter);
        player = findViewById(R.id.player);
        boardContainer = findViewById(R.id.xo_board);
    }

    private void stopTimer() {
        mins = 0;
        secs = 0;
        mainHandler.removeCallbacks(timerRunnable);
    }

    private void startTimer() {
        stopTimer();
        timerRunnable = new Runnable() {
            @Override
            public void run() {
                secs++;
                if (secs == 60) {
                    secs = 0;
                    mins++;
                }
                counter.setText(String.format("%02d", mins) + ":" + String.format("%02d", secs));
                mainHandler.postDelayed(this, 1000);
            }
        };

        mainHandler.post(timerRunnable);

    }

    public void cellClick(View v) {
        ImageView cell = findViewById(v.getId());
        int index = Integer.parseInt(cell.getTag().toString());
        if (cell.getDrawable() == null) {
            if (isFirstPlayerTurn) {
                if (firstPlayerSign.equals("X")) {
                    cell.setImageResource(R.drawable.x);
                } else {
                    cell.setImageResource(R.drawable.o);
                }
                board[index] = firstPlayerSign;
//                player.setText(R.string.secondplayer_sturn);
            } else {
                if (secondPlayerSign.equals("X")) {
                    cell.setImageResource(R.drawable.x);
                } else {
                    cell.setImageResource(R.drawable.o);
                }
                board[index] = secondPlayerSign;
//                player.setText(R.string.firstplayer_sturn);
            }
            String winner = checkWinner();

            if (winner != null) {
                player.setText("Winner: " + winner);
                dialog= new AlertDialog.Builder(this, R.style.MyAlertDialogTheme)
                        .setTitle("Winner winner chicken dinner")
                        .setMessage("Player "+winner+ " won!!").setIcon(R.drawable.ic_winner).show();
                resetGame();
                isFirstPlayerTurn= winner==firstPlayerSign? true: false;
            } else if (isBoardFull()) {
                player.setText("Draw!");
                dialog= new AlertDialog.Builder(this, R.style.MyAlertDialogTheme)
                        .setTitle("Hello losers")
                        .setMessage("No winner here")
                        .setIcon(R.drawable.ic_loser).show();
                resetGame();
                isFirstPlayerTurn = !isFirstPlayerTurn;
            } else {
                isFirstPlayerTurn = !isFirstPlayerTurn;
            }


            if (isFirstPlayerTurn){
                player.setText(R.string.firstplayer_sturn);
            }else{
                player.setText(R.string.secondplayer_sturn);
            }


        }
    }

    private String checkWinner() {
        // rows
        for (int i = 0; i <= 6; i += 3) {
            if (board[i] != null && board[i].equals(board[i + 1]) && board[i].equals(board[i + 2])) {
                return board[i];
            }
        }
        // columns
        for (int i = 0; i < 3; i++) {
            if (board[i] != null && board[i].equals(board[i + 3]) && board[i].equals(board[i + 6])) {
                return board[i];
            }
        }
        // Diagonals
        if (board[0] != null && board[0].equals(board[4]) && board[0].equals(board[8]))
            return board[0];
        if (board[2] != null && board[2].equals(board[4]) && board[2].equals(board[6]))
            return board[2];

        return null;
    }

    private boolean isBoardFull() {
        for (int i = 0; i < 9; i++) {
            if (board[i] == null)
                return false;
        }
        return true;
    }

    private void resetGame() {
  /* for (int i = 0; i < 9; i++) {
        String cellID = "cell" + i;
        int resID = getResources().getIdentifier(cellID, "id", getPackageName());
        ImageView cell = findViewById(resID);
        cell.setImageDrawable(null);
    }*/

        dialog.show();
        // reset players move
        for (int i = 0; i < board.length; i++) {
            ImageView image = (ImageView) boardContainer.findViewWithTag(String.valueOf(i));
            image.setClickable(false);
        }
        stopTimer();
        mainHandler.postDelayed(() -> {
            {
                for (int i = 0; i < board.length; i++) {
                    board[i] = null;
                    ImageView image = (ImageView) boardContainer.findViewWithTag(String.valueOf(i));
                    image.setImageDrawable(null);
                    image.setClickable(true);
                }
                //isFirstPlayerTurn = true;
                //player.setText(R.string.firstplayer_sturn);
                startTimer();
                dialog.dismiss();
            }
        }, 2000);

    }

}