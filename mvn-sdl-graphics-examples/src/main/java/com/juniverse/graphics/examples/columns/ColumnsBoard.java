package com.juniverse.graphics.examples.columns;

import com.juniverse.graphics.examples.dto.BoardCellDto;
import com.juniverse.graphics.examples.dto.MatchesDto;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * Rules of Columns, without any drawing: a 20x10 board of jewels (1..6, 0 is empty) and
 * the falling piece, a column of three jewels.
 * <p>
 * Replaces the {@code tablero} matrix and the {@code validar}, {@code bajarpieza},
 * {@code busqueda}, {@code busquedah} and {@code recorrer*} functions of the original. The
 * falling piece is kept apart from the board until {@link #lockPiece()}, so
 * the board only holds settled jewels.
 */
public final class ColumnsBoard {

    /** Rows. */
    public static final int ROWS = 20;
    /** Columns. */
    public static final int COLUMNS = 10;
    /** Piece size. */
    public static final int PIECE_SIZE = 3;
    /** Spawn column. */
    public static final int SPAWN_COLUMN = 5;
    /** Number of kinds of jewels; kinds are numbered from 1. */
    public static final int JEWEL_KINDS = 6;
    /** Min run. */
    public static final int MIN_RUN = 3;

    /** Jewel kind of each cell; 0 is empty. */
    private final int[][] cells = new int[ROWS][COLUMNS];
    /** Jewels of the falling piece, from top to bottom. */
    private final int[] piece = new int[PIECE_SIZE];
    /** Random. */
    private final Random random;
    /** Piece active. */
    private boolean pieceActive;
    /** Piece row. */
    private int pieceRow;
    /** Piece column. */
    private int pieceColumn;

    /**
     * Creates a new {@code ColumnsBoard}.
     *
     * @param random the random
     */
    public ColumnsBoard(Random random) {
        this.random = random;
    }

    /**
     * Returns a random jewel kind, 1..{@link #JEWEL_KINDS}.
     *
     * @return the jewel kind
     */
    public int randomJewel() {
        return random.nextInt(JEWEL_KINDS) + 1;
    }

    /**
     * Returns a piece with three random jewels, from top to bottom.
     *
     * @return the jewels from top to bottom
     */
    public int[] randomPiece() {
        int[] jewels = new int[PIECE_SIZE];
        for (int i = 0; i < PIECE_SIZE; i++) {
            jewels[i] = randomJewel();
        }
        return jewels;
    }

    /**
     * Fills the bottom {@code rows} rows with random jewels that do not form any run, so
     * that the game does not start with points already scored.
     *
     * @param rows rows to use
     */
    public void fillInitialRows(int rows) {
        for (int row = ROWS - 1; row >= ROWS - rows; row--) {
            for (int column = 0; column < COLUMNS; column++) {
                int jewel;
                do {
                    jewel = randomJewel();
                } while (formsRun(row, column, jewel));
                cells[row][column] = jewel;
            }
        }
    }

    /**
     * Whether placing {@code jewel} would complete a run with the already filled neighbors.
     *
     * @param row row index
     * @param column column index
     * @param jewel jewel kind
     * @return {@code true} if it would
     */
    private boolean formsRun(int row, int column, int jewel) {
        boolean horizontal = column >= 2 && cells[row][column - 1] == jewel && cells[row][column - 2] == jewel;
        boolean vertical = row <= ROWS - 3 && cells[row + 1][column] == jewel && cells[row + 2][column] == jewel;
        return horizontal || vertical;
    }

    /**
     * Puts a new piece at the top, in the middle column.
     *
     * @return {@code false} if there is no room: the game is over
     * @param jewels jewels from top to bottom
     */
    public boolean spawn(int[] jewels) {
        for (int i = 0; i < PIECE_SIZE; i++) {
            if (cells[i][SPAWN_COLUMN] != 0) {
                return false;
            }
        }
        System.arraycopy(jewels, 0, piece, 0, PIECE_SIZE);
        pieceRow = 0;
        pieceColumn = SPAWN_COLUMN;
        pieceActive = true;
        return true;
    }

    /**
     * Has piece.
     *
     * @return whether there is a falling piece
     */
    public boolean hasPiece() {
        return pieceActive;
    }

    /**
     * Piece row.
     *
     * @return the piece row
     */
    public int pieceRow() {
        return pieceRow;
    }

    /**
     * Piece column.
     *
     * @return the piece column
     */
    public int pieceColumn() {
        return pieceColumn;
    }

    /**
     * Jewel of the piece at position {@code index} (0 is the top one).
     *
     * @param index position, starting at 0
     * @return the piece jewel
     */
    public int pieceJewel(int index) {
        return piece[index];
    }

    /**
     * Jewel kind at the cell, or 0 if it is empty.
     *
     * @param row row index
     * @param column column index
     * @return the jewel kind
     */
    public int jewelAt(int row, int column) {
        return cells[row][column];
    }

    /**
     * Moves the piece one column to the left.
     *
     * @return {@code true} if it moved
     */
    public boolean moveLeft() {
        return shift(-1);
    }

    /**
     * Moves the piece one column to the right.
     *
     * @return {@code true} if it moved
     */
    public boolean moveRight() {
        return shift(1);
    }

    /**
     * Moves the piece sideways if the three cells next to it are free.
     *
     * @param direction direction to use
     * @return {@code true} if it moved
     */
    private boolean shift(int direction) {
        int target = pieceColumn + direction;
        if (!pieceActive || target < 0 || target >= COLUMNS) {
            return false;
        }
        for (int i = 0; i < PIECE_SIZE; i++) {
            if (cells[pieceRow + i][target] != 0) {
                return false;
            }
        }
        pieceColumn = target;
        return true;
    }

    /** Cycles the jewels of the piece: the top one goes to the bottom. */
    public void rotate() {
        if (!pieceActive) {
            return;
        }
        int top = piece[0];
        piece[0] = piece[1];
        piece[1] = piece[2];
        piece[2] = top;
    }

    /**
     * Moves the piece one row down.
     *
     * @return {@code false} if it is resting on the floor or on a jewel
     */
    public boolean moveDown() {
        int below = pieceRow + PIECE_SIZE;
        if (!pieceActive || below >= ROWS || cells[below][pieceColumn] != 0) {
            return false;
        }
        pieceRow++;
        return true;
    }

    /** Settles the piece on the board. */
    public void lockPiece() {
        if (!pieceActive) {
            return;
        }
        for (int i = 0; i < PIECE_SIZE; i++) {
            cells[pieceRow + i][pieceColumn] = piece[i];
        }
        pieceActive = false;
    }

    /**
     * Finds every horizontal and vertical run of {@link #MIN_RUN} or more equal jewels.
     *
     * @return the matched cells
     */
    public MatchesDto findMatches() {
        Set<BoardCellDto> found = new LinkedHashSet<>();
        int runCells = 0;
        for (int row = 0; row < ROWS; row++) {
            runCells += collectRuns(found, row, 0, 0, 1, COLUMNS);
        }
        for (int column = 0; column < COLUMNS; column++) {
            runCells += collectRuns(found, 0, column, 1, 0, ROWS);
        }
        return new MatchesDto(new ArrayList<>(found), runCells);
    }

    /**
     * Walks a line of {@code length} cells and adds to {@code found} the cells of its runs.
     *
     * @return the sum of the lengths of the runs found
     * @param found set that collects the matches
     * @param row row index
     * @param column column index
     * @param rowStep row increment of the walk
     * @param columnStep column increment of the walk
     * @param length number of cells to walk
     */
    private int collectRuns(Set<BoardCellDto> found, int row, int column, int rowStep, int columnStep, int length) {
        int total = 0;
        int start = 0;
        while (start < length) {
            int jewel = cells[row + start * rowStep][column + start * columnStep];
            int end = start + 1;
            while (end < length && jewel != 0
                    && cells[row + end * rowStep][column + end * columnStep] == jewel) {
                end++;
            }
            if (jewel != 0 && end - start >= MIN_RUN) {
                for (int i = start; i < end; i++) {
                    found.add(new BoardCellDto(row + i * rowStep, column + i * columnStep));
                }
                total += end - start;
            }
            start = end;
        }
        return total;
    }

    /**
     * Empties the given cells.
     *
     * @param toRemove cells to empty
     */
    public void remove(List<BoardCellDto> toRemove) {
        for (BoardCellDto cell : toRemove) {
            cells[cell.row()][cell.column()] = 0;
        }
    }

    /** Makes the jewels above the gaps fall until they rest on something. */
    public void collapse() {
        for (int column = 0; column < COLUMNS; column++) {
            int target = ROWS - 1;
            for (int row = ROWS - 1; row >= 0; row--) {
                int jewel = cells[row][column];
                if (jewel != 0) {
                    cells[row][column] = 0;
                    cells[target][column] = jewel;
                    target--;
                }
            }
        }
    }
}
