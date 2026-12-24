package com.juniverse.graphics.examples.functionsamples;

import com.juniverse.graphics.color.BgiColor;
import com.juniverse.graphics.examples.exception.ExampleAbortedException;
import com.juniverse.graphics.text.FontName;
import com.juniverse.graphics.text.HorizontalAlignment;
import com.juniverse.graphics.text.TextDirection;
import com.juniverse.graphics.text.VerticalAlignment;

import java.util.Locale;

import static com.juniverse.graphics.api.Bgi.*;

/**
 * Emulation of the DOS text mode (80x25, light gray on black) for the samples whose originals
 * switch to it with {@code closegraph}, {@code restorecrtmode} or before {@code initgraph}, and
 * write with {@code printf}/{@code clrscr}. It draws on a graphics window with the 8x8 font
 * stretched to an 8x16 cell.
 */
public final class TextConsole {

    public static final int COLUMNS = 80;
    public static final int ROWS = 25;
    public static final int CELL_WIDTH = 8;
    public static final int CELL_HEIGHT = 16;

    private final StringBuilder[] rows = new StringBuilder[ROWS];
    private int column;
    private int row;

    private TextConsole() {
        for (int i = 0; i < ROWS; i++) {
            rows[i] = new StringBuilder();
        }
    }

    /**
     * Opens a new window in "text mode".
     *
     * @throws ExampleAbortedException if the window cannot be opened
     */
    public static TextConsole open(String title) {
        initGraph(DETECT, 0, "");
        int errorCode = graphResult();
        if (errorCode != GR_OK) {
            throw new ExampleAbortedException("Graphics error: " + graphErrorMsg(errorCode));
        }
        setWindowTitle("SDL Graphics - " + title + " (text mode)");
        return attach();
    }

    /** Switches the current window to "text mode" (what {@code restorecrtmode} does on a real screen). */
    public static TextConsole attach() {
        TextConsole console = new TextConsole();
        setBkColor(BgiColor.BLACK);
        setColor(BgiColor.LIGHT_GRAY);
        setTextJustify(HorizontalAlignment.LEFT, VerticalAlignment.TOP);
        setUserCharSize(1, 4, 1, 2);
        setTextStyle(FontName.DEFAULT, TextDirection.HORIZONTAL, USER_CHAR_SIZE);
        console.clear();
        return console;
    }

    /** {@code clrscr()}: clears the screen and moves the cursor to the top-left corner. */
    public void clear() {
        for (StringBuilder text : rows) {
            text.setLength(0);
        }
        column = 0;
        row = 0;
        redraw();
    }

    /** {@code printf}: writes formatted text at the cursor; {@code \n} starts a new line and the screen scrolls. */
    public void print(String format, Object... arguments) {
        String text = arguments.length == 0 ? format : String.format(Locale.ROOT, format, arguments);
        for (char character : text.toCharArray()) {
            if (character == '\n') {
                newLine();
            } else {
                if (column == COLUMNS) {
                    newLine();
                }
                rows[row].append(character);
                column++;
            }
        }
        redraw();
    }

    /** {@code getch()}; ESC ends the sample (see {@link SampleScreen#waitKey()}). */
    public int waitKey() {
        int key = getch();
        if (key == SampleScreen.ESC) {
            throw new ExampleAbortedException("Sample aborted with ESC");
        }
        if (key == 0) {
            getch(); // extended key code
        }
        return key;
    }

    private void newLine() {
        column = 0;
        if (row < ROWS - 1) {
            row++;
            return;
        }
        for (int i = 1; i < ROWS; i++) {
            rows[i - 1].setLength(0);
            rows[i - 1].append(rows[i]);
        }
        rows[ROWS - 1].setLength(0);
    }

    private void redraw() {
        clearDevice();
        for (int i = 0; i < ROWS; i++) {
            if (!rows[i].isEmpty()) {
                outTextXY(0, i * CELL_HEIGHT, rows[i].toString());
            }
        }
    }
}
