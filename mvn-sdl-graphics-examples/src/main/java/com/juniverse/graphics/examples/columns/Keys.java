package com.juniverse.graphics.examples.columns;

import static com.juniverse.graphics.api.Bgi.getch;

/**
 * Keyboard codes of Columns. {@code getch()} returns 0 followed by a second code for the
 * extended keys (arrows, Page Down...), as in DOS; {@link #read()} joins both into one number.
 * The scan codes are those of {@link com.juniverse.graphics.input.ExtendedKey}.
 */
public final class Keys {

    public static final int BACKSPACE = 8;
    public static final int ENTER = 13;
    public static final int ESC = 27;

    /** Offset added to the code of an extended key so that it does not clash with a character. */
    public static final int EXTENDED = 256;
    public static final int UP = EXTENDED + 72;
    public static final int LEFT = EXTENDED + 75;
    public static final int RIGHT = EXTENDED + 77;
    public static final int DOWN = EXTENDED + 80;
    public static final int PAGE_DOWN = EXTENDED + 81;

    private Keys() {
    }

    /** Waits for a key and returns its code; extended keys are returned as {@link #EXTENDED} + scan code. */
    public static int read() {
        int key = getch();
        return key == 0 ? EXTENDED + getch() : key;
    }
}
