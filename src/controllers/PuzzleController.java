package controllers;

import app.Main;
import models.Difficulty;
import models.PuzzleBoard;
import models.ScoreEntry;
import services.GameManager;
import services.ScoreService;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Region;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;
import java.util.Optional;

/**
 * Controller of puzzle.fxml. It connects the screen to the game logic:
 *
 *   tile click -> handleTileClick() -> GameManager.tryMove() -> refresh labels and grid
 *   every second -> Timeline -> GameManager.tick() -> refresh the time label
 *   victory -> ScoreService.saveScore() (writes scores/scores.txt) -> dialog
 */
public class PuzzleController {

    private static final double BOARD_PIXEL_SIZE = 360;
    private static final double TILE_GAP = 8;

    @FXML private Label playerLabel;
    @FXML private Label movesLabel;
    @FXML private Label timeLabel;
    @FXML private Label bestLabel;
    @FXML private Label statusLabel;
    @FXML private GridPane puzzleGrid;

    private final ScoreService scoreService = new ScoreService();
    private GameManager gameManager;
    private String playerName;
    private Timeline timer;

    /** Called by FXMLLoader after injection: only prepares the timer (it is started later). */
    @FXML
    private void initialize() {
        timer = new Timeline(new KeyFrame(Duration.seconds(1), event -> onTimerTick()));
        timer.setCycleCount(Animation.INDEFINITE);
    }

    /** Called by Main.showPuzzle() right after the FXML is loaded. */
    public void startGame(Difficulty difficulty, String playerName) {
        this.playerName = ScoreEntry.cleanName(playerName);
        this.gameManager = new GameManager(difficulty);
        puzzleGrid.setHgap(TILE_GAP);
        puzzleGrid.setVgap(TILE_GAP);
        playerLabel.setText(this.playerName + "  ·  " + difficulty.getGridText());
        beginRound();
    }

    // ---------------------------------------------------------------- buttons

    @FXML
    private void handleRestart() {
        gameManager.restart(); // same puzzle, counters back to zero
        beginRound();
    }

    @FXML
    private void handleMenu() {
        goToMenu();
    }

    private void handleTileClick(int row, int col) {
        if (!gameManager.tryMove(row, col)) {
            return; // illegal move: nothing changes
        }
        refreshBoard();
        refreshStats();
        if (gameManager.isWon()) {
            onWin();
        }
    }

    // ------------------------------------------------------------------- game

    /** Shows the current game from its start and (re)starts the one-second timer. */
    private void beginRound() {
        statusLabel.setText("");
        refreshBoard();
        refreshStats();
        refreshBestScore();
        timer.playFromStart();
    }

    private void onTimerTick() {
        gameManager.tick();
        refreshStats();
    }

    private void onWin() {
        timer.stop();

        ScoreEntry entry = ScoreEntry.createNow(playerName, gameManager.getDifficulty(),
                gameManager.getMoves(), gameManager.getElapsedSeconds());
        String saveMessage;
        try {
            scoreService.saveScore(entry);
            saveMessage = "Score saved in " + scoreService.getScoreFile().getPath();
        } catch (IOException e) {
            saveMessage = "Could not save the score: " + e.getMessage();
        }
        statusLabel.setText(saveMessage);
        refreshBestScore();

        showVictoryDialog(saveMessage);
    }
    /*Create notification after victory */
    private void showVictoryDialog(String saveMessage) {
        ButtonType newGameButton = new ButtonType("New Game", ButtonBar.ButtonData.OK_DONE);
        ButtonType menuButton = new ButtonType("Main Menu", ButtonBar.ButtonData.CANCEL_CLOSE);

        Alert dialog = new Alert(Alert.AlertType.INFORMATION, "", newGameButton, menuButton);
        dialog.setTitle("Puzzle solved");
        dialog.setHeaderText("You won, " + playerName + "!");
        dialog.setContentText("Moves: " + gameManager.getMoves()
                + "\nTime: " + gameManager.getElapsedText()
                + "\n\n" + saveMessage);
        dialog.initOwner(puzzleGrid.getScene().getWindow());
        try {
            dialog.getDialogPane().getStylesheets().add(Main.getStylesheetUrl());
        } catch (IOException e) {
            // The dialog simply keeps the default look.
        }

        Optional<ButtonType> choice = dialog.showAndWait();
        if (choice.isPresent() && choice.get() == newGameButton) {
            gameManager.startNewGame();
            beginRound();
        } else {
            goToMenu();
        }
    }

    private void goToMenu() {
        timer.stop(); // otherwise the timer would keep running behind the menu
        try {
            Main.showMenu((Stage) puzzleGrid.getScene().getWindow());
        } catch (IOException e) {
            statusLabel.setText("Could not open the menu: " + e.getMessage());
        }
    }

    // ---------------------------------------------------------------- display

    private void refreshStats() {
        movesLabel.setText("Moves: " + gameManager.getMoves());
        timeLabel.setText("Time: " + gameManager.getElapsedText());
    }

    private void refreshBestScore() {
        try {
            ScoreEntry best = scoreService.getBestScore(gameManager.getDifficulty());
            bestLabel.setText(best == null
                    ? "Best score: none yet"
                    : "Best score: " + best.moves() + " moves  ·  " + best.timeText() + "  (" + best.player() + ")");
        } catch (IOException e) {
            bestLabel.setText("Best score: unavailable");
        }
    }

    /**
     * Rebuilds the grid from the board. The number of cells depends on the
     * difficulty, so the nodes are created in Java and not written in the FXML.
     */
    private void refreshBoard() {
        PuzzleBoard board = gameManager.getBoard();
        int size = board.getSize();
        double tileSize = (BOARD_PIXEL_SIZE - TILE_GAP * (size - 1)) / size;

        puzzleGrid.getChildren().clear();
        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                Node cell = createCell(board.getTile(row, col), row, col, tileSize);
                puzzleGrid.add(cell, col, row); // GridPane.add(node, columnIndex, rowIndex)
            }
        }
    }

    private Node createCell(int value, int row, int col, double tileSize) {
        if (value == PuzzleBoard.EMPTY) {
            Region emptyCell = new Region();
            emptyCell.getStyleClass().add("tile-empty");
            emptyCell.setPrefSize(tileSize, tileSize);
            return emptyCell;
        }
        Button tile = new Button(String.valueOf(value));
        tile.getStyleClass().add("tile");
        tile.setPrefSize(tileSize, tileSize);
        tile.setOnAction(event -> handleTileClick(row, col));
        return tile;
    }
}
