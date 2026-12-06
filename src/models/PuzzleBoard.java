package models;

/**
 * The state of a sliding puzzle: a size x size grid of numbers.
 * The value 0 (EMPTY) is the empty position. Nothing here depends on JavaFX,
 * so the board can be tested on its own.
 */
public class PuzzleBoard {

    // The number assigne to the empty tile
    public static final int EMPTY = 0;

    private final int size;
    // The matrix for the grid tiles
    private final int[][] tiles;

    private int emptyRow;
    private int emptyCol;

    /** Creates a board in the solved configuration: 1, 2, 3 ... and the empty cell last. */
    // Create a normal board

    public PuzzleBoard(int size) {
        this.size = size;
        /*size 4 => tiles a matrix 4x4 */
        /*size 3 => tiles a matrix 3x3 */
        this.tiles = new int[size][size];
        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                tiles[row][col] = row * size + col + 1;
            }
        }
        emptyRow = size - 1;
        emptyCol = size - 1;
        tiles[emptyRow][emptyCol] = EMPTY;
    }

    /*Create a PuzzleBoard copy() that can only be used inside the PuzzleBoard class (private) */
    private PuzzleBoard(PuzzleBoard other) {
        this.size = other.size;
        this.tiles = new int[size][];
        for (int row = 0; row < size; row++) {
            this.tiles[row] = other.tiles[row].clone();
        }
        this.emptyRow = other.emptyRow;
        this.emptyCol = other.emptyCol;
    }

    /** Independent copy, used to remember the starting position for "Restart". */
    /*Creating a board with (board copy()) not with (new PuzzleBoard())*/
    public PuzzleBoard copy() {
        return new PuzzleBoard(this);
    }

    public int getSize() {
        return size;
    }

    public int getTile(int row, int col) {
        return tiles[row][col];
    }

    public int getEmptyRow() {
        return emptyRow;
    }

    public int getEmptyCol() {
        return emptyCol;
    }

    /** A tile can move only if it is inside the grid and directly next to the empty cell. */
    public boolean canMove(int row, int col) {
        /*Enter a valide position in the grid */
        boolean inside = row >= 0 && row < size && col >= 0 && col < size;
        if (!inside) {
            return false;
        }
        /*The distance between either a row or a column (one of them is 0 and the other is 1) */
        int distance = Math.abs(row - emptyRow) + Math.abs(col - emptyCol);
        return distance == 1;
    }

    /**
     * Slides the tile at (row, col) into the empty cell.
     *
     * return true if the move was legal and the board changed, false otherwise
     */
    public boolean move(int row, int col) {
        if (!canMove(row, col)) {
            return false;
        }
        /*Permutation between the empty tile and the tile we moved */
        tiles[emptyRow][emptyCol] = tiles[row][col];
        tiles[row][col] = EMPTY;
        emptyRow = row;
        emptyCol = col;
        return true;
    }

    /** True when the numbers are in order 1, 2, 3 ... with the empty cell in the last position. */
    public boolean isSolved() {
        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                /*Verification if it's last tile*/
                boolean lastCell = (row == size - 1 && col == size - 1);
                int expected = lastCell ? EMPTY : row * size + col + 1;
                if (tiles[row][col] != expected) {
                    return false;
                }
            }
        }
        return true;
    }
}
