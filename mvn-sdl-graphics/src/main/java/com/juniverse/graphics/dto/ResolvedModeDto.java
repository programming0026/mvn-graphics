package com.juniverse.graphics.dto;

/**
 * The driver and the mode are valid.
 *
 * @param mode mode to apply
 */
public record ResolvedModeDto(GraphicsModeDto mode) implements ModeResolution {
}
