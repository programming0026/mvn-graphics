package com.juniverse.graphics.dto;

import com.juniverse.graphics.enums.MouseButton;

/**
 * A mouse button changed state. {@code clicks} is 2 on a double click.
 *
 * @param displayId native identifier of the window
 * @param button mouse button
 * @param pressed whether it is pressed
 * @param clicks the clicks
 * @param x x coordinate, in pixels
 * @param y y coordinate, in pixels
 */
public record MouseButtonChangedDto(int displayId, MouseButton button, boolean pressed, int clicks,
        int x, int y) implements InputEvent {
}
