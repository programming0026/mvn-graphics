package com.juniverse.graphics.dto;

import com.juniverse.graphics.enums.ExtendedKey;

/**
 * Extended key pressed (arrows, F1..F9, Home, ...).
 *
 * @param displayId native identifier of the window
 * @param key key code
 */
public record ExtendedKeyPressedDto(int displayId, ExtendedKey key) implements InputEvent {
}
