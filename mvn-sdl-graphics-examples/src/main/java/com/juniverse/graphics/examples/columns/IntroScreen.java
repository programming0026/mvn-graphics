package com.juniverse.graphics.examples.columns;

import com.juniverse.graphics.color.BgiColor;
import com.juniverse.graphics.style.FillPattern;

import static com.juniverse.graphics.api.Bgi.*;

/**
 * Opening animation ({@code pantalla}, {@code intro} and {@code entrada} of the original): the
 * title slides in from both sides, the six kinds of jewels fall one after another
 * and a key is requested.
 */
public final class IntroScreen {

    private static final int TITLE_SIZE = 5;
    private static final int TITLE_Y = 20;
    private static final int LEFT_PART_WIDTH = 3 * 8 * TITLE_SIZE;
    private static final int LEFT_PART_STOP_X = 180;
    private static final int RIGHT_PART_STOP_X = LEFT_PART_STOP_X + LEFT_PART_WIDTH;
    private static final int SLIDE_STEP = 4;
    private static final int STAGE_LEFT = 240;
    private static final int STAGE_TOP = 160;
    private static final int STAGE_RIGHT = 370;
    private static final int STAGE_BOTTOM = 370;
    private static final int FIRST_JEWEL_X = 250;
    private static final int JEWEL_SPACING = 20;
    private static final int DROP_START_Y = 210;
    private static final int DROP_END_Y = 310;
    private static final int FINAL_ROW_Y = 290;
    private static final int BLINK_MILLIS = 120;

    private int blinkIndex;

    /** Plays the animation and waits for a key. */
    public void play() {
        drawBackground();
        slideTitle();
        dropJewels();
        waitForKey();
    }

    private void drawBackground() {
        setBkColor(BgiColor.BLACK);
        clearDevice();
        setColor(BgiColor.YELLOW);
        Widgets.fill(10, 100, 630, 450, BgiColor.BLUE);
        rectangle(10, 100, 630, 450);
        setFillStyle(FillPattern.HATCH, BgiColor.GREEN);
        bar(51, 151, 589, 389);
        setColor(BgiColor.YELLOW);
        rectangle(50, 150, 590, 390);
        for (int x = 103; x < 600; x += 100) {
            setColor(BgiColor.BLACK);
            setFillStyle(FillPattern.SOLID, BgiColor.DARK_GRAY);
            fillEllipse(x, 420, JewelPainter.RADIUS, JewelPainter.RADIUS);
        }
        Widgets.fill(STAGE_LEFT, STAGE_TOP, STAGE_RIGHT, STAGE_BOTTOM, BgiColor.BLACK);
    }

    /** "Col" comes in from the left and "umns" from the right until they meet. */
    private void slideTitle() {
        int leftX = -LEFT_PART_WIDTH;
        int rightX = RIGHT_PART_STOP_X + (LEFT_PART_STOP_X + LEFT_PART_WIDTH);
        while (leftX < LEFT_PART_STOP_X || rightX > RIGHT_PART_STOP_X) {
            Widgets.fill(leftX - SLIDE_STEP, TITLE_Y, leftX + LEFT_PART_WIDTH, TITLE_Y + 8 * TITLE_SIZE, BgiColor.BLACK);
            Widgets.fill(rightX, TITLE_Y, rightX + 4 * 8 * TITLE_SIZE + SLIDE_STEP, TITLE_Y + 8 * TITLE_SIZE,
                    BgiColor.BLACK);
            leftX = Math.min(leftX + SLIDE_STEP, LEFT_PART_STOP_X);
            rightX = Math.max(rightX - SLIDE_STEP, RIGHT_PART_STOP_X);
            Widgets.text(leftX, TITLE_Y, "Col", BgiColor.LIGHT_BLUE, TITLE_SIZE);
            Widgets.text(rightX, TITLE_Y, "umns", BgiColor.LIGHT_BLUE, TITLE_SIZE);
            delay(5);
        }
        delay(100);
    }

    /** Each kind falls as a column of three, flashes white and disappears; then they stay in a row. */
    private void dropJewels() {
        for (int kind = 1; kind <= ColumnsBoard.JEWEL_KINDS; kind++) {
            int x = FIRST_JEWEL_X + (kind - 1) * JEWEL_SPACING;
            for (int y = DROP_START_Y; y <= DROP_END_Y; y += 2) {
                paintColumn(x, y, kind, null);
                delay(5);
                eraseColumn(x, y);
            }
            paintColumn(x, DROP_END_Y, kind, BgiColor.WHITE);
            delay(100);
            eraseColumn(x, DROP_END_Y);
        }
        for (int kind = 1; kind <= ColumnsBoard.JEWEL_KINDS; kind++) {
            JewelPainter.paint(FIRST_JEWEL_X + (kind - 1) * JEWEL_SPACING, FINAL_ROW_Y, kind);
            delay(150);
        }
    }

    private void paintColumn(int x, int y, int kind, BgiColor fixedColor) {
        for (int i = 0; i < ColumnsBoard.PIECE_SIZE; i++) {
            JewelPainter.paint(x, y + i * JEWEL_SPACING, kind, fixedColor != null ? fixedColor : BgiColor.values()[kind]);
        }
    }

    private void eraseColumn(int x, int y) {
        for (int i = 0; i < ColumnsBoard.PIECE_SIZE; i++) {
            JewelPainter.erase(x, y + i * JEWEL_SPACING);
        }
    }

    /** "Press any key" blinks with changing colors until a key is pressed. */
    private void waitForKey() {
        while (!kbhit()) {
            BgiColor color = BgiColor.values()[1 + blinkIndex++ % 14];
            Widgets.centeredText((STAGE_LEFT + STAGE_RIGHT) / 2, 195, "Press", color, 2);
            Widgets.centeredText((STAGE_LEFT + STAGE_RIGHT) / 2, 220, "any key", color, 2);
            delay(BLINK_MILLIS);
        }
        Keys.read();
    }
}
