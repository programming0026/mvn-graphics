package com.juniverse.graphics.examples.dto;

/**
 * Position of a cell in the Columns board.
 *
 * @param row    row, 0 is the top one
 * @param column column, 0 is the leftmost one
 */
public record BoardCellDto(int row, int column) {
}
