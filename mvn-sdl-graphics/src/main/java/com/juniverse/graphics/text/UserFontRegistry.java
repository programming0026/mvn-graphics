package com.juniverse.graphics.text;

/**
 * Registry of the fonts installed at run time ({@code installuserfont}).
 */
public interface UserFontRegistry {

    /**
     * Installs a font and returns its BGI code. The codes start at {@link FontName#USER}
     * ({@code LAST_SPEC_FONT}) and grow with each font.
     */
    int installUserFont(StrokeFont font);

    /** Whether the code belongs to an installed font. */
    boolean hasUserFont(int code);
}
