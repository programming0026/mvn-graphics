package com.juniverse.graphics.examples.dto;

/**
 * A line of the top ten.
 *
 * @param name   player name
 * @param points score
 */
public record ScoreEntryDto(String name, int points) {
}
