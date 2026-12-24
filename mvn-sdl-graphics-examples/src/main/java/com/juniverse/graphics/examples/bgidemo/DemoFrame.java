package com.juniverse.graphics.examples.bgidemo;

import com.juniverse.graphics.dto.AspectRatioDto;
import com.juniverse.graphics.dto.ViewportDto;
import com.juniverse.graphics.enums.FillPattern;
import com.juniverse.graphics.enums.FontName;
import com.juniverse.graphics.enums.HorizontalAlignment;
import com.juniverse.graphics.enums.LineStyle;
import com.juniverse.graphics.enums.TextDirection;
import com.juniverse.graphics.enums.VerticalAlignment;
import com.juniverse.graphics.examples.exception.ExampleAbortedException;

import com.juniverse.graphics.examples.util.Constants;
import java.util.List;
import java.util.Locale;
import java.util.Random;

import static com.juniverse.graphics.api.Bgi.DETECT;
import static com.juniverse.graphics.api.Bgi.GR_OK;
import static com.juniverse.graphics.api.Bgi.NORM_WIDTH;
import static com.juniverse.graphics.api.Bgi.bar;
import static com.juniverse.graphics.api.Bgi.clearDevice;
import static com.juniverse.graphics.api.Bgi.detectGraph;
import static com.juniverse.graphics.api.Bgi.getAspectRatio;
import static com.juniverse.graphics.api.Bgi.getGraphMode;
import static com.juniverse.graphics.api.Bgi.getMaxColor;
import static com.juniverse.graphics.api.Bgi.getMaxX;
import static com.juniverse.graphics.api.Bgi.getMaxY;
import static com.juniverse.graphics.api.Bgi.getPalette;
import static com.juniverse.graphics.api.Bgi.getViewSettings;
import static com.juniverse.graphics.api.Bgi.getch;
import static com.juniverse.graphics.api.Bgi.graphErrorMsg;
import static com.juniverse.graphics.api.Bgi.graphResult;
import static com.juniverse.graphics.api.Bgi.initGraph;
import static com.juniverse.graphics.api.Bgi.outTextXY;
import static com.juniverse.graphics.api.Bgi.rectangle;
import static com.juniverse.graphics.api.Bgi.setColor;
import static com.juniverse.graphics.api.Bgi.setFillStyle;
import static com.juniverse.graphics.api.Bgi.setLineStyle;
import static com.juniverse.graphics.api.Bgi.setTextJustify;
import static com.juniverse.graphics.api.Bgi.setTextStyle;
import static com.juniverse.graphics.api.Bgi.setViewport;
import static com.juniverse.graphics.api.Bgi.textHeight;

/**
 * Common state and utilities of the Borland demonstration ({@code BGIDEMO.C}).
 * <p>
 * It gathers the global variables of the original ({@code GraphDriver},
 * {@code MaxX}, {@code MaxColors}, {@code AspectRatioDto}, ...) and the
 * helper functions shared by all the demonstrations: {@code MainWindow},
 * {@code StatusLine}, {@code DrawBorder}, {@code Pause}, {@code gprintf} and
 * {@code changetextstyle}.
 */
public final class DemoFrame {

    /** Key code of Escape. */
    public static final int ESC = 0x1B;

    /** Font names. */
    public static final List<String> FONT_NAMES = List.of(
            "DefaultFont", "TriplexFont", "SmallFont", "SansSerifFont", "GothicFont", "ScriptFont",
            "SimplexFont", "TriplexScriptFont", "ComplexFont", "EuropeanFont", "BoldFont");
    /** Line style names. */
    public static final List<String> LINE_STYLE_NAMES = List.of(
            "SolidLn", "DottedLn", "CenterLn", "DashedLn", "UserBitLn");
    /** Fill style names. */
    public static final List<String> FILL_STYLE_NAMES = List.of(
            "EmptyFill", "SolidFill", "LineFill", "LtSlashFill", "SlashFill", "BkSlashFill",
            "LtBkSlashFill", "HatchFill", "XHatchFill", "InterleaveFill", "WideDotFill", "CloseDotFill");
    /** Text direction names. */
    public static final List<String> TEXT_DIRECTION_NAMES = List.of("HorizDir", "VertDir");
    /** Horizontal justify names. */
    public static final List<String> HORIZONTAL_JUSTIFY_NAMES =
            List.of("LeftText", Constants.CENTER_TEXT_LABEL, "RightText");
    /** Vertical justify names. */
    public static final List<String> VERTICAL_JUSTIFY_NAMES =
            List.of("BottomText", Constants.CENTER_TEXT_LABEL, "TopText");

    /** Graph driver. */
    private final int graphDriver;
    /** Graph mode. */
    private final int graphMode;
    /** Max x. */
    private final int maxX;
    /** Max y. */
    private final int maxY;
    /** Max colors. */
    private final int maxColors;
    /** Aspect ratio. */
    private final double aspectRatio;
    /** Original palette. */
    private final int[] originalPalette;
    /** Random. */
    private final Random random = new Random();

    /**
     * Creates a new {@code DemoFrame}.
     *
     * @param graphDriver graphics driver number
     * @param graphMode graphics mode number
     */
    private DemoFrame(int graphDriver, int graphMode) {
        this.graphDriver = graphDriver;
        this.graphMode = graphMode;
        this.originalPalette = getPalette();
        this.maxColors = getMaxColor() + 1;
        this.maxX = getMaxX();
        this.maxY = getMaxY();
        AspectRatioDto ratio = getAspectRatio();
        this.aspectRatio = (double) ratio.x() / ratio.y();
    }

    /**
     * Starts the graphics mode with autodetection and reads the configuration
     * (equivalent to {@code Initialize}).
     *
     * @return this frame
     */
    public static DemoFrame initialize() {
        int driver = DETECT;
        initGraph(driver, 0, "");
        int errorCode = graphResult();
        if (errorCode != GR_OK) {
            throw new ExampleAbortedException("Graphics System Error: " + graphErrorMsg(errorCode));
        }
        return new DemoFrame(detectGraph().driver().code(), getGraphMode());
    }

    /**
     * Graph driver.
     *
     * @return the graph driver
     */
    public int graphDriver() {
        return graphDriver;
    }

    /**
     * Graph mode.
     *
     * @return the graph mode
     */
    public int graphMode() {
        return graphMode;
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
     * Max colors.
     *
     * @return the max colors
     */
    public int maxColors() {
        return maxColors;
    }

    /**
     * Aspect ratio.
     *
     * @return the aspect ratio
     */
    public double aspectRatio() {
        return aspectRatio;
    }

    /**
     * Original palette.
     *
     * @return the original palette
     */
    public int[] originalPalette() {
        return originalPalette.clone();
    }

    /**
     * Random number from 0 to {@code bound - 1} (equivalent to {@code random(n)} of Turbo C).
     *
     * @param bound upper limit, exclusive
     * @return the random number
     */
    public int random(int bound) {
        return bound <= 0 ? 0 : random.nextInt(bound);
    }

    /**
     * Clears the screen, draws the header and the frame and leaves the working viewport (MainWindow).
     *
     * @param header header of the screen
     */
    public void mainWindow(String header) {
        clearDevice();
        setColor(maxColors - 1);
        setViewport(0, 0, maxX, maxY, true);

        int height = textHeight("H");
        changeTextStyle(FontName.DEFAULT, TextDirection.HORIZONTAL, 1);
        setTextJustify(HorizontalAlignment.CENTER, VerticalAlignment.TOP);
        outTextXY(maxX / 2, 2, header);
        setViewport(0, height + 4, maxX, maxY - (height + 4), true);
        drawBorder();
        setViewport(1, height + 5, maxX - 1, maxY - (height + 5), true);
    }

    /**
     * Shows a message on the bottom status line (StatusLine).
     *
     * @param message message to show
     */
    public void statusLine(String message) {
        setViewport(0, 0, maxX, maxY, true);
        setColor(maxColors - 1);
        changeTextStyle(FontName.DEFAULT, TextDirection.HORIZONTAL, 1);
        setTextJustify(HorizontalAlignment.CENTER, VerticalAlignment.TOP);
        setLineStyle(LineStyle.SOLID, 0, NORM_WIDTH);
        setFillStyle(FillPattern.EMPTY, 0);

        int height = textHeight("H");
        bar(0, maxY - (height + 4), maxX, maxY);
        rectangle(0, maxY - (height + 4), maxX, maxY);
        outTextXY(maxX / 2, maxY - (height + 2), message);
        setViewport(1, height + 5, maxX - 1, maxY - (height + 5), true);
    }

    /** Draws a frame around the current viewport (DrawBorder). */
    public void drawBorder() {
        setColor(maxColors - 1);
        setLineStyle(LineStyle.SOLID, 0, NORM_WIDTH);
        ViewportDto viewport = getViewSettings();
        rectangle(0, 0, viewport.right() - viewport.left(), viewport.bottom() - viewport.top());
    }

    /**
     * Waits for a key (Pause). ESC ends the demonstration: instead of the
     * {@code exit()} of the original, {@link ExampleAbortedException} is thrown,
     * which {@link BgiDemo} catches to close the window and return to the menu.
     */
    public void pause() {
        statusLine(Constants.ESC_OR_KEY_HINT);
        int key = getch();
        if (key == ESC) {
            throw new ExampleAbortedException("BgiDemo aborted with ESC");
        }
        if (key == 0) {
            getch();
        }
        clearDevice();
    }

    /**
     * Changes the text style (changetextstyle).
     *
     * @param font font to use
     * @param direction direction to use
     * @param charSize character size
     */
    public void changeTextStyle(FontName font, TextDirection direction, int charSize) {
        setTextStyle(font, direction, charSize);
    }

    /**
     * Writes formatted text at (x, y) and returns the y of the next
     * line (equivalent to gprintf, which received x and y by reference).
     *
     * @param x x coordinate, in pixels
     * @param y y coordinate, in pixels
     * @param format format string
     * @param arguments values of the format placeholders
     * @return the y coordinate of the next line
     */
    public int print(int x, int y, String format, Object... arguments) {
        outTextXY(x, y, String.format(Locale.ROOT, format, arguments));
        return y + textHeight("H") + 2;
    }
}
