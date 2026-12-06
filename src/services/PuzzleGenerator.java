package services;

import models.PuzzleBoard;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Creates random puzzles that can always be solved.
 *
 * Why it is always solvable: we start from the solved board and only apply
 * LEGAL moves. Every legal move can be undone by sliding the same tile back,
 * so the player can always return to the solved board by undoing our moves in
 * reverse order. (A plain random shuffle of the numbers would produce
 * impossible puzzles half of the time.)
 */
public class PuzzleGenerator {

    /** Number of random moves per tile: 9 tiles -> 270 moves, 16 tiles -> 480 moves. */
    private static final int SHUFFLE_MOVES_PER_TILE = 30;

    /** Up, down, left, right as {rowChange, colChange}. */
    private static final int[][] DIRECTIONS = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};

    private final Random random = new Random();

    /** Returns a shuffled board that is solvable but not already solved. */
    public PuzzleBoard generate(int size) {
        PuzzleBoard board = shuffle(size);
        while (board.isSolved()) { // extremely unlikely, but a finished puzzle would be a boring start
            board = shuffle(size);
        }
        return board;
    }

    private PuzzleBoard shuffle(int size) {
        PuzzleBoard board = new PuzzleBoard(size);
        int previousEmptyRow = -1;
        int previousEmptyCol = -1;

        for (int i = 0; i < size * size * SHUFFLE_MOVES_PER_TILE; i++) {
            int emptyRow = board.getEmptyRow();
            int emptyCol = board.getEmptyCol();

            // Tiles that may slide into the empty cell, except the one that just moved
            // (moving it back would cancel the previous move).
            List<int[]> options = new ArrayList<>();
            for (int[] direction : DIRECTIONS) {
                int row = emptyRow + direction[0];
                int col = emptyCol + direction[1];
                boolean isPreviousPosition = row == previousEmptyRow && col == previousEmptyCol;
                if (board.canMove(row, col) && !isPreviousPosition) {
                    options.add(new int[]{row, col});
                }
            }

            int[] chosen = options.get(random.nextInt(options.size()));
            board.move(chosen[0], chosen[1]);
            previousEmptyRow = emptyRow;
            previousEmptyCol = emptyCol;
        }
        return board;
    }
}
