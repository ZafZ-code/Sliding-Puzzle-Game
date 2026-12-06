package services;

import models.Difficulty;
import models.ScoreEntry;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Everything that touches the file system lives here.
 *
 * - saveScore()  appends one line to scores/scores.txt with a FileOutputStream.
 * - loadScores() reads the whole file with a FileInputStream.
 *
 * The folder is relative to the directory where the program is started
 * (the project folder when you use VS Code or "mvn javafx:run").
 */
public class ScoreService {

    private static final String HEADER = "# date;player;difficulty;moves;seconds";
    private static final String LINE_BREAK = System.lineSeparator();

    private final File scoreFile;

    /** Uses the default file: scores/scores.txt */
    public ScoreService() {
        this(new File("scores", "scores.txt"));
    }

    /** Lets tests use another file. */
    public ScoreService(File scoreFile) {
        this.scoreFile = scoreFile;
    }

    public File getScoreFile() {
        return scoreFile;
    }

    /** Adds one score at the end of the file. Creates the folder and the file the first time. */
    public void saveScore(ScoreEntry entry) throws IOException {
        File folder = scoreFile.getParentFile();
        if (folder != null && !folder.exists() && !folder.mkdirs()) {
            throw new IOException("Cannot create folder " + folder.getPath());
        }

        boolean isNewFile = !scoreFile.exists();

        // 'true' = append mode: existing scores are kept, the new line goes at the end.
        try (FileOutputStream out = new FileOutputStream(scoreFile, true)) {
            if (isNewFile) {
                out.write((HEADER + LINE_BREAK).getBytes(StandardCharsets.UTF_8));
            }
            out.write((entry.toLine() + LINE_BREAK).getBytes(StandardCharsets.UTF_8));
        }
    }

    /** Reads every valid line of the file. Returns an empty list if the file does not exist yet. */
    public List<ScoreEntry> loadScores() throws IOException {
        List<ScoreEntry> scores = new ArrayList<>();
        if (!scoreFile.exists()) {
            return scores;
        }

        String content;
        /* Try with resources */
        try (FileInputStream in = new FileInputStream(scoreFile)) {
            content = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }

        for (String line : content.split("\\R")) {
            ScoreEntry entry = ScoreEntry.fromLine(line); // null for header, blank or damaged lines
            if (entry != null) {
                scores.add(entry);
            }
        }
        return scores;
    }

    /** Best scores of one difficulty: fewest moves first, then fastest time. */
    public List<ScoreEntry> getTopScores(Difficulty difficulty, int limit) throws IOException {
        return loadScores().stream()
                .filter(entry -> entry.difficulty() == difficulty)
                .sorted(Comparator.comparingInt(ScoreEntry::moves).thenComparingInt(ScoreEntry::seconds))
                .limit(limit)
                .toList();
    }

    /** The single best score of a difficulty, or null if nobody has played it yet. */
    public ScoreEntry getBestScore(Difficulty difficulty) throws IOException {
        List<ScoreEntry> top = getTopScores(difficulty, 1);
        return top.isEmpty() ? null : top.get(0);
    }
}
