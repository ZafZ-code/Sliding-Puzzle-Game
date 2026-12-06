package models;


import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * One finished game. A record is a short way to write a class that only holds data.
 * It converts itself to and from one line of the score file:
 *
 */
public record ScoreEntry(String date, String player, Difficulty difficulty, int moves, int seconds) {

    private static final String SEPARATOR = ";";
    private static final String DEFAULT_PLAYER = "Player";
    private static final int MAX_NAME_LENGTH = 15;
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    /** Compact constructor: runs before the fields are set, so the name is always clean. */
    public ScoreEntry {
        player = cleanName(player);
    }

    /** Creates an entry stamped with the current date and time. */
    public static ScoreEntry createNow(String player, Difficulty difficulty, int moves, int seconds) {
        return new ScoreEntry(LocalDateTime.now().format(DATE_FORMAT), player, difficulty, moves, seconds);
    }

    /** The line written in the score file (without line break). */
    public String toLine() {
        return String.join(SEPARATOR, date, player, difficulty.name(),
                String.valueOf(moves), String.valueOf(seconds));
    }

    /**
     * Reads one line of the score file.
     *
     * return the entry, or null if the line is empty, a comment (#) or damaged
     */
    public static ScoreEntry fromLine(String line) {
        if (line == null) {
            return null;
        }
        String trimmed = line.trim();
        if (trimmed.isEmpty() || trimmed.startsWith("#")) {
            return null;
        }
        String[] parts = trimmed.split(SEPARATOR);
        if (parts.length != 5) {
            return null;
        }
        try {
            return new ScoreEntry(parts[0], parts[1], Difficulty.valueOf(parts[2]),
                    Integer.parseInt(parts[3]), Integer.parseInt(parts[4]));
        } catch (IllegalArgumentException e) { // also covers NumberFormatException
            return null;
        }
    }

    /** Elapsed time as mm:ss. */
    public String timeText() {
        return formatTime(seconds);
    }

    /** Converts a number of seconds to mm:ss (75 becomes "01:15"). */
    public static String formatTime(int totalSeconds) {
        return String.format("%02d:%02d", totalSeconds / 60, totalSeconds % 60);
    }

    /** Removes the separator and line breaks, limits the length, and gives a default name if empty. */
    public static String cleanName(String name) {
        if (name == null) {
            return DEFAULT_PLAYER;
        }
        String cleaned = name.replaceAll("[;\\r\\n]", " ").trim();
        if (cleaned.isEmpty()) {
            return DEFAULT_PLAYER;
        }
        return cleaned.length() > MAX_NAME_LENGTH ? cleaned.substring(0, MAX_NAME_LENGTH) : cleaned;
    }
}
