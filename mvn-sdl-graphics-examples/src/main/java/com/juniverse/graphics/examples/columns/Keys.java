package com.juniverse.graphics.examples.columns;

import com.juniverse.graphics.enums.ExtendedKey;

import static com.juniverse.graphics.api.Bgi.getch;

/**
 * Keyboard codes of Columns. {@code getch()} returns 0 followed by a second code for the
 * extended keys (arrows, Page Down...), as in DOS; {@link #read()} joins both into one number.
 * The scan codes are those of {@link ExtendedKey}.
 */
public final class Keys {

    /** Key code of Backspace. */
    public static final int BACKSPACE = 8;
    /** Key code of Enter. */
    public static final int ENTER = 13;
    /** Key code of Escape. */
    public static final int ESC = 27;

    /** Offset added to the code of an extended key so that it does not clash with a character. */
    public static final int EXTENDED = 256;
    /** Up. */
    public static final int UP = EXTENDED + 72;
    /** Left. */
    public static final int LEFT = EXTENDED + 75;
    /** Right. */
    public static final int RIGHT = EXTENDED + 77;
    /** Down. */
    public static final int DOWN = EXTENDED + 80;
    /** Page down. */
    public static final int PAGE_DOWN = EXTENDED + 81;

    /** Utility class: it is not instantiated. */
    private Keys() {
    }

    /**
     * Waits for a key and returns its code; extended keys are returned as {@link #EXTENDED} + scan code.
     *
     * @return its code, offset for extended keys
     */
    public static int read() {
        int key = getch();
        return key == 0 ? EXTENDED + getch() : key;
    }
}
