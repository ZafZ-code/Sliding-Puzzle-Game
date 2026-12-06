package services;

import models.Difficulty;
import models.PuzzleBoard;
import models.ScoreEntry;

/**
 * Keeps the state of ONE game: the board, the move counter, the elapsed time
 * and whether the player has won. It has no JavaFX code: the controller owns
 * the real timer and simply calls tick() once per second.
 */
public final class GameManager {

    private final Difficulty difficulty;
    private final PuzzleGenerator generator = new PuzzleGenerator();

    private PuzzleBoard initialBoard; // kept so that "Restart" replays the same puzzle
    private PuzzleBoard board;
    private int moves;
    private int elapsedSeconds;
    private boolean running;
    private boolean won;

    public GameManager(Difficulty difficulty) {
        this.difficulty = difficulty;
        startNewGame();
    }

    /** Generates a brand new random puzzle and resets counters. */
    public void startNewGame() {
        initialBoard = generator.generate(difficulty.getSize());
        restart();
    }

    /** Replays the current puzzle from its starting position. */
    public void restart() {
        board = initialBoard.copy();
        moves = 0;
        elapsedSeconds = 0;
        running = true;
        won = false;
    }

    /**
     * Tries to slide the tile at (row, col).
     *
     * return true if the tile moved. Illegal moves (or moves after the victory)
     *         change nothing and do not count.
     */
    public boolean tryMove(int row, int col) {
        if (won || !board.move(row, col)) {
            return false;
        }
        moves++;
        if (board.isSolved()) {
            won = true;
            running = false; // the clock stops
        }
        return true;
    }

    /** Called once per second by the controller's timer. */
    // Will be called in PuzzleController.onTimerTick() to add the time 
    public void tick() {
        if (running) {
            elapsedSeconds++;
        }
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public PuzzleBoard getBoard() {
        return board;
    }

    public int getMoves() {
        return moves;
    }

    public int getElapsedSeconds() {
        return elapsedSeconds;
    }

    public String getElapsedText() {
        return ScoreEntry.formatTime(elapsedSeconds);
    }

    public boolean isWon() {
        return won;
    }
}
