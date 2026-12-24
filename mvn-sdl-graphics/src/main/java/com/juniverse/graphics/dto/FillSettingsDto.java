package com.juniverse.graphics.dto;

import com.juniverse.graphics.enums.BgiColor;
import com.juniverse.graphics.enums.FillPattern;

/**
 * Current fill settings (equivalent to {@code fillsettingstype}).
 *
 * @param pattern fill pattern
 * @param color   fill color code
 */
public record FillSettingsDto(FillPattern pattern, int color) {

    /** Default fill: solid white. */
    public static final FillSettingsDto DEFAULT = new FillSettingsDto(FillPattern.SOLID, BgiColor.WHITE.code());

    /** Validates the components. */
    public FillSettingsDto {
        if (pattern == null) {
            throw new IllegalArgumentException("Fill pattern must not be null");
        }
    }
}
