package models;

/**
 * The available puzzle sizes. Each constant knows its grid size and the text
 * shown in the menu. The constant's name() (EASY / HARD) is what we write in
 * the score file.
 */
public enum Difficulty {

    EASY("3 × 3  ·  Easy", 3),
    HARD("4 × 4  ·  Hard", 4);

    private final String label;
    private final int size;

    Difficulty(String label, int size) {
        this.label = label;
        this.size = size;
    }

    /** Number of rows and columns of the grid. */
    public int getSize() {
        return size;
    }

    /** Short text such as "3 × 3". */
    public String getGridText() {
        return size + " × " + size;
    }

    @Override
    public String toString() {
        return label;
    }
}
