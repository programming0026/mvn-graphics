package com.juniverse.graphics.dto;

/**
 * Screen aspect ratio (equivalent to {@code getaspectratio}).
 *
 * @param x x coordinate, in pixels
 * @param y y coordinate, in pixels
 */
public record AspectRatioDto(int x, int y) {

    /** Square ratio used by default (10000:10000, same as WinBGI). */
    public static final AspectRatioDto SQUARE = new AspectRatioDto(10_000, 10_000);

    /** Validates the components. */
    public AspectRatioDto {
        if (x <= 0 || y <= 0) {
            throw new IllegalArgumentException("Aspect ratio must be positive");
        }
    }
}
