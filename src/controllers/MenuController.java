package controllers;

import app.Main;
import models.Difficulty;
import models.ScoreEntry;
import services.ScoreService;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Controller of menu.fxml: player name, difficulty choice, start/exit buttons
 * and the "Top scores" table read from the score file.
 *
 * How FXML and this class are linked:
 *   fx:controller="...MenuController"  -> FXMLLoader creates this object
 *   fx:id="playerNameField"            -> injected into the @FXML field with the same name
 *   onAction="#handleStart"            -> calls handleStart() when the button is clicked
 */
public class MenuController {

    private static final int TOP_SCORES_SHOWN = 5;

    @FXML private TextField playerNameField;
    @FXML private ToggleGroup difficultyGroup;
    @FXML private ToggleButton hardToggle;
    @FXML private TableView<ScoreEntry> scoreTable;
    @FXML private TableColumn<ScoreEntry, String> playerColumn;
    @FXML private TableColumn<ScoreEntry, String> movesColumn;
    @FXML private TableColumn<ScoreEntry, String> timeColumn;
    @FXML private TableColumn<ScoreEntry, String> dateColumn;
    @FXML private Label statusLabel;

    private final ScoreService scoreService = new ScoreService();

    /** Called automatically by FXMLLoader once all @FXML fields are injected. */
    @FXML
    private void initialize() {
        // Tell each column which value of a ScoreEntry it displays.
        playerColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().player()));
        movesColumn.setCellValueFactory(cell -> new SimpleStringProperty(String.valueOf(cell.getValue().moves())));
        timeColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().timeText()));
        dateColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().date()));

        // Columns share the table width (the factor leaves room for the scroll bar).
        playerColumn.prefWidthProperty().bind(scoreTable.widthProperty().multiply(0.30));
        movesColumn.prefWidthProperty().bind(scoreTable.widthProperty().multiply(0.17));
        timeColumn.prefWidthProperty().bind(scoreTable.widthProperty().multiply(0.17));
        dateColumn.prefWidthProperty().bind(scoreTable.widthProperty().multiply(0.31));
        scoreTable.setPlaceholder(new Label("No scores yet. Win a game!"));

        // One difficulty must always stay selected; changing it refreshes the table.
        difficultyGroup.selectedToggleProperty().addListener((observable, oldToggle, newToggle) -> {
            if (newToggle == null) {
                oldToggle.setSelected(true);
            } else {
                refreshScoreTable();
            }
        });

        refreshScoreTable();
    }

    @FXML
    private void handleStart() {
        try {
            Main.showPuzzle(getStage(), getSelectedDifficulty(), playerNameField.getText());
        } catch (IOException e) {
            statusLabel.setText("Could not open the game screen: " + e.getMessage());
        }
    }

    @FXML
    private void handleExit() {
        Platform.exit();
    }

    private Difficulty getSelectedDifficulty() {
        return hardToggle.isSelected() ? Difficulty.HARD : Difficulty.EASY;
    }

    private Stage getStage() {
        return (Stage) playerNameField.getScene().getWindow();
    }

    /** Reads the score file and shows the best scores of the selected difficulty. */
    private void refreshScoreTable() {
        try {
            scoreTable.setItems(FXCollections.observableArrayList(
                    scoreService.getTopScores(getSelectedDifficulty(), TOP_SCORES_SHOWN)));
            statusLabel.setText("Scores file: " + scoreService.getScoreFile().getPath());
        } catch (IOException e) {
            scoreTable.getItems().clear();
            statusLabel.setText("Could not read the scores file: " + e.getMessage());
        }
    }
}
