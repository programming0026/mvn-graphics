package com.juniverse.graphics.text;

import com.juniverse.graphics.dto.FontSpecDto;

/**
 * Strategy to convert a text into a bitmap.
 * <p>
 * Allows replacing the font engine (AWT, custom bitmap fonts,
 * SDL_ttf, etc.) without modifying {@link TextDrawer}.
 */
public interface GlyphRasterizer {

    /**
     * Rasterizes the text horizontally with the given font.
     *
     * @param text text to draw
     * @param spec specification of the font
     * @return the pixels of the text
     */
    TextMask render(String text, FontSpecDto spec);

    /**
     * Advance width of the text, as {@code textwidth} reports it. By default, the width of the
     * rendered mask; stroke fonts report their metric width, which can differ from the pixels drawn.
     *
     * @param text text to draw
     * @param spec specification of the font
     * @return the width in pixels
     */
    default int textWidth(String text, FontSpecDto spec) {
        return render(text, spec).width();
    }

    /**
     * Height of the text, as {@code textheight} reports it (see {@link #textWidth}).
     *
     * @param text text to draw
     * @param spec specification of the font
     * @return the height in pixels
     */
    default int textHeight(String text, FontSpecDto spec) {
        return render(text, spec).height();
    }
}
