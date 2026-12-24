package com.juniverse.graphics.examples.functionsamples;

import com.juniverse.graphics.enums.FillPattern;
import com.juniverse.graphics.enums.HorizontalAlignment;
import com.juniverse.graphics.enums.VerticalAlignment;
import com.juniverse.graphics.examples.exception.ExampleAbortedException;

import com.juniverse.graphics.examples.util.Constants;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import static com.juniverse.graphics.api.Bgi.DETECT;
import static com.juniverse.graphics.api.Bgi.GR_OK;
import static com.juniverse.graphics.api.Bgi.getMaxColor;
import static com.juniverse.graphics.api.Bgi.getMaxX;
import static com.juniverse.graphics.api.Bgi.getMaxY;
import static com.juniverse.graphics.api.Bgi.getch;
import static com.juniverse.graphics.api.Bgi.graphErrorMsg;
import static com.juniverse.graphics.api.Bgi.graphResult;
import static com.juniverse.graphics.api.Bgi.initGraph;
import static com.juniverse.graphics.api.Bgi.outTextXY;
import static com.juniverse.graphics.api.Bgi.setTextJustify;
import static com.juniverse.graphics.api.Bgi.setWindowTitle;
import static com.juniverse.graphics.api.Bgi.textHeight;

/**
 * Window state shared by the function samples: the variables that every Borland
 * program computed after {@code initgraph} ({@code midx}, {@code midy}, {@code maxx}, ...) and the
 * small helpers that replace {@code sprintf}, {@code printf} and {@code getch}.
 */
public final class SampleScreen {

    /** Key code of Escape. */
    public static final int ESC = 0x1B;

    /** Names of the fill styles, as the Borland programs printed them. */
    public static final List<String> FILL_STYLE_NAMES = List.of(
            "EMPTY_FILL", "SOLID_FILL", "LINE_FILL", "LTSLASH_FILL", "SLASH_FILL", "BKSLASH_FILL",
            "LTBKSLASH_FILL", "HATCH_FILL", "XHATCH_FILL", "INTERLEAVE_FILL", "WIDE_DOT_FILL",
            "CLOSE_DOT_FILL", "USER_FILL");
    /** Names of the line styles. */
    public static final List<String> LINE_STYLE_NAMES = List.of(
            "SOLID_LINE", "DOTTED_LINE", "CENTER_LINE", "DASHED_LINE", "USERBIT_LINE");

    /** Max x. */
    private final int maxX;
    /** Max y. */
    private final int maxY;
    /** Max color. */
    private final int maxColor;

    /** Utility class: it is not instantiated. */
    private SampleScreen() {
        this.maxX = getMaxX();
        this.maxY = getMaxY();
        this.maxColor = getMaxColor();
    }

    /**
     * Starts the graphics mode with autodetection (the {@code initgraph(&gdriver, &gmode, "")}
     * that every sample begins with).
     *
     * @throws ExampleAbortedException if the graphics system cannot be started
     * @param title title to show
     * @return the screen
     */
    public static SampleScreen open(String title) {
        initGraph(DETECT, 0, "");
        int errorCode = graphResult();
        if (errorCode != GR_OK) {
            throw new ExampleAbortedException(Constants.GRAPHICS_ERROR_PREFIX + graphErrorMsg(errorCode));
        }
        return attach(title);
    }

    /**
     * Wraps the window that the sample itself opened with {@code initgraph}.
     *
     * @param title title to show
     * @return the screen
     */
    public static SampleScreen attach(String title) {
        setWindowTitle(Constants.WINDOW_TITLE_PREFIX + title);
        return new SampleScreen();
    }

    /**
     * Max x.
     *
     * @return the max x
     */
    public int maxX() {
        return maxX;
    }

    /**
     * Max y.
     *
     * @return the max y
     */
    public int maxY() {
        return maxY;
    }

    /**
     * Horizontal center of the screen.
     *
     * @return the x coordinate
     */
    public int midX() {
        return maxX / 2;
    }

    /**
     * Vertical center of the screen.
     *
     * @return the y coordinate
     */
    public int midY() {
        return maxY / 2;
    }

    /**
     * Highest color index ({@code getmaxcolor()} when the window was opened).
     *
     * @return the color index
     */
    public int maxColor() {
        return maxColor;
    }

    /**
     * Height of a text line, as the programs measured it with {@code textheight("W")}.
     *
     * @return the height in pixels
     */
    public int lineHeight() {
        return textHeight("W");
    }

    /**
     * Fill styles from {@code first} to the one before {@code USER_FILL}, in BGI order.
     *
     * @param first first element
     * @return the fill styles
     */
    public static List<FillPattern> fillPatterns(FillPattern first) {
        return Arrays.stream(FillPattern.values())
                .filter(pattern -> pattern.ordinal() >= first.ordinal() && pattern != FillPattern.USER)
                .toList();
    }

    /** Centers the following text on the point it is drawn at ({@code settextjustify(CENTER, CENTER)}). */
    public void centerText() {
        setTextJustify(HorizontalAlignment.CENTER, VerticalAlignment.CENTER);
    }

    /**
     * Writes the text at the position, with a formatted message ({@code sprintf} + {@code outtextxy}).
     *
     * @param x x coordinate, in pixels
     * @param y y coordinate, in pixels
     * @param format format string
     * @param arguments values of the format placeholders
     */
    public void print(int x, int y, String format, Object... arguments) {
        outTextXY(x, y, String.format(Locale.ROOT, format, arguments));
    }

    /**
     * Waits for a key ({@code getch}). ESC ends the sample: it throws
     * {@link ExampleAbortedException}, caught by {@link SampleRunner}, instead of the
     * {@code exit()} of the originals.
     *
     * @return the key code
     */
    public int waitKey() {
        int key = getch();
        if (key == ESC) {
            throw new ExampleAbortedException(Constants.SAMPLE_ABORTED_MESSAGE);
        }
        if (key == 0) {
            getch();
        }
        return key;
    }
}
