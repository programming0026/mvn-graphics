package com.juniverse.graphics.examples.columns;

import com.juniverse.graphics.color.BgiColor;
import com.juniverse.graphics.style.FillPattern;
import com.juniverse.graphics.style.LineStyle;
import com.juniverse.graphics.text.FontName;
import com.juniverse.graphics.text.HorizontalAlignment;
import com.juniverse.graphics.text.TextDirection;
import com.juniverse.graphics.text.VerticalAlignment;

import static com.juniverse.graphics.api.Bgi.*;

/**
 * The small interface elements of the original ({@code titulo}, {@code boton},
 * {@code txtbox}, {@code seleccion_menu}), drawn with BGI primitives.
 * <p>
 * Each method sets everything it needs (color, text style, justification), so
 * the callers do not depend on what the previous one left behind.
 */
public final class Widgets {

    private static final int PRESS_MILLIS = 150;

    private Widgets() {
    }

    /** Draws left-aligned text whose top-left corner is at the point. */
    public static void text(int x, int y, String text, BgiColor color, int size) {
        setTextStyle(FontName.DEFAULT, TextDirection.HORIZONTAL, size);
        setTextJustify(HorizontalAlignment.LEFT, VerticalAlignment.TOP);
        setColor(color);
        outTextXY(x, y, text);
    }

    /** Draws text centered on the point. */
    public static void centeredText(int centerX, int centerY, String text, BgiColor color, int size) {
        setTextStyle(FontName.DEFAULT, TextDirection.HORIZONTAL, size);
        setTextJustify(HorizontalAlignment.CENTER, VerticalAlignment.CENTER);
        setColor(color);
        outTextXY(centerX, centerY, text);
    }

    /** Solid rectangle without border. */
    public static void fill(int left, int top, int right, int bottom, BgiColor color) {
        setFillStyle(FillPattern.SOLID, color);
        bar(left, top, right, bottom);
    }

    /** Blue title bar with white text. */
    public static void titleBar(int left, int top, int right, int bottom, String title) {
        fill(left, top, right, bottom, BgiColor.BLUE);
        text(left + 2, top + (bottom - top - 7) / 2, title, BgiColor.WHITE, 1);
    }

    /** Gray button, raised or (if {@code pressed}) pushed in, with its label centered. */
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

    /** Pushes the button down for a moment and releases it, as a click animation. */
    public static void click(int left, int top, int right, int bottom, String label, BgiColor labelColor) {
        button(left, top, right, bottom, label, labelColor, true);
        delay(PRESS_MILLIS);
        button(left, top, right, bottom, label, labelColor, false);
    }

    /** Dotted rectangle that marks the selected item of a menu. */
    public static void selection(int left, int top, int right, int bottom, BgiColor color) {
        setColor(color);
        setLineStyle(LineStyle.DOTTED, 0, NORM_WIDTH);
        rectangle(left, top, right, bottom);
        setLineStyle(LineStyle.SOLID, 0, NORM_WIDTH);
    }

    /** Sunken box (dark top-left edge, light bottom-right edge) filled with the given color. */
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

    /** Blue sunken box with a value in green, for the score panel. */
    public static void valueBox(int left, int top, int right, int bottom, String value) {
        sunkenBox(left, top, right, bottom, BgiColor.BLUE);
        int size = value.length() * 16 <= right - left - 4 ? 2 : 1;
        text(left + 2, top + 2 + (size == 1 ? 6 : 0), value, BgiColor.GREEN, size);
    }

    /** Dialog window: raised gray panel with a title bar. */
    public static void dialog(int left, int top, int right, int bottom, String title) {
        button(left, top, right, bottom, "", BgiColor.BLACK, false);
        titleBar(left + 1, top + 1, right - 1, top + 14, title);
    }
}
