package com.juniverse.graphics.examples.columns;

import com.juniverse.graphics.enums.BgiColor;
import com.juniverse.graphics.enums.FillPattern;
import com.juniverse.graphics.enums.FontName;
import com.juniverse.graphics.enums.HorizontalAlignment;
import com.juniverse.graphics.enums.LineStyle;
import com.juniverse.graphics.enums.TextDirection;
import com.juniverse.graphics.enums.VerticalAlignment;

import static com.juniverse.graphics.api.Bgi.NORM_WIDTH;
import static com.juniverse.graphics.api.Bgi.bar;
import static com.juniverse.graphics.api.Bgi.delay;
import static com.juniverse.graphics.api.Bgi.line;
import static com.juniverse.graphics.api.Bgi.outTextXY;
import static com.juniverse.graphics.api.Bgi.rectangle;
import static com.juniverse.graphics.api.Bgi.setColor;
import static com.juniverse.graphics.api.Bgi.setFillStyle;
import static com.juniverse.graphics.api.Bgi.setLineStyle;
import static com.juniverse.graphics.api.Bgi.setTextJustify;
import static com.juniverse.graphics.api.Bgi.setTextStyle;

/**
 * The small interface elements of the original ({@code titulo}, {@code boton},
 * {@code txtbox}, {@code seleccion_menu}), drawn with BGI primitives.
 * <p>
 * Each method sets everything it needs (color, text style, justification), so
 * the callers do not depend on what the previous one left behind.
 */
public final class Widgets {

    /** Press milliseconds. */
    private static final int PRESS_MILLIS = 150;

    /** Utility class: it is not instantiated. */
    private Widgets() {
    }

    /**
     * Draws left-aligned text whose top-left corner is at the point.
     *
     * @param x x coordinate, in pixels
     * @param y y coordinate, in pixels
     * @param text text to draw
     * @param color color to use
     * @param size size to use
     */
    public static void text(int x, int y, String text, BgiColor color, int size) {
        setTextStyle(FontName.DEFAULT, TextDirection.HORIZONTAL, size);
        setTextJustify(HorizontalAlignment.LEFT, VerticalAlignment.TOP);
        setColor(color);
        outTextXY(x, y, text);
    }

    /**
     * Draws text centered on the point.
     *
     * @param centerX x coordinate of the center
     * @param centerY y coordinate of the center
     * @param text text to draw
     * @param color color to use
     * @param size size to use
     */
    public static void centeredText(int centerX, int centerY, String text, BgiColor color, int size) {
        setTextStyle(FontName.DEFAULT, TextDirection.HORIZONTAL, size);
        setTextJustify(HorizontalAlignment.CENTER, VerticalAlignment.CENTER);
        setColor(color);
        outTextXY(centerX, centerY, text);
    }

    /**
     * Solid rectangle without border.
     *
     * @param left left edge, inclusive
     * @param top top edge, inclusive
     * @param right right edge, inclusive
     * @param bottom bottom edge, inclusive
     * @param color color to use
     */
    public static void fill(int left, int top, int right, int bottom, BgiColor color) {
        setFillStyle(FillPattern.SOLID, color);
        bar(left, top, right, bottom);
    }

    /**
     * Blue title bar with white text.
     *
     * @param left left edge, inclusive
     * @param top top edge, inclusive
     * @param right right edge, inclusive
     * @param bottom bottom edge, inclusive
     * @param title title to show
     */
    public static void titleBar(int left, int top, int right, int bottom, String title) {
        fill(left, top, right, bottom, BgiColor.BLUE);
        text(left + 2, top + (bottom - top - 7) / 2, title, BgiColor.WHITE, 1);
    }

    /**
     * Gray button, raised or (if {@code pressed}) pushed in, with its label centered.
     *
     * @param left left edge, inclusive
     * @param top top edge, inclusive
     * @param right right edge, inclusive
     * @param bottom bottom edge, inclusive
     * @param label text of the label
     * @param labelColor color of the label
     * @param pressed whether it is pressed
     */
    public static void button(int left, int top, int right, int bottom, String label, BgiColor labelColor,
                              boolean pressed) {
        fill(left, top, right, bottom, BgiColor.LIGHT_GRAY);
        int shift = pressed ? 1 : 0;
        centeredText((left + right) / 2 + shift, (top + bottom) / 2 + shift, label, labelColor, 1);
        setLineStyle(LineStyle.SOLID, 0, NORM_WIDTH);
        if (pressed) {
            setColor(BgiColor.BLACK);
            rectangle(left, top, right, bottom);
            setColor(BgiColor.DARK_GRAY);
            line(left + 1, top + 1, right - 1, top + 1);
            line(left + 1, top + 1, left + 1, bottom - 1);
        } else {
            setColor(BgiColor.WHITE);
            line(left, top, left, bottom);
            line(left, top, right, top);
            setColor(BgiColor.DARK_GRAY);
            line(right, top, right, bottom);
            line(left, bottom, right, bottom);
        }
    }

    /**
     * Pushes the button down for a moment and releases it, as a click animation.
     *
     * @param left left edge, inclusive
     * @param top top edge, inclusive
     * @param right right edge, inclusive
     * @param bottom bottom edge, inclusive
     * @param label text of the label
     * @param labelColor color of the label
     */
    public static void click(int left, int top, int right, int bottom, String label, BgiColor labelColor) {
        button(left, top, right, bottom, label, labelColor, true);
        delay(PRESS_MILLIS);
        button(left, top, right, bottom, label, labelColor, false);
    }

    /**
     * Dotted rectangle that marks the selected item of a menu.
     *
     * @param left left edge, inclusive
     * @param top top edge, inclusive
     * @param right right edge, inclusive
     * @param bottom bottom edge, inclusive
     * @param color color to use
     */
    public static void selection(int left, int top, int right, int bottom, BgiColor color) {
        setColor(color);
        setLineStyle(LineStyle.DOTTED, 0, NORM_WIDTH);
        rectangle(left, top, right, bottom);
        setLineStyle(LineStyle.SOLID, 0, NORM_WIDTH);
    }

    /**
     * Sunken box (dark top-left edge, light bottom-right edge) filled with the given color.
     *
     * @param left left edge, inclusive
     * @param top top edge, inclusive
     * @param right right edge, inclusive
     * @param bottom bottom edge, inclusive
     * @param background background color
     */
    public static void sunkenBox(int left, int top, int right, int bottom, BgiColor background) {
        fill(left, top, right, bottom, background);
        setLineStyle(LineStyle.SOLID, 0, NORM_WIDTH);
        setColor(BgiColor.DARK_GRAY);
        line(left, top, right, top);
        line(left, top, left, bottom);
        setColor(BgiColor.WHITE);
        line(left, bottom, right, bottom);
        line(right, top, right, bottom);
    }

    /**
     * Blue sunken box with a value in green, for the score panel.
     *
     * @param left left edge, inclusive
     * @param top top edge, inclusive
     * @param right right edge, inclusive
     * @param bottom bottom edge, inclusive
     * @param value value to use
     */
    public static void valueBox(int left, int top, int right, int bottom, String value) {
        sunkenBox(left, top, right, bottom, BgiColor.BLUE);
        int size = value.length() * 16 <= right - left - 4 ? 2 : 1;
        text(left + 2, top + 2 + (size == 1 ? 6 : 0), value, BgiColor.GREEN, size);
    }

    /**
     * Dialog window: raised gray panel with a title bar.
     *
     * @param left left edge, inclusive
     * @param top top edge, inclusive
     * @param right right edge, inclusive
     * @param bottom bottom edge, inclusive
     * @param title title to show
     */
    public static void dialog(int left, int top, int right, int bottom, String title) {
        button(left, top, right, bottom, "", BgiColor.BLACK, false);
        titleBar(left + 1, top + 1, right - 1, top + 14, title);
    }
}
