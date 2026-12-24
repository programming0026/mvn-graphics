package com.juniverse.graphics.examples.columns;

import com.juniverse.graphics.enums.BgiColor;
import com.juniverse.graphics.examples.dto.GameOptionsDto;
import com.juniverse.graphics.examples.util.Constants;

/**
 * Options screen ({@code teclas2} and {@code opciones} of the original): difficulty and speed,
 * from 1 to 5. Up/down choose the row, left/right change the value, Enter accepts
 * and ESC cancels.
 */
public final class OptionsDialog {

    /** Left. */
    private static final int LEFT = 200;
    /** Top. */
    private static final int TOP = 150;
    /** Right. */
    private static final int RIGHT = 420;
    /** Bottom. */
    private static final int BOTTOM = 300;
    /** Row y. */
    private static final int[] ROW_Y = {180, 220};
    /** Row labels. */
    private static final String[] ROW_LABELS = {"Difficulty:", Constants.SPEED_LABEL};
    /** First digit x. */
    private static final int FIRST_DIGIT_X = 320;
    /** Digit spacing. */
    private static final int DIGIT_SPACING = 20;
    /** Max value. */
    private static final int MAX_VALUE = 5;

    /**
     * Shows the dialog.
     *
     * @return the options chosen, or {@code current} if the player cancelled
     * @param current current value
     */
    public GameOptionsDto show(GameOptionsDto current) {
        int[] values = {current.level(), current.speed()};
        int row = 0;
        while (true) {
            draw(values, row);
            int key = Keys.read();
            if (key == Keys.ESC) {
                return current;
            }
            if (key == Keys.ENTER) {
                Widgets.click(265, 260, 365, 285, Constants.BACK_LABEL, BgiColor.RED);
                return new GameOptionsDto(values[0], values[1], current.playerName());
            }
            if (key == Keys.UP || key == Keys.DOWN) {
                row = 1 - row;
            } else if (key == Keys.LEFT) {
                values[row] = values[row] == 1 ? MAX_VALUE : values[row] - 1;
            } else if (key == Keys.RIGHT) {
                values[row] = values[row] == MAX_VALUE ? 1 : values[row] + 1;
            }
        }
    }

    /**
     * Draws the dialog with the selected values.
     *
     * @param values selected value of each row
     * @param activeRow row being edited
     */
    private void draw(int[] values, int activeRow) {
        Widgets.dialog(LEFT, TOP, RIGHT, BOTTOM, Constants.OPTIONS_LABEL);
        for (int row = 0; row < ROW_Y.length; row++) {
            Widgets.text(LEFT + 10, ROW_Y[row], ROW_LABELS[row], row == activeRow ? BgiColor.RED : BgiColor.BLUE, 1);
            for (int value = 1; value <= MAX_VALUE; value++) {
                int x = FIRST_DIGIT_X + (value - 1) * DIGIT_SPACING;
                if (value == values[row]) {
                    Widgets.fill(x - 4, ROW_Y[row] - 3, x + 11, ROW_Y[row] + 10,
                            row == activeRow ? BgiColor.RED : BgiColor.DARK_GRAY);
                    Widgets.text(x, ROW_Y[row], Integer.toString(value), BgiColor.WHITE, 1);
                } else {
                    Widgets.text(x, ROW_Y[row], Integer.toString(value), BgiColor.BLACK, 1);
                }
            }
        }
        Widgets.button(265, 260, 365, 285, Constants.BACK_LABEL, BgiColor.RED, false);
        Widgets.selection(267, 262, 363, 283, BgiColor.DARK_GRAY);
    }
}
