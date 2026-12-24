package com.juniverse.graphics.api;

import com.juniverse.graphics.dto.TextSettingsDto;
import com.juniverse.graphics.enums.FontName;
import com.juniverse.graphics.enums.HorizontalAlignment;
import com.juniverse.graphics.enums.TextDirection;
import com.juniverse.graphics.enums.VerticalAlignment;
import com.juniverse.graphics.exception.FontLoadException;
import com.juniverse.graphics.text.ChrFontDecoder;
import com.juniverse.graphics.util.Constants;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;

/** Text and fonts of the {@link Bgi} facade. */
public class BgiText extends BgiStyles {

    /** Only the facade classes extend this one. */
    protected BgiText() {
    }

    /**
     * Same as the BGI function {@code outtext}.
     *
     * @param text text to draw
     */
    public static void outText(String text) {
        window().text().outText(text);
    }

    /**
     * Same as the BGI function {@code outtextxy}.
     *
     * @param x x coordinate, in pixels
     * @param y y coordinate, in pixels
     * @param text text to draw
     */
    public static void outTextXY(int x, int y, String text) {
        window().text().outTextXY(x, y, text);
    }

    /**
     * Same as the BGI function {@code settextstyle}.
     *
     * @param font font to use
     * @param direction direction to use
     * @param charSize character size
     */
    public static void setTextStyle(FontName font, TextDirection direction, int charSize) {
        window().text().setTextStyle(font, direction, charSize);
    }

    /**
     * {@code settextstyle} with a font code: 0..10 are the BGI fonts ({@link FontName#fromCode}) and
     * the codes returned by {@link #installUserFont} select an installed {@code .CHR} font.
     *
     * @throws IllegalArgumentException if the code is not a BGI font or an installed font
     * @param fontCode code of the font
     * @param direction direction to use
     * @param charSize character size
     */
    public static void setTextStyle(int fontCode, TextDirection direction, int charSize) {
        if (fontCode < FontName.USER.ordinal()) {
            setTextStyle(FontName.fromCode(fontCode), direction, charSize);
        } else if (windowManager().userFonts().hasUserFont(fontCode)) {
            window().text().setUserFontStyle(fontCode, direction, charSize);
        } else {
            throw new IllegalArgumentException(Constants.INVALID_FONT_MESSAGE + fontCode);
        }
    }

    /**
     * {@code installuserfont}: loads a Borland {@code .CHR} stroke font and returns its code, to be
     * used with {@link #setTextStyle(int, TextDirection, int)}. The first one is
     * {@code FontName.USER.ordinal()} (11, {@code LAST_SPEC_FONT}).
     *
     * @throws FontLoadException if the file cannot be read, is not a valid font or there are too many
     * @param path path of the file
     * @return its BGI code
     */
    public static int installUserFont(String path) {
        byte[] data;
        try {
            data = Files.readAllBytes(Path.of(path));
        } catch (IOException | InvalidPathException e) {
            throw new FontLoadException("Font file not found: " + path, e);
        }
        return windowManager().userFonts().installUserFont(new ChrFontDecoder().decode(data, path));
    }

    /**
     * Same as the BGI function {@code settextjustify}.
     *
     * @param horizontal horizontal justification
     * @param vertical vertical justification
     */
    public static void setTextJustify(HorizontalAlignment horizontal, VerticalAlignment vertical) {
        window().text().setTextJustify(horizontal, vertical);
    }

    /**
     * Same as the BGI function {@code setusercharsize}.
     *
     * @param multX horizontal multiplier
     * @param divX horizontal divisor
     * @param multY vertical multiplier
     * @param divY vertical divisor
     */
    public static void setUserCharSize(int multX, int divX, int multY, int divY) {
        window().text().setUserCharSize(multX, divX, multY, divY);
    }

    /**
     * Same as the BGI function {@code gettextsettings}.
     *
     * @return the text settings
     */
    public static TextSettingsDto getTextSettings() {
        return window().text().textSettings();
    }

    /**
     * Width of a text.
     *
     * @param text text to draw
     * @return the width in pixels
     */
    public static int textWidth(String text) {
        return window().text().textWidth(text);
    }

    /**
     * Height of a text.
     *
     * @param text text to draw
     * @return the height in pixels
     */
    public static int textHeight(String text) {
        return window().text().textHeight(text);
    }
}
