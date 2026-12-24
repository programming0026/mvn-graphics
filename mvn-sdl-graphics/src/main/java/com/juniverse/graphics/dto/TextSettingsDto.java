package com.juniverse.graphics.dto;

import com.juniverse.graphics.enums.FontName;
import com.juniverse.graphics.enums.HorizontalAlignment;
import com.juniverse.graphics.enums.TextDirection;
import com.juniverse.graphics.enums.VerticalAlignment;

/**
 * Current text settings (equivalent to {@code textsettingstype}).
 *
 * @param font       font ({@link FontName#USER} for an installed user font)
 * @param direction  direction
 * @param charSize   size factor (1..10) or {@link #USER_CHAR_SIZE}
 * @param horizontal horizontal justification
 * @param vertical   vertical justification
 * @param userFont   BGI code of the installed font when {@code font} is {@link FontName#USER}, else 0
 */
public record TextSettingsDto(FontName font, TextDirection direction, int charSize,
                           HorizontalAlignment horizontal, VerticalAlignment vertical, int userFont) {

    /** Size defined by the user with {@code setusercharsize}. */
    public static final int USER_CHAR_SIZE = 0;

    /** Maximum allowed size. */
    public static final int MAX_CHAR_SIZE = 10;

    /** BGI default settings. */
    public static final TextSettingsDto DEFAULT = new TextSettingsDto(FontName.DEFAULT, TextDirection.HORIZONTAL, 1,
            HorizontalAlignment.LEFT, VerticalAlignment.TOP);

    /** Validates the components. */
    public TextSettingsDto {
        if (font == null || direction == null || horizontal == null || vertical == null) {
            throw new IllegalArgumentException("Text settings must not contain null values");
        }
        charSize = Math.max(USER_CHAR_SIZE, Math.min(MAX_CHAR_SIZE, charSize));
    }

    /** Settings with a built-in font. */
    public TextSettingsDto(FontName font, TextDirection direction, int charSize,
                        HorizontalAlignment horizontal, VerticalAlignment vertical) {
        this(font, direction, charSize, horizontal, vertical, 0);
    }

    /**
     * Copies the settings with another style.
     *
     * @param newFont the new font
     * @param newDirection the new direction
     * @param newCharSize the new char size
     * @return the new settings
     */
    public TextSettingsDto withStyle(FontName newFont, TextDirection newDirection, int newCharSize) {
        return new TextSettingsDto(newFont, newDirection, newCharSize, horizontal, vertical, 0);
    }

    /** Selects an installed user font by its BGI code. */
    public TextSettingsDto withUserFont(int fontCode, TextDirection newDirection, int newCharSize) {
        return new TextSettingsDto(FontName.USER, newDirection, newCharSize, horizontal, vertical, fontCode);
    }

    /**
     * Copies the settings with another justification.
     *
     * @param newHorizontal the new horizontal
     * @param newVertical the new vertical
     * @return the new settings
     */
    public TextSettingsDto withJustification(HorizontalAlignment newHorizontal, VerticalAlignment newVertical) {
        return new TextSettingsDto(font, direction, charSize, newHorizontal, newVertical, userFont);
    }
}
