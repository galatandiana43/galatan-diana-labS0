package ro.so.android.galatandiana;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public class GameActivity extends AppCompatActivity {
    private static final String TAG = "Lab05";

    private BoardView boardView;
    private GameLoop gameLoop;
    private TextView textScore;
    private final GameSounds sounds = new GameSounds();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Log.d(TAG, getClass().getSimpleName() + " onCreate");

        EdgeToEdge.enable(this);

        setContentView(R.layout.activity_game);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.gameRoot),
                (view, windowInsets) -> {
                    Insets insets = windowInsets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                                    | WindowInsetsCompat.Type.displayCutout()
                    );
                    view.setPadding(
                            insets.left, insets.top,
                            insets.right, insets.bottom
                    );
                    return windowInsets;
                }
        );

        Log.d(TAG, getClass().getSimpleName() + " PID=" + android.os.Process.myPid());

        boardView = findViewById(R.id.boardView);
        textScore = findViewById(R.id.textScore);

        Button buttonUp = findViewById(R.id.buttonUp);
        Button buttonDown = findViewById(R.id.buttonDown);
        Button buttonLeft = findViewById(R.id.buttonLeft);
        Button buttonRight = findViewById(R.id.buttonRight);

        buttonUp.setOnClickListener(v -> boardView.changeDirection(0, -1));
        buttonDown.setOnClickListener(v -> boardView.changeDirection(0, 1));
        buttonLeft.setOnClickListener(v -> boardView.changeDirection(-1, 0));
        buttonRight.setOnClickListener(v -> boardView.changeDirection(1, 0));

        gameLoop = new GameLoop(() -> {
            int scoreBefore = boardView.getScore();

            boardView.updateGame();
            refreshGameUi();

            if (boardView.getScore() > scoreBefore) {
                sounds.eat();
            }

            if (boardView.isGameOver()) {
                gameLoop.stop();
                Log.d(TAG, "FINAL: " + boardView.getStatus() + ", scor=" + boardView.getScore());
                sounds.gameOver(boardView.getStatus() == GameState.Status.WON);
                showGameOverDialog();
            }
        });
        gameLoop.setIntervalMs(300L);

        Button buttonSlow = findViewById(R.id.buttonSlow);
        Button buttonFast = findViewById(R.id.buttonFast);

        buttonSlow.setOnClickListener(v -> gameLoop.setIntervalMs(300L));
        buttonFast.setOnClickListener(v -> gameLoop.setIntervalMs(150L));

        Button buttonBack = findViewById(R.id.buttonBack);

        buttonBack.setOnClickListener(view -> {
            Log.d(TAG, "Inchidem GameActivity");
            finish();
        });

        refreshGameUi();
    }

    private void refreshGameUi() {
        int score = boardView.getScore();
        GameState.Status status = boardView.getStatus();

        if (status == GameState.Status.GAME_OVER) {
            textScore.setText(getString(R.string.game_over, score));
        } else if (status == GameState.Status.WON) {
            textScore.setText(getString(R.string.game_won, score));
        } else {
            textScore.setText(getString(R.string.score, score));
        }
    }

    private void restartGame() {
        Log.d(TAG, "RESTART");
        gameLoop.stop();
        boardView.restartGame();
        refreshGameUi();
        gameLoop.start();
    }

    private void showGameOverDialog() {
        boolean won = boardView.getStatus() == GameState.Status.WON;

        View content = getLayoutInflater().inflate(R.layout.dialog_game_over, null);

        TextView dialogTitle = content.findViewById(R.id.dialogTitle);
        TextView dialogSubtitle = content.findViewById(R.id.dialogSubtitle);
        TextView dialogScore = content.findViewById(R.id.dialogScore);

        dialogTitle.setText(won ? R.string.won_title : R.string.game_over_title);
        dialogSubtitle.setText(won ? R.string.game_over_reason_won : R.string.game_over_reason_lost);
        dialogScore.setText(String.valueOf(boardView.getScore()));

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setView(content)
                .setCancelable(false)
                .create();

        Button dialogButtonRestart = content.findViewById(R.id.dialogButtonRestart);
        Button dialogButtonMenu = content.findViewById(R.id.dialogButtonMenu);

        dialogButtonRestart.setOnClickListener(v -> {
            dialog.dismiss();
            restartGame();
        });

        dialogButtonMenu.setOnClickListener(v -> {
            dialog.dismiss();
            finish();
        });

        dialog.show();
    }

    @Override
    protected void onStart() {
        super.onStart();
        Log.d(TAG, getClass().getSimpleName() + " onStart");
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, getClass().getSimpleName() + " onResume");
        sounds.start();
        if (!boardView.isGameOver()) {
            gameLoop.start();
        }
    }

    @Override
    protected void onPause() {
        gameLoop.stop();
        sounds.stop();
        super.onPause();
        Log.d(TAG, getClass().getSimpleName() + " onPause");
    }

    @Override
    protected void onStop() {
        super.onStop();
        Log.d(TAG, getClass().getSimpleName() + " onStop");
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        Log.d(TAG, getClass().getSimpleName() + " onRestart");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, getClass().getSimpleName() + " onDestroy");
    }
}