package ro.so.android.galatandiana;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public final class GameEngine {

    public enum Status {
        RUNNING,
        GAME_OVER,
        WON
    }

    public final List<Cell> snake = new ArrayList<>();
    public final List<Cell> obstacles = new ArrayList<>();
    public Cell food;

    private final int cols;
    private final int rows;
    private final Random random = new Random();

    private int dx;
    private int dy;
    private boolean directionChanged;
    private int score;
    private Status status;

    public GameEngine(int cols, int rows) {
        this.cols = cols;
        this.rows = rows;
        reset();
    }

    public void reset() {
        snake.clear();
        snake.add(new Cell(4, 4));
        snake.add(new Cell(3, 4));
        snake.add(new Cell(2, 4));

        obstacles.clear();
        obstacles.add(new Cell(7, 2));
        obstacles.add(new Cell(1, 8));

        dx = 1;
        dy = 0;
        directionChanged = false;
        score = 0;
        status = Status.RUNNING;

        spawnFood();
    }

    public int getScore() {
        return score;
    }

    public Status getStatus() {
        return status;
    }

    public boolean isGameOver() {
        return status != Status.RUNNING;
    }

    public static boolean isInside(int col, int row, int cols, int rows) {
        return col >= 0 && col < cols
                && row >= 0 && row < rows;
    }

    public boolean requestDirection(int newDx, int newDy) {
        if (status != Status.RUNNING) {
            return false;
        }

        if (directionChanged) {
            return false;
        }

        if (newDx == -dx && newDy == -dy) {
            return false;
        }

        if (newDx == dx && newDy == dy) {
            return false;
        }

        dx = newDx;
        dy = newDy;
        directionChanged = true;
        return true;
    }

    public void update() {
        if (status != Status.RUNNING) {
            return;
        }

        Cell head = snake.get(0);

        int nextCol = head.col + dx;
        int nextRow = head.row + dy;

        if (!isInside(nextCol, nextRow, cols, rows)) {
            status = Status.GAME_OVER;
            return;
        }

        if (contains(obstacles, obstacles.size(), nextCol, nextRow)) {
            status = Status.GAME_OVER;
            return;
        }

        boolean eating = food != null
                && nextCol == food.col && nextRow == food.row;

        int limit = eating ? snake.size() : snake.size() - 1;
        if (contains(snake, limit, nextCol, nextRow)) {
            status = Status.GAME_OVER;
            return;
        }

        snake.add(0, new Cell(nextCol, nextRow));

        if (eating) {
            score++;
            spawnFood();
        } else {
            snake.remove(snake.size() - 1);
        }

        directionChanged = false;
    }

    private void spawnFood() {
        List<Cell> free = collectFreeCells();

        if (free.isEmpty()) {
            food = null;
            status = Status.WON;
            return;
        }

        food = free.get(random.nextInt(free.size()));
    }

    private List<Cell> collectFreeCells() {
        List<Cell> free = new ArrayList<>();

        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                if (!contains(snake, snake.size(), col, row)
                        && !contains(obstacles, obstacles.size(), col, row)) {
                    free.add(new Cell(col, row));
                }
            }
        }

        return free;
    }

    private boolean contains(List<Cell> cells, int limit, int col, int row) {
        for (int i = 0; i < limit; i++) {
            Cell cell = cells.get(i);
            if (cell.col == col && cell.row == row) {
                return true;
            }
        }
        return false;
    }
}