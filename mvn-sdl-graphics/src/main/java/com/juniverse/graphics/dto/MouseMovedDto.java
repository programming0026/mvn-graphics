package com.juniverse.graphics.dto;

/**
 * The mouse moved inside the window.
 *
 * @param displayId native identifier of the window
 * @param x x coordinate, in pixels
 * @param y y coordinate, in pixels
 */
public record MouseMovedDto(int displayId, int x, int y) implements InputEvent {
}
