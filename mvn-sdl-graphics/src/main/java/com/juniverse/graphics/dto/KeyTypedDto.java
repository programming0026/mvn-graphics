package com.juniverse.graphics.dto;

/**
 * Character or control code typed (Enter = 13, Esc = 27, ...).
 *
 * @param displayId native identifier of the window
 * @param code numeric code
 */
public record KeyTypedDto(int displayId, int code) implements InputEvent {
}
