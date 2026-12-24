package com.juniverse.graphics.examples.mathdemo;

import com.juniverse.graphics.enums.BgiColor;
import com.juniverse.graphics.enums.FillPattern;
import com.juniverse.graphics.enums.ScalingMode;
import com.juniverse.graphics.examples.enums.Segment;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import static com.juniverse.graphics.api.Bgi.DETECT;
import static com.juniverse.graphics.api.Bgi.closeGraph;
import static com.juniverse.graphics.api.Bgi.delay;
import static com.juniverse.graphics.api.Bgi.getch;
import static com.juniverse.graphics.api.Bgi.initGraph;
import static com.juniverse.graphics.api.Bgi.outTextXY;
import static com.juniverse.graphics.api.Bgi.setColor;
import static com.juniverse.graphics.api.Bgi.setFillStyle;
import static com.juniverse.graphics.api.Bgi.setWindowScaling;
import static com.juniverse.graphics.api.Bgi.setWindowTitle;

/**
 * Simulates a 7-segment display that counts from 00 to 19.
 * <p>
 * Each segment is a rectangle with a red border that is filled with
 * {@code floodFill}: light red if it is on and black if it is
 * off. The seven functions {@code seg_a()} ... {@code seg_g()} of the
 * original are replaced by the {@link Segment} table, and the {@code switch}
 * of {@code num()} by the {@link #DIGITS} table.
 * <p>
 */
public final class SevenSegmentDisplay {

    /** Color of the segment outline ({@code setcolor(4)}). */
    private static final BgiColor OUTLINE_COLOR = BgiColor.RED;
    /** Color of an on segment ({@code setfillstyle(1, 12)}). */
    private static final BgiColor LIT_COLOR = BgiColor.LIGHT_RED;
    /** Color of an off segment ({@code setfillstyle(1, 0)}). */
    private static final BgiColor OFF_COLOR = BgiColor.BLACK;

    /** Tens x. */
    private static final int TENS_X = 220;
    /** Units x. */
    private static final int UNITS_X = 330;
    /** Digit y. */
    private static final int DIGIT_Y = 150;
    /** Step milliseconds. */
    private static final int STEP_MILLIS = 1000;


    /** On segments for each digit (equivalent to the switch of num()). */
    private static final List<Set<Segment>> DIGITS = List.of(
            EnumSet.of(Segment.A, Segment.B, Segment.C, Segment.D, Segment.E, Segment.F),
            EnumSet.of(Segment.B, Segment.C),
            EnumSet.of(Segment.A, Segment.B, Segment.D, Segment.E, Segment.G),
            EnumSet.of(Segment.A, Segment.B, Segment.C, Segment.D, Segment.G),
            EnumSet.of(Segment.B, Segment.C, Segment.F, Segment.G),
            EnumSet.of(Segment.A, Segment.C, Segment.D, Segment.F, Segment.G),
            EnumSet.of(Segment.A, Segment.C, Segment.D, Segment.E, Segment.F, Segment.G),
            EnumSet.of(Segment.A, Segment.B, Segment.C, Segment.G),
            EnumSet.allOf(Segment.class),
            EnumSet.of(Segment.A, Segment.B, Segment.C, Segment.D, Segment.F, Segment.G));

    /** Utility class: it is not instantiated. */
    private SevenSegmentDisplay() {
    }

    /**
     * Entry point of the program.
     *
     * @param args the args
     */
    public static void main(String[] args) {
        initGraph(DETECT, 0, "");
        try {
            setWindowTitle("SDL Graphics - Seven-segment display");
            setWindowScaling(ScalingMode.KEEP_ASPECT);

            setColor(OUTLINE_COLOR);
            for (int tens = 0; tens <= 1; tens++) {
                showDigit(TENS_X, DIGIT_Y, tens);
                for (int units = 0; units <= 9; units++) {
                    showDigit(UNITS_X, DIGIT_Y, units);
                    delay(STEP_MILLIS);
                }
            }
            setColor(BgiColor.WHITE);
            outTextXY(360, 470, "Press a key to exit...");
            getch();
        } finally {
            closeGraph();
        }
    }

    /**
     * Shows a digit with its corner at (x, y) (equivalent to display()).
     *
     * @param x x coordinate, in pixels
     * @param y y coordinate, in pixels
     * @param digit digit from 0 to 9
     */
    private static void showDigit(int x, int y, int digit) {
        setFillStyle(FillPattern.SOLID, OFF_COLOR);
        for (Segment segment : Segment.values()) {
            segment.draw(x, y, OUTLINE_COLOR);
        }
        setFillStyle(FillPattern.SOLID, LIT_COLOR);
        for (Segment segment : DIGITS.get(digit)) {
            segment.draw(x, y, OUTLINE_COLOR);
        }
    }
}
