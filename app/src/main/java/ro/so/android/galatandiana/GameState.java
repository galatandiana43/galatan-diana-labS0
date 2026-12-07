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

        // TODO 6: primul if este scris deja, ca exemplu: refuzam a doua
        // schimbare de directie inainte ca sarpele sa faca un pas.
        // Scrieti restul metodei, in ordinea de mai jos.
        //
        //   Regula 2: refuzam sensul opus.
        //     Sensul opus are ambele valori cu semn schimbat.
        //     Exemplu: mergem spre dreapta (1, 0) si se cere stanga (-1, 0).
        //     Scrieti un if care verifica:
        //         newDx == -dx && newDy == -dy
        //     si, daca este adevarat, face return false;
        //
        //   Regula 3: daca se cere aceeasi directie pe care o avem deja,
        //     nu avem ce schimba. Scrieti un if care verifica:
        //         newDx == dx && newDy == dy
        //     si, daca este adevarat, face return false;
        //
        //   Daca am ajuns aici, directia este buna:
        //     - puneti newDx in dx si newDy in dy;
        //     - puneti true in directionChanged;
        //     - inlocuiti linia "return false;" de la final cu return true;

        return false;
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
