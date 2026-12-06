package app;

import controllers.PuzzleController;
import models.Difficulty;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

/**
 * Entry point of the JavaFX application and the only place that loads FXML files.
 * The controllers call showMenu() / showPuzzle() to change screen.
 *
 *   Stage (the window)  ->  Scene (one single scene)  ->  root = menu.fxml or puzzle.fxml
 */
public class Main extends Application {

    private static final String FXML_FOLDER = "/fxml/";
    private static final String STYLESHEET = "/css/style.css";
    private static final double WINDOW_WIDTH = 560;
    private static final double WINDOW_HEIGHT = 720;

    /** Called by JavaFX after launch(). primaryStage is the window it gives us. */
    @Override
    public void start(Stage primaryStage) throws IOException {
        primaryStage.setTitle("Sliding Puzzle");
        primaryStage.setMinWidth(520);
        primaryStage.setMinHeight(680);
        showMenu(primaryStage);
        primaryStage.show();
    }

    /** Displays the main menu in the given window. */
    public static void showMenu(Stage stage) throws IOException {
        Parent root = FXMLLoader.load(findResource(FXML_FOLDER + "menu.fxml"));
        display(stage, root);
    }

    /** Displays the puzzle screen and starts a new game. */
    public static void showPuzzle(Stage stage, Difficulty difficulty, String playerName) throws IOException {
        FXMLLoader loader = new FXMLLoader(findResource(FXML_FOLDER + "puzzle.fxml"));
        Parent root = loader.load();                         // builds the nodes + creates the controller
        PuzzleController controller = loader.getController(); // the object named in fx:controller
        controller.startGame(difficulty, playerName);
        display(stage, root);
    }

    /** Address of the CSS file, also used by dialogs (they have their own Scene). */
    public static String getStylesheetUrl() throws IOException {
        return findResource(STYLESHEET).toExternalForm();
    }

    /** First call creates the Scene; later calls only replace its root (the window keeps its size). */
    private static void display(Stage stage, Parent root) throws IOException {
        Scene scene = stage.getScene();
        if (scene == null) {
            scene = new Scene(root, WINDOW_WIDTH, WINDOW_HEIGHT);
            scene.getStylesheets().add(getStylesheetUrl());
            stage.setScene(scene);
        } else {
            scene.setRoot(root);
        }
    }

    /** getResource() returns null when the path is wrong: fail with a clear message instead. */
    private static URL findResource(String path) throws IOException {
        URL url = Main.class.getResource(path);
        if (url == null) {
            throw new IOException("Resource not found: " + path);
        }
        return url;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
