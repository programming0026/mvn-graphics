package com.juniverse.graphics.examples.columns;

import com.juniverse.graphics.color.BgiColor;

import static com.juniverse.graphics.api.Bgi.*;

/**
 * Screen to type the player name ({@code intnombre} and {@code captura} of the original).
 * Accepts letters, digits and spaces; Enter accepts and ESC cancels.
 */
public final class NameDialog {

    private static final int LEFT = 200;
    private static final int TOP = 200;
    private static final int RIGHT = 400;
    private static final int BOTTOM = 300;

    /**
     * Shows the dialog.
     *
     * @return the typed name, or {@code current} if the player cancelled or left it empty
     */
    public String show(String current) {
        StringBuilder name = new StringBuilder(current);
        Widgets.dialog(LEFT, TOP, RIGHT, BOTTOM, "Enter name");
        Widgets.button(250, 265, 350, 290, "Accept", BgiColor.RED, false);
        Widgets.selection(252, 267, 348, 288, BgiColor.DARK_GRAY);
        while (true) {
            Widgets.sunkenBox(210, 238, 390, 255, BgiColor.WHITE);
            Widgets.text(213, 243, name + "_", BgiColor.BLACK, 1);
            int key = Keys.read();
            if (key == Keys.ESC) {
                return current;
            }
            if (key == Keys.ENTER) {
                Widgets.click(250, 265, 350, 290, "Accept", BgiColor.RED);
                return name.toString().isBlank() ? current : name.toString().strip();
            }
            if (key == Keys.BACKSPACE && !name.isEmpty()) {
                name.setLength(name.length() - 1);
            } else if (isAllowed(key) && name.length() < FileColumnsStore.MAX_NAME_LENGTH) {
                name.append((char) key);
            }
        }
    }

    private static boolean isAllowed(int key) {
        return key < Keys.EXTENDED && key >= ' ' && key < 127 && (Character.isLetterOrDigit(key) || key == ' ');
    }
}
