package com.juniverse.graphics.examples.functionsamples;

import com.juniverse.graphics.examples.exception.ExampleAbortedException;
import com.juniverse.graphics.style.FillPattern;
import com.juniverse.graphics.text.HorizontalAlignment;
import com.juniverse.graphics.text.VerticalAlignment;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import static com.juniverse.graphics.api.Bgi.*;

/**
 * Window state shared by the function samples: the variables that every Borland
 * program computed after {@code initgraph} ({@code midx}, {@code midy}, {@code maxx}, ...) and the
 * small helpers that replace {@code sprintf}, {@code printf} and {@code getch}.
 */
public final class SampleScreen {

    public static final int ESC = 0x1B;

    /** Names of the fill styles, as the Borland programs printed them. */
    public static final List<String> FILL_STYLE_NAMES = List.of(
            "EMPTY_FILL", "SOLID_FILL", "LINE_FILL", "LTSLASH_FILL", "SLASH_FILL", "BKSLASH_FILL",
            "LTBKSLASH_FILL", "HATCH_FILL", "XHATCH_FILL", "INTERLEAVE_FILL", "WIDE_DOT_FILL",
            "CLOSE_DOT_FILL", "USER_FILL");
    /** Names of the line styles. */
    public static final List<String> LINE_STYLE_NAMES = List.of(
            "SOLID_LINE", "DOTTED_LINE", "CENTER_LINE", "DASHED_LINE", "USERBIT_LINE");

    private final int maxX;
    private final int maxY;
    private final int maxColor;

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
     */
    public static SampleScreen open(String title) {
        initGraph(DETECT, 0, "");
        int errorCode = graphResult();
        if (errorCode != GR_OK) {
            throw new ExampleAbortedException("Graphics error: " + graphErrorMsg(errorCode));
        }
        return attach(title);
    }

    /** Wraps the window that the sample itself opened with {@code initgraph}. */
    public static SampleScreen attach(String title) {
        setWindowTitle("SDL Graphics - " + title);
        return new SampleScreen();
    }

    public int maxX() {
        return maxX;
    }

    public int maxY() {
        return maxY;
    }

    public int midX() {
        return maxX / 2;
    }

    public int midY() {
        return maxY / 2;
    }

    /** Highest color index ({@code getmaxcolor()} when the window was opened). */
    public int maxColor() {
        return maxColor;
    }

    /** Height of a text line, as the programs measured it with {@code textheight("W")}. */
    public int lineHeight() {
        return textHeight("W");
    }

    /** Fill styles from {@code first} to the one before {@code USER_FILL}, in BGI order. */
    public static List<FillPattern> fillPatterns(FillPattern first) {
        return Arrays.stream(FillPattern.values())
                .filter(pattern -> pattern.ordinal() >= first.ordinal() && pattern != FillPattern.USER)
                .toList();
    }

    /** Centers the following text on the point it is drawn at ({@code settextjustify(CENTER, CENTER)}). */
    public void centerText() {
        setTextJustify(HorizontalAlignment.CENTER, VerticalAlignment.CENTER);
    }

    /** Writes the text at the position, with a formatted message ({@code sprintf} + {@code outtextxy}). */
    public void print(int x, int y, String format, Object... arguments) {
        outTextXY(x, y, String.format(Locale.ROOT, format, arguments));
    }

    /**
     * Waits for a key ({@code getch}). ESC ends the sample: it throws
     * {@link ExampleAbortedException}, caught by {@link SampleRunner}, instead of the
     * {@code exit()} of the originals.
     */
    public int waitKey() {
        int key = getch();
        if (key == ESC) {
            throw new ExampleAbortedException("Sample aborted with ESC");
        }
        if (key == 0) {
            getch();
        }
        return key;
    }
}
