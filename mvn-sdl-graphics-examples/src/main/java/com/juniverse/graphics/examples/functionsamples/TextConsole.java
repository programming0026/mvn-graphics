package com.juniverse.graphics.examples.functionsamples;

import com.juniverse.graphics.enums.BgiColor;
import com.juniverse.graphics.enums.FontName;
import com.juniverse.graphics.enums.HorizontalAlignment;
import com.juniverse.graphics.enums.TextDirection;
import com.juniverse.graphics.enums.VerticalAlignment;
import com.juniverse.graphics.examples.exception.ExampleAbortedException;

import com.juniverse.graphics.examples.util.Constants;
import java.util.Locale;

import static com.juniverse.graphics.api.Bgi.DETECT;
import static com.juniverse.graphics.api.Bgi.GR_OK;
import static com.juniverse.graphics.api.Bgi.USER_CHAR_SIZE;
import static com.juniverse.graphics.api.Bgi.clearDevice;
import static com.juniverse.graphics.api.Bgi.getch;
import static com.juniverse.graphics.api.Bgi.graphErrorMsg;
import static com.juniverse.graphics.api.Bgi.graphResult;
import static com.juniverse.graphics.api.Bgi.initGraph;
import static com.juniverse.graphics.api.Bgi.outTextXY;
import static com.juniverse.graphics.api.Bgi.setBkColor;
import static com.juniverse.graphics.api.Bgi.setColor;
import static com.juniverse.graphics.api.Bgi.setTextJustify;
import static com.juniverse.graphics.api.Bgi.setTextStyle;
import static com.juniverse.graphics.api.Bgi.setUserCharSize;
import static com.juniverse.graphics.api.Bgi.setWindowTitle;

/**
 * Emulation of the DOS text mode (80x25, light gray on black) for the samples whose originals
 * switch to it with {@code closegraph}, {@code restorecrtmode} or before {@code initgraph}, and
 * write with {@code printf}/{@code clrscr}. It draws on a graphics window with the 8x8 font
 * stretched to an 8x16 cell.
 */
public final class TextConsole {

    /** Columns. */
    public static final int COLUMNS = 80;
    /** Rows. */
    public static final int ROWS = 25;
    /** Cell width. */
    public static final int CELL_WIDTH = 8;
    /** Cell height. */
    public static final int CELL_HEIGHT = 16;

    /** Text of each row. */
    private final StringBuilder[] lines = new StringBuilder[ROWS];
    /** Column. */
    private int column;
    /** Row. */
    private int row;

    /** Utility class: it is not instantiated. */
    private TextConsole() {
        for (int i = 0; i < ROWS; i++) {
            lines[i] = new StringBuilder();
        }
    }

    /**
     * Opens a new window in "text mode".
     *
     * @throws ExampleAbortedException if the window cannot be opened
     * @param title title to show
     * @return the console
     */
    public static TextConsole open(String title) {
        initGraph(DETECT, 0, "");
        int errorCode = graphResult();
        if (errorCode != GR_OK) {
            throw new ExampleAbortedException(Constants.GRAPHICS_ERROR_PREFIX + graphErrorMsg(errorCode));
        }
        setWindowTitle(Constants.WINDOW_TITLE_PREFIX + title + " (text mode)");
        return attach();
    }

    /**
     * Switches the current window to "text mode" (what {@code restorecrtmode} does on a real screen).
     *
     * @return the console
     */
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
        for (StringBuilder text : lines) {
            text.setLength(0);
        }
        column = 0;
        row = 0;
        redraw();
    }

    /**
     * {@code printf}: writes formatted text at the cursor; {@code \n} starts a new line and the screen scrolls.
     *
     * @param format format string
     * @param arguments values of the format placeholders
     */
    public void print(String format, Object... arguments) {
        String text = arguments.length == 0 ? format : String.format(Locale.ROOT, format, arguments);
        for (char character : text.toCharArray()) {
            if (character == '\n') {
                newLine();
            } else {
                if (column == COLUMNS) {
                    newLine();
                }
                lines[row].append(character);
                column++;
            }
        }
        redraw();
    }

    /**
     * {@code getch()}; ESC ends the sample (see {@link SampleScreen#waitKey()}).
     *
     * @return the key code
     */
    public int waitKey() {
        int key = getch();
        if (key == SampleScreen.ESC) {
            throw new ExampleAbortedException(Constants.SAMPLE_ABORTED_MESSAGE);
        }
        if (key == 0) {
            getch();
        }
        return key;
    }

    /** Moves the cursor to the next line, scrolling if needed. */
    private void newLine() {
        column = 0;
        if (row < ROWS - 1) {
            row++;
            return;
        }
        for (int i = 1; i < ROWS; i++) {
            lines[i - 1].setLength(0);
            lines[i - 1].append(lines[i]);
        }
        lines[ROWS - 1].setLength(0);
    }

    /** Draws the whole text of the console. */
    private void redraw() {
        clearDevice();
        for (int i = 0; i < ROWS; i++) {
            if (!lines[i].isEmpty()) {
                outTextXY(0, i * CELL_HEIGHT, lines[i].toString());
            }
        }
    }
}
