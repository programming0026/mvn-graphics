package com.juniverse.graphics.dto;

/**
 * Scale factors defined with {@code setusercharsize}.
 * The width is multiplied by {@code multX/divX} and the height by {@code multY/divY}.
 *
 * @param multX horizontal multiplier
 * @param divX horizontal divisor
 * @param multY vertical multiplier
 * @param divY vertical divisor
 */
public record CharScaleDto(int multX, int divX, int multY, int divY) {

    /** Neutral scale. */
    public static final CharScaleDto IDENTITY = new CharScaleDto(1, 1, 1, 1);

    /** Validates the components. */
    public CharScaleDto {
        if (multX <= 0 || divX <= 0 || multY <= 0 || divY <= 0) {
            throw new IllegalArgumentException("Scale factors must be positive");
        }
    }

    /**
     * Horizontal scale factor.
     *
     * @return the factor
     */
    public double scaleX() {
        return (double) multX / divX;
    }

    /**
     * Vertical scale factor.
     *
     * @return the factor
     */
    public double scaleY() {
        return (double) multY / divY;
    }
}
