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

import java.util.UUID;

public class GameActivity extends AppCompatActivity {
    private static final String TAG = "Lab08";

    private BoardView boardView;
    private GameEngine engine;
    private GameLoop gameLoop;
    private TextView textScore;
    private final GameSounds sounds = new GameSounds();

    private GamePrefs prefs;
    private boolean hasBest;
    private int bestScore;
    private Button buttonSlow;
    private Button buttonFast;

    private GameResultDao dao;
    private String roundId;
    private GameResult pendingResult;
    private boolean saveScheduled;
    private boolean saveConfirmed;
    private TextView dialogSaveStatus;
    private Button dialogButtonRetrySave;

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

        engine = new GameEngine(BoardView.COLS, BoardView.ROWS);
        boardView.setEngine(engine);

        textScore = findViewById(R.id.textScore);

        Button buttonUp = findViewById(R.id.buttonUp);
        Button buttonDown = findViewById(R.id.buttonDown);
        Button buttonLeft = findViewById(R.id.buttonLeft);
        Button buttonRight = findViewById(R.id.buttonRight);

        buttonUp.setOnClickListener(v -> engine.requestDirection(0, -1));
        buttonDown.setOnClickListener(v -> engine.requestDirection(0, 1));
        buttonLeft.setOnClickListener(v -> engine.requestDirection(-1, 0));
        buttonRight.setOnClickListener(v -> engine.requestDirection(1, 0));

        gameLoop = new GameLoop(() -> {
            int scoreBefore = engine.getScore();

            engine.update();
            boardView.invalidate();
            refreshGameUi();

            if (engine.getScore() > scoreBefore) {
                sounds.eat();
            }

            if (engine.isGameOver()) {
                gameLoop.stop();
                Log.d(TAG, "FINAL: " + engine.getStatus() + ", scor=" + engine.getScore());
                sounds.gameOver(engine.getStatus() == GameEngine.Status.WON);
                boolean newBest = updateBestScore(engine.getScore());

                captureResult();
                saveResult();

                showGameOverDialog(newBest);
            }
        });

        prefs = new GamePrefs(this);

        hasBest = prefs.hasBestScore();
        bestScore = prefs.getBestScore();

        int intervalMs = prefs.getIntervalMs();
        gameLoop.setIntervalMs(intervalMs);

        buttonSlow = findViewById(R.id.buttonSlow);
        buttonFast = findViewById(R.id.buttonFast);

        buttonSlow.setOnClickListener(v -> selectSpeed(GamePrefs.INTERVAL_SLOW_MS));
        buttonFast.setOnClickListener(v -> selectSpeed(GamePrefs.INTERVAL_FAST_MS));

        updateSpeedButtons(intervalMs);

        GameDatabase db = GameDatabase.getInstance(this);
        dao = db.gameResultDao();

        startNewRound();

        Button buttonBack = findViewById(R.id.buttonBack);

        buttonBack.setOnClickListener(view -> {
            Log.d(TAG, "Inchidem GameActivity");
            finish();
        });

        refreshGameUi();
    }

    private void refreshGameUi() {
        int score = engine.getScore();
        GameEngine.Status status = engine.getStatus();

        if (status == GameEngine.Status.GAME_OVER) {
            textScore.setText(getString(R.string.game_over, score));
        } else if (status == GameEngine.Status.WON) {
            textScore.setText(getString(R.string.game_won, score));
        } else {
            textScore.setText(getString(R.string.score, score));
        }
    }

    private boolean updateBestScore(int candidate) {
        if (!hasBest || candidate > bestScore) {
            prefs.saveBestScore(candidate);
            hasBest = true;
            bestScore = candidate;
            Log.d(TAG, "RECORD NOU: " + candidate);
            return true;
        }

        return false;
    }

    private void selectSpeed(int intervalMs) {
        prefs.saveIntervalMs(intervalMs);
        gameLoop.setIntervalMs(intervalMs);
        updateSpeedButtons(intervalMs);
        Log.d(TAG, "SETARE salvata: interval=" + intervalMs + " ms");
    }

    private void updateSpeedButtons(int intervalMs) {
        buttonSlow.setAlpha(intervalMs == GamePrefs.INTERVAL_SLOW_MS ? 1f : 0.5f);
        buttonFast.setAlpha(intervalMs == GamePrefs.INTERVAL_FAST_MS ? 1f : 0.5f);
    }

    private void startNewRound() {
        roundId = UUID.randomUUID().toString();
        pendingResult = null;
        saveScheduled = false;
        saveConfirmed = false;
        Log.d(TAG, "RUNDA NOUA: " + roundId);
    }

    private void captureResult() {
        pendingResult = new GameResult(
                roundId,
                engine.getScore(),
                "puncte",
                engine.getStatus().name(),
                System.currentTimeMillis()
        );
    }

    private void saveResult() {
        if (pendingResult == null || saveScheduled || saveConfirmed) {
            return;
        }

        saveScheduled = true;
        updateSaveStatus();

        GameResult result = pendingResult;
        Log.d(TAG, "SALVARE programata: " + result.roundId + ", scor=" + result.resultValue);

        GameDatabase.IO.execute(() -> {
            try {
                long rowId = dao.insert(result);
                runOnUiThread(() -> onSaveSuccess(result, rowId));
            } catch (Exception e) {
                Log.e(TAG, "SALVARE esuata: " + result.roundId, e);
                runOnUiThread(() -> onSaveError(result));
            }
        });
    }

    private void onSaveSuccess(GameResult result, long rowId) {
        if (rowId == -1) {
            Log.d(TAG, "SALVARE ignorata, runda exista deja: " + result.roundId);
        } else {
            Log.d(TAG, "SALVARE confirmata: rowId=" + rowId);
        }

        if (result != pendingResult) {
            return;
        }

        saveScheduled = false;
        saveConfirmed = true;
        updateSaveStatus();
    }

    private void onSaveError(GameResult result) {
        if (result != pendingResult) {
            return;
        }

        saveScheduled = false;
        updateSaveStatus();
    }

    private void updateSaveStatus() {
        if (dialogSaveStatus == null) {
            return;
        }

        if (saveConfirmed) {
            dialogSaveStatus.setText(R.string.save_done);
        } else if (saveScheduled) {
            dialogSaveStatus.setText(R.string.save_pending);
        } else {
            dialogSaveStatus.setText(R.string.save_failed);
        }

        boolean failed = !saveConfirmed && !saveScheduled;
        dialogButtonRetrySave.setVisibility(failed ? View.VISIBLE : View.GONE);
    }

    private void restartGame() {
        Log.d(TAG, "RESTART");
        gameLoop.stop();
        startNewRound();
        engine.reset();
        boardView.invalidate();
        refreshGameUi();
        gameLoop.start();
    }

    private void showGameOverDialog(boolean newBest) {
        boolean won = engine.getStatus() == GameEngine.Status.WON;

        View content = getLayoutInflater().inflate(R.layout.dialog_game_over, null);

        TextView dialogTitle = content.findViewById(R.id.dialogTitle);
        TextView dialogSubtitle = content.findViewById(R.id.dialogSubtitle);
        TextView dialogScore = content.findViewById(R.id.dialogScore);

        dialogTitle.setText(won ? R.string.won_title : R.string.game_over_title);
        dialogSubtitle.setText(won ? R.string.game_over_reason_won : R.string.game_over_reason_lost);
        dialogScore.setText(String.valueOf(engine.getScore()));

        TextView dialogBest = content.findViewById(R.id.dialogBest);
        dialogBest.setText(getString(
                newBest ? R.string.new_best_score : R.string.best_score,
                bestScore
        ));

        dialogSaveStatus = content.findViewById(R.id.dialogSaveStatus);
        dialogButtonRetrySave = content.findViewById(R.id.dialogButtonRetrySave);
        dialogButtonRetrySave.setOnClickListener(v -> saveResult());
        updateSaveStatus();

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setView(content)
                .setCancelable(false)
                .create();

        dialog.setOnDismissListener(d -> {
            dialogSaveStatus = null;
            dialogButtonRetrySave = null;
        });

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
        if (!engine.isGameOver()) {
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