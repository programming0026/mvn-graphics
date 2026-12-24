package com.juniverse.graphics.dto;

/**
 * Platform-independent input events.
 * <p>
 * The platform layer (SDL) translates its native events to these types, so
 * that the rest of the library never depends on SDL directly.
 * {@code displayId} identifies the native window that originated the event.
 */
public sealed interface InputEvent
        permits KeyTypedDto,
        ExtendedKeyPressedDto,
        MouseMovedDto,
        MouseButtonChangedDto,
        CloseRequestedDto,
        ResizedDto,
        ExposedDto,
        QuitRequestedDto {
}
