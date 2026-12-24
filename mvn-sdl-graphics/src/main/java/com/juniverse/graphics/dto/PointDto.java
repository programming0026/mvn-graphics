package com.juniverse.graphics.dto;

/**
 * Immutable point in integer screen coordinates.
 *
 * @param x horizontal coordinate (grows to the right)
 * @param y vertical coordinate (grows downward)
 */
public record PointDto(int x, int y) {

    /** Point that represents "no click" (equivalent to {@code NO_CLICK}). */
    public static final PointDto NONE = new PointDto(-1, -1);

    /** Returns a new, shifted point. */
    public PointDto translate(int dx, int dy) {
        return new PointDto(x + dx, y + dy);
    }
}
