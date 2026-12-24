package com.juniverse.graphics.dto;

/**
 * Result of resolving the {@code initGraph} parameters: a valid graphics mode
 * or the reason why it could not be resolved.
 */
public sealed interface ModeResolution
        permits ResolvedModeDto,
        FailedModeDto {
}
