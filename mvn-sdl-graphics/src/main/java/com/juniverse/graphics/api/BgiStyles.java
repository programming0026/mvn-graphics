package com.juniverse.graphics.api;

import com.juniverse.graphics.color.ColorCode;
import com.juniverse.graphics.color.Palette;
import com.juniverse.graphics.dto.FillSettingsDto;
import com.juniverse.graphics.dto.LineSettingsDto;
import com.juniverse.graphics.dto.PointDto;
import com.juniverse.graphics.dto.ViewportDto;
import com.juniverse.graphics.enums.BgiColor;
import com.juniverse.graphics.enums.FillPattern;
import com.juniverse.graphics.enums.GraphicsError;
import com.juniverse.graphics.enums.LineStyle;
import com.juniverse.graphics.enums.RasterOperation;
import com.juniverse.graphics.style.PatternMask;

/** Colors, styles, viewport and palette of the {@link Bgi} facade. */
public class BgiStyles extends BgiDrawing {

    /** Only the facade classes extend this one. */
    protected BgiStyles() {
    }

    /**
     * Same as the BGI function {@code setcolor}.
     *
     * @param color color to use
     */
    public static void setColor(int color) {
        state().setColor(color);
    }

    /**
     * Same as the BGI function {@code setcolor}.
     *
     * @param color color to use
     */
    public static void setColor(BgiColor color) {
        setColor(color.code());
    }

    /**
     * Same as the BGI function {@code getcolor}.
     *
     * @return the color
     */
    public static int getColor() {
        return state().color();
    }

    /**
     * Same as the BGI function {@code setbkcolor}.
     *
     * @param color color to use
     */
    public static void setBkColor(int color) {
        state().setBackgroundColor(color);
        window().surfaceChanged();
    }

    /**
     * Same as the BGI function {@code setbkcolor}.
     *
     * @param color color to use
     */
    public static void setBkColor(BgiColor color) {
        setBkColor(color.code());
    }

    /**
     * Same as the BGI function {@code getbkcolor}.
     *
     * @return the bk color
     */
    public static int getBkColor() {
        return state().backgroundColor();
    }

    /**
     * Same as the BGI function {@code getmaxcolor}.
     *
     * @return the max color
     */
    public static int getMaxColor() {
        return BgiColor.MAX_COLOR;
    }

    /**
     * Same as the BGI function {@code setlinestyle}.
     *
     * @param style line style
     * @param userPattern 16-bit pattern of a user line
     * @param thickness line thickness in pixels
     */
    public static void setLineStyle(LineStyle style, int userPattern, int thickness) {
        state().setLineSettings(new LineSettingsDto(style, userPattern, thickness));
    }

    /**
     * Same as the BGI function {@code getlinesettings}.
     *
     * @return the line settings
     */
    public static LineSettingsDto getLineSettings() {
        return state().lineSettings();
    }

    /**
     * Same as the BGI function {@code setfillstyle}.
     *
     * @param pattern fill pattern
     * @param color color to use
     */
    public static void setFillStyle(FillPattern pattern, int color) {
        if (pattern == FillPattern.USER) {
            window().reportError(GraphicsError.ERROR);
            return;
        }
        state().setFillSettings(new FillSettingsDto(pattern, color));
    }

    /**
     * Same as the BGI function {@code setfillstyle}.
     *
     * @param pattern fill pattern
     * @param color color to use
     */
    public static void setFillStyle(FillPattern pattern, BgiColor color) {
        setFillStyle(pattern, color.code());
    }

    /**
     * Defines an 8-row fill pattern (8 bits per row).
     *
     * @param rows rows to use
     * @param color color to use
     */
    public static void setFillPattern(int[] rows, int color) {
        state().setUserFillPattern(PatternMask.of(rows));
        state().setFillSettings(new FillSettingsDto(FillPattern.USER, color));
    }

    /**
     * Same as the BGI function {@code getfillpattern}.
     *
     * @return the fill pattern
     */
    public static int[] getFillPattern() {
        return state().userFillPattern().rows();
    }

    /**
     * Same as the BGI function {@code getfillsettings}.
     *
     * @return the fill settings
     */
    public static FillSettingsDto getFillSettings() {
        return state().fillSettings();
    }

    /**
     * Selects the line write mode (COPY or XOR).
     *
     * @param mode mode to apply
     */
    public static void setWriteMode(RasterOperation mode) {
        state().setWriteMode(mode);
    }

    /**
     * Same as the BGI function {@code setviewport}.
     *
     * @param left left edge, inclusive
     * @param top top edge, inclusive
     * @param right right edge, inclusive
     * @param bottom bottom edge, inclusive
     * @param clip whether drawing is limited to the area
     */
    public static void setViewport(int left, int top, int right, int bottom, boolean clip) {
        state().setViewport(new ViewportDto(left, top, right, bottom, clip));
        state().setPosition(new PointDto(0, 0));
    }

    /**
     * Same as the BGI function {@code getviewsettings}.
     *
     * @return the view settings
     */
    public static ViewportDto getViewSettings() {
        return state().viewport();
    }

    /**
     * Same as the BGI function {@code getdefaultpalette}.
     *
     * @return the default palette
     */
    public static int[] getDefaultPalette() {
        return Palette.defaultEntries();
    }

    /**
     * Same as the BGI function {@code getpalette}.
     *
     * @return the palette
     */
    public static int[] getPalette() {
        return state().palette().entries();
    }

    /**
     * Same as the BGI function {@code getpalettesize}.
     *
     * @return the palette size
     */
    public static int getPaletteSize() {
        return Palette.SIZE;
    }

    /**
     * Same as the BGI function {@code setallpalette}.
     *
     * @param rgbEntries new entries as 0xRRGGBB values
     */
    public static void setAllPalette(int[] rgbEntries) {
        window().changePalette(palette -> palette.setAll(rgbEntries));
    }

    /**
     * Same as the BGI function {@code setpalette}.
     *
     * @param colorNumber index of the palette entry
     * @param color color to use
     */
    public static void setPalette(int colorNumber, int color) {
        window().changePalette(palette -> palette.setEntry(colorNumber, color));
    }

    /**
     * Same as the BGI function {@code setrgbpalette}.
     *
     * @param colorNumber index of the palette entry
     * @param red red component
     * @param green green component
     * @param blue blue component
     */
    public static void setRgbPalette(int colorNumber, int red, int green, int blue) {
        window().changePalette(palette -> palette.setRgb(colorNumber, red, green, blue));
    }

    /**
     * Creates an RGB color code (equivalent to {@code COLOR(r, g, b)}).
     *
     * @param red red component
     * @param green green component
     * @param blue blue component
     * @return the color code
     */
    public static int rgb(int red, int green, int blue) {
        return ColorCode.rgb(red, green, blue);
    }

    /**
     * Tells whether the code is an index of the BGI palette.
     *
     * @param color color to use
     * @return {@code true} if it is
     */
    public static boolean isBgiColor(int color) {
        return ColorCode.isBgiColor(color);
    }

    /**
     * Tells whether the code is an encoded RGB color.
     *
     * @param color color to use
     * @return {@code true} if it is
     */
    public static boolean isRgbColor(int color) {
        return ColorCode.isRgbColor(color);
    }

    /**
     * 0xRRGGBB value of a color code according to the current palette.
     *
     * @param color color to use
     * @return the value as 0xRRGGBB
     */
    public static int convertToRgb(int color) {
        return state().palette().toRgb(color);
    }

    /**
     * Same as the BGI function {@code redvalue}.
     *
     * @param color color to use
     * @return the red value
     */
    public static int redValue(int color) {
        return ColorCode.red(convertToRgb(color));
    }

    /**
     * Same as the BGI function {@code greenvalue}.
     *
     * @param color color to use
     * @return the green value
     */
    public static int greenValue(int color) {
        return ColorCode.green(convertToRgb(color));
    }

    /**
     * Same as the BGI function {@code bluevalue}.
     *
     * @param color color to use
     * @return the blue value
     */
    public static int blueValue(int color) {
        return ColorCode.blue(convertToRgb(color));
    }
}
