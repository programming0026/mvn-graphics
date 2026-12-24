package com.juniverse.graphics.dto;

import com.juniverse.graphics.enums.ModeFailureReason;

/**
 * The driver or the mode are not valid.
 *
 * @param reason the reason
 */
public record FailedModeDto(ModeFailureReason reason) implements ModeResolution {
}
