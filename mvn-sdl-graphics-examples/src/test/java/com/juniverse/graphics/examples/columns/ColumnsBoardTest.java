package com.juniverse.graphics.examples.columns;

import com.juniverse.graphics.examples.dto.BoardCellDto;
import com.juniverse.graphics.examples.dto.MatchesDto;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Tests of {@code ColumnsBoard}. */
public class ColumnsBoardTest {

    /** Bottom. */
    private static final int BOTTOM = ColumnsBoard.ROWS - 1;

    /** Board. */
    private final ColumnsBoard board = new ColumnsBoard(new Random(1));

    /** Settles a piece at the given column (top to bottom) by letting it fall to the bottom. */
    private void drop(int column, int... jewels) {
        assertTrue(board.spawn(jewels));
        while (board.pieceColumn() < column) {
            assertTrue(board.moveRight());
        }
        while (board.pieceColumn() > column) {
            assertTrue(board.moveLeft());
        }
        boolean falling = true;
        while (falling) {
            falling = board.moveDown();
        }
        board.lockPiece();
    }

    /** Verifies that initial rows fill only the bottom and form no runs. */
    @Test
    public void initialRowsFillOnlyTheBottomAndFormNoRuns() {
        for (int seed = 0; seed < 50; seed++) {
            ColumnsBoard filled = new ColumnsBoard(new Random(seed));
            filled.fillInitialRows(5);

            assertTrue(filled.findMatches().isEmpty());
            for (int column = 0; column < ColumnsBoard.COLUMNS; column++) {
                assertEquals(0, filled.jewelAt(ColumnsBoard.ROWS - 6, column));
                assertTrue(filled.jewelAt(BOTTOM, column) >= 1);
                assertTrue(filled.jewelAt(ColumnsBoard.ROWS - 5, column) <= ColumnsBoard.JEWEL_KINDS);
            }
        }
    }

    /** Verifies that piece starts at top middle and falls to the floor. */
    @Test
    public void pieceStartsAtTopMiddleAndFallsToTheFloor() {
        assertTrue(board.spawn(new int[]{1, 2, 3}));
        assertEquals(0, board.pieceRow());
        assertEquals(ColumnsBoard.SPAWN_COLUMN, board.pieceColumn());

        int moves = 0;
        while (board.moveDown()) {
            moves++;
        }

        assertEquals(ColumnsBoard.ROWS - ColumnsBoard.PIECE_SIZE, moves);
        board.lockPiece();
        assertEquals(1, board.jewelAt(ColumnsBoard.ROWS - 3, ColumnsBoard.SPAWN_COLUMN));
        assertEquals(3, board.jewelAt(BOTTOM, ColumnsBoard.SPAWN_COLUMN));
        assertFalse(board.hasPiece());
    }

    /** Verifies that rotation moves the top jewel to the bottom. */
    @Test
    public void rotationMovesTheTopJewelToTheBottom() {
        board.spawn(new int[]{1, 2, 3});

        board.rotate();

        assertEquals(2, board.pieceJewel(0));
        assertEquals(3, board.pieceJewel(1));
        assertEquals(1, board.pieceJewel(2));
    }

    /** Verifies that piece stops at the walls and at other jewels. */
    @Test
    public void pieceStopsAtTheWallsAndAtOtherJewels() {
        board.spawn(new int[]{1, 2, 3});
        for (int i = 0; i < ColumnsBoard.COLUMNS; i++) {
            board.moveLeft();
        }
        assertEquals(0, board.pieceColumn());
        assertFalse(board.moveLeft());

        board.lockPiece();
        board.spawn(new int[]{4, 4, 5});
        for (int i = 0; i < ColumnsBoard.COLUMNS; i++) {
            board.moveLeft();
        }
        assertEquals(1, board.pieceColumn());
        assertFalse(board.moveLeft());
    }

    /** Verifies that spawn fails when there is no room. */
    @Test
    public void spawnFailsWhenThereIsNoRoom() {
        for (int i = 0; i < 6; i++) {
            drop(ColumnsBoard.SPAWN_COLUMN, 1, 2, 3);
        }

        assertFalse(board.spawn(new int[]{1, 2, 3}));
    }

    /** Verifies that finds horizontal and vertical runs. */
    @Test
    public void findsHorizontalAndVerticalRuns() {
        drop(0, 1, 2, 3);
        drop(1, 4, 2, 5);
        drop(2, 6, 2, 1);

        MatchesDto matches = board.findMatches();

        assertEquals(3, matches.cells().size());
        assertEquals(3, matches.runCells());
        assertTrue(matches.cells().contains(new BoardCellDto(ColumnsBoard.ROWS - 2, 0)));
        assertTrue(matches.cells().contains(new BoardCellDto(ColumnsBoard.ROWS - 2, 2)));

        drop(5, 3, 3, 3);
        assertEquals(6, board.findMatches().cells().size());
    }

    /** Verifies that a long run is counted once. */
    @Test
    public void aLongRunIsCountedOnce() {
        for (int column = 0; column < 5; column++) {
            if (column % 2 == 0) {
                drop(column, 1, 2, 5);
            } else {
                drop(column, 2, 1, 5);
            }
        }

        MatchesDto matches = board.findMatches();

        assertEquals(5, matches.cells().size());
        assertEquals(5, matches.runCells());
    }

    /** Verifies that remove and collapse make jewels above fall. */
    @Test
    public void removeAndCollapseMakeJewelsAboveFall() {
        drop(0, 1, 2, 3);
        drop(1, 4, 5, 3);
        drop(2, 6, 1, 3);

        MatchesDto matches = board.findMatches();
        board.remove(matches.cells());
        board.collapse();

        assertEquals(3, matches.cells().size());
        assertEquals(2, board.jewelAt(BOTTOM, 0));
        assertEquals(1, board.jewelAt(ColumnsBoard.ROWS - 2, 0));
        assertEquals(0, board.jewelAt(ColumnsBoard.ROWS - 3, 0));
        assertTrue(board.findMatches().isEmpty());
    }
}
