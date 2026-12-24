package com.juniverse.graphics.examples.dto;

import java.util.List;

/**
 * Result of searching the board for runs of equal jewels.
 *
 * @param cells    cells to remove, without duplicates
 * @param runCells sum of the lengths of all the runs; a jewel shared by two runs
 *                 (a cross) counts twice, same as in the original scoring
 */
public record Matches(List<BoardCell> cells, int runCells) {

    public boolean isEmpty() {
        return cells.isEmpty();
    }
}
