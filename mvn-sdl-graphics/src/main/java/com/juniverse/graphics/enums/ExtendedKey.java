package com.juniverse.graphics.enums;

/**
 * Extended BGI/conio keys.
 * <p>
 * When one of these keys is pressed, {@code getch()} first returns a
 * 0 and on the next call the key code, just as in DOS.
 */
public enum ExtendedKey {
    /** Home key. */
    HOME(71),
    /** Up key. */
    UP(72),
    /** Page up key. */
    PAGE_UP(73),
    /** Left key. */
    LEFT(75),
    /** Center key. */
    CENTER(76),
    /** Right key. */
    RIGHT(77),
    /** End key. */
    END(79),
    /** Down key. */
    DOWN(80),
    /** Page down key. */
    PAGE_DOWN(81),
    /** Insert key. */
    INSERT(82),
    /** Delete key. */
    DELETE(83),
    /** F 1 key. */
    F1(59),
    /** F 2 key. */
    F2(60),
    /** F 3 key. */
    F3(61),
    /** F 4 key. */
    F4(62),
    /** F 5 key. */
    F5(63),
    /** F 6 key. */
    F6(64),
    /** F 7 key. */
    F7(65),
    /** F 8 key. */
    F8(66),
    /** F 9 key. */
    F9(67);

    /** Code. */
    private final int code;

    /**
     * Creates a new {@code ExtendedKey}.
     *
     * @param code numeric code
     */
    ExtendedKey(int code) {
        this.code = code;
    }

    /**
     * Code returned by {@code getch()} after the 0.
     *
     * @return the code
     */
    public int code() {
        return code;
    }
}
