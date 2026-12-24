package com.juniverse.graphics.text;

import com.juniverse.graphics.dto.TextSettingsDto;
import com.juniverse.graphics.enums.FontName;
import com.juniverse.graphics.enums.HorizontalAlignment;
import com.juniverse.graphics.enums.TextDirection;
import com.juniverse.graphics.enums.VerticalAlignment;

/**
 * BGI text operations.
 */
public interface TextOperations {

    /**
     * Draws the text at the current position (and advances it if the horizontal justification is LEFT).
     *
     * @param text text to draw
     */
    void outText(String text);

    /**
     * Draws the text at the given position without modifying the current position.
     *
     * @param x x coordinate, in pixels
     * @param y y coordinate, in pixels
     * @param text text to draw
     */
    void outTextXY(int x, int y, String text);

    /**
     * Width in pixels the text would take with the current settings.
     *
     * @param text text to draw
     * @return the width in pixels
     */
    int textWidth(String text);

    /**
     * Height in pixels the text would take with the current settings.
     *
     * @param text text to draw
     * @return the height in pixels
     */
    int textHeight(String text);

    /**
     * Changes font, direction and size.
     *
     * @param font font to use
     * @param direction direction to use
     * @param charSize character size
     */
    void setTextStyle(FontName font, TextDirection direction, int charSize);

    /**
     * Selects an installed user font (code returned by {@code installuserfont}).
     *
     * @param fontCode code of the font
     * @param direction direction to use
     * @param charSize character size
     */
    void setUserFontStyle(int fontCode, TextDirection direction, int charSize);

    /**
     * Changes the justification.
     *
     * @param horizontal horizontal justification
     * @param vertical vertical justification
     */
    void setTextJustify(HorizontalAlignment horizontal, VerticalAlignment vertical);

    /**
     * Defines the user scale used with {@code USER_CHAR_SIZE}.
     *
     * @param multX horizontal multiplier
     * @param divX horizontal divisor
     * @param multY vertical multiplier
     * @param divY vertical divisor
     */
    void setUserCharSize(int multX, int divX, int multY, int divY);

    /**
     * Current text settings.
     *
     * @return the settings
     */
    TextSettingsDto textSettings();
}
