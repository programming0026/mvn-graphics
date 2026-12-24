package com.juniverse.graphics.dto;

/**
 * The window changed size (for example, when maximized).
 *
 * @param displayId native identifier of the window
 */
public record ResizedDto(int displayId) implements InputEvent {
}
