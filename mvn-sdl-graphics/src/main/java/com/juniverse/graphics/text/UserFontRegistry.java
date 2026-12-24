package com.juniverse.graphics.text;

import com.juniverse.graphics.enums.FontName;

/**
 * Registry of the fonts installed at run time ({@code installuserfont}).
 */
public interface UserFontRegistry {

    /**
     * Installs a font and returns its BGI code. The codes start at {@link FontName#USER}
     * ({@code LAST_SPEC_FONT}) and grow with each font.
     *
     * @param font font to use
     * @return its BGI code
     */
    int installUserFont(StrokeFont font);

    /**
     * Whether the code belongs to an installed font.
     *
     * @param code numeric code
     * @return {@code true} if it does
     */
    boolean hasUserFont(int code);
}
