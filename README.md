# Sliding Puzzle (JavaFX)

3×3 and 4×4 sliding puzzle with FXML screens, CSS styling, a move counter, a timer,
and a score file (`scores/scores.txt`) written with `FileOutputStream` and read with `FileInputStream`.

## Run it

Requirements: JDK 21 or newer, Maven, and in VS Code the *Extension Pack for Java*.

- **Terminal (any OS):** `mvn javafx:run`  (run it in this folder)
- **VS Code:** open this folder, wait for the Java project to load, open `src/app/Launcher.java`
  and click **Run** above `main`.
  (`Launcher` exists only because a class that extends `Application` cannot be started directly from the Run button.)
- If VS Code does not see the source folders: Command Palette -> *Java: Clean Java Language Server Workspace*,
  or right-click `pom.xml` -> *Reload project*.

The score file is created in `scores/` inside the project folder after the first win.

## Structure

```text
SlidingPuzzle/
├── pom.xml                          tells Maven: sources in src/, resources in resources/
├── src/
│   ├── app/
│   │   ├── Main.java                JavaFX entry point + screen switching (the only FXML loader)
│   │   └── Launcher.java            Run-button helper for VS Code
│   ├── controllers/
│   │   ├── MenuController.java      name, difficulty, start/exit, "Top scores" table
│   │   └── PuzzleController.java    tiles, timer, victory, saving the score
│   ├── models/
│   │   ├── Difficulty.java          EASY = 3×3, HARD = 4×4
│   │   ├── PuzzleBoard.java         the grid and the legal moves (no JavaFX)
│   │   └── ScoreEntry.java          one finished game <-> one line of the file
│   └── services/
│       ├── PuzzleGenerator.java     random but always solvable puzzles
│       ├── GameManager.java         moves, elapsed seconds, win state of one game
│       └── ScoreService.java        ALL file access (FileOutputStream / FileInputStream)
└── resources/
    ├── fxml/menu.fxml, puzzle.fxml  open them with Scene Builder
    └── css/style.css
```

Folder name = package name: `src/models/PuzzleBoard.java` starts with `package models;`.
Resources are found from the classpath root: `getResource("/fxml/menu.fxml")`.

## How it works

```text
menu.fxml --MenuController--> Main.showPuzzle() --> puzzle.fxml --PuzzleController
                                                                      |  click on a tile
                                                                      v
                                                    GameManager.tryMove() -> PuzzleBoard.move()
                                                                      |  puzzle solved
                                                                      v
                                              ScoreService.saveScore() -> scores/scores.txt
```

- **FXML <-> controller:** `fx:controller` names the class, `fx:id` fills the `@FXML` field with the same name,
  `onAction="#handleStart"` calls `handleStart()`, and `initialize()` runs once everything is injected.
- **Dynamic grid:** the number of tiles depends on the difficulty, so `PuzzleController.refreshBoard()` creates the
  buttons in Java and adds them to the `GridPane`.
- **Timer:** a JavaFX `Timeline` fires every second and calls `GameManager.tick()`.
- **Always solvable:** the generator starts from the solved board and applies only legal moves (never undoing the previous one). 
Every legal move can be reversed, so the puzzle can always be solved.

## Score file

`scores/scores.txt` is plain text, one game per line, and you can open or edit it by hand:

```text
# date;player;difficulty;moves;seconds
2026-12-02 22:50;Abdou;EASY;42;75
```

- `ScoreService.saveScore()` opens the file with `new FileOutputStream(file, true)` (the `true` means *append*, so old scores are kept) and writes the header once, then one line per win.
- `ScoreService.loadScores()` reads the whole file with `FileInputStream.readAllBytes()`, splits it into lines and
  turns each one into a `ScoreEntry`. Empty, comment (`#`) and damaged lines are ignored.
- Ranking: fewest moves first, then fastest time, separately for 3×3 and 4×4.
