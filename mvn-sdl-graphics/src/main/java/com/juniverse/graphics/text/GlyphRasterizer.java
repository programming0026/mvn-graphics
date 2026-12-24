package com.juniverse.graphics.text;

import com.juniverse.graphics.dto.FontSpec;

/**
 * Strategy to convert a text into a bitmap.
 * <p>
 * Allows replacing the font engine (AWT, custom bitmap fonts,
 * SDL_ttf, etc.) without modifying {@link TextDrawer}.
 */
public interface GlyphRasterizer {

    /** Rasterizes the text horizontally with the given font. */
    TextMask render(String text, FontSpec spec);

    /**
     * Advance width of the text, as {@code textwidth} reports it. By default, the width of the
     * rendered mask; stroke fonts report their metric width, which can differ from the pixels drawn.
     */
    default int textWidth(String text, FontSpec spec) {
        return render(text, spec).width();
    }

    /** Height of the text, as {@code textheight} reports it (see {@link #textWidth}). */
    default int textHeight(String text, FontSpec spec) {
        return render(text, spec).height();
    }
}
