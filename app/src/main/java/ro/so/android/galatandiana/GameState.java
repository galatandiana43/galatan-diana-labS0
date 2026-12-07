package ro.so.android.galatandiana;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class GameState {

    public final List<Cell> snake = new ArrayList<>(Arrays.asList(
            new Cell(4, 4),
            new Cell(3, 4),
            new Cell(2, 4)
    ));

    public final List<Cell> obstacles = new ArrayList<>();

    private int dx = 1;
    private int dy = 0;
    private boolean directionChanged = false;


    public GameState() {
        obstacles.add(new Cell(7, 2));
        obstacles.add(new Cell(1, 8));
    }

    public boolean requestDirection(int newDx, int newDy) {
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

    public void update(int cols, int rows) {
        Cell head = snake.get(0);

        int nextCol = (head.col + dx + cols) % cols;
        int nextRow = (head.row + dy + rows) % rows;

        snake.add(0, new Cell(nextCol, nextRow));
        snake.remove(snake.size() - 1);

        directionChanged = false;
    }
}
