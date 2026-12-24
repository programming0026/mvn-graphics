package com.juniverse.graphics.examples.dto;

/**
 * Options of the Columns game (the {@code opc.dat} record of the original).
 *
 * @param level      difficulty, 1..5: number of rows of jewels the board starts with
 * @param speed      speed, 1..5: how fast the jewels fall
 * @param playerName name shown during the game and in the top ten
 */
public record GameOptionsDto(int level, int speed, String playerName) {
}
