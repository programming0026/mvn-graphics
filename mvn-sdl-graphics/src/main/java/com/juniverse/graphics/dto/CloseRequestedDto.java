package com.juniverse.graphics.dto;

/**
 * The user asked to close the window.
 *
 * @param displayId native identifier of the window
 */
public record CloseRequestedDto(int displayId) implements InputEvent {
}
