package com.juniverse.graphics.examples.dto;

import java.util.List;

/**
 * Result of searching the board for runs of equal jewels.
 *
 * @param cells    cells to remove, without duplicates
 * @param runCells sum of the lengths of all the runs; a jewel shared by two runs
 *                 (a cross) counts twice, same as in the original scoring
 */
public record MatchesDto(List<BoardCellDto> cells, int runCells) {

    /**
     * Tells whether there are no matches.
     *
     * @return {@code true} if there are none
     */
    public boolean isEmpty() {
        return cells.isEmpty();
    }
}
