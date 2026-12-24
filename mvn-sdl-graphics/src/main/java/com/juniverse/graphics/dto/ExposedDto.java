package com.juniverse.graphics.dto;

/**
 * The window needs to be redrawn.
 *
 * @param displayId native identifier of the window
 */
public record ExposedDto(int displayId) implements InputEvent {
}
