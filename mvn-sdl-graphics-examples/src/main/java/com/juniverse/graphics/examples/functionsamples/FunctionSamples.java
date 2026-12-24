package com.juniverse.graphics.examples.functionsamples;

import com.juniverse.graphics.enums.BgiColor;
import com.juniverse.graphics.enums.FontName;
import com.juniverse.graphics.enums.HorizontalAlignment;
import com.juniverse.graphics.enums.ScalingMode;
import com.juniverse.graphics.enums.TextDirection;
import com.juniverse.graphics.enums.VerticalAlignment;
import com.juniverse.graphics.examples.dto.FunctionSampleDto;
import com.juniverse.graphics.examples.util.Constants;
import com.juniverse.graphics.examples.util.FunctionNames;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;

import static com.juniverse.graphics.api.Bgi.DETECT;
import static com.juniverse.graphics.api.Bgi.GR_OK;
import static com.juniverse.graphics.api.Bgi.VGA;
import static com.juniverse.graphics.api.Bgi.clearDevice;
import static com.juniverse.graphics.api.Bgi.closeGraph;
import static com.juniverse.graphics.api.Bgi.getMaxX;
import static com.juniverse.graphics.api.Bgi.getMaxY;
import static com.juniverse.graphics.api.Bgi.getch;
import static com.juniverse.graphics.api.Bgi.graphErrorMsg;
import static com.juniverse.graphics.api.Bgi.graphResult;
import static com.juniverse.graphics.api.Bgi.initGraph;
import static com.juniverse.graphics.api.Bgi.outTextXY;
import static com.juniverse.graphics.api.Bgi.rectangle;
import static com.juniverse.graphics.api.Bgi.setBkColor;
import static com.juniverse.graphics.api.Bgi.setColor;
import static com.juniverse.graphics.api.Bgi.setTextJustify;
import static com.juniverse.graphics.api.Bgi.setTextStyle;
import static com.juniverse.graphics.api.Bgi.setWindowScaling;
import static com.juniverse.graphics.api.Bgi.setWindowTitle;

/**
 * The test programs of SDL_bgi ({@code test/*.c}, adapted from the Borland C 3.1 library
 * reference): one small program per BGI function, ported to Java.
 * <p>
 * A menu lists the groups; choosing one shows its programs, and choosing a program runs it in
 * its own window. Every program waits for keys; ESC ends it and returns to the menu.
 * To add a program, create its method in the class of its group and add it to {@link #SAMPLES}.
 */
public final class FunctionSamples {

    /** Logger of this class. */
    private static final Logger LOG = LoggerFactory.getLogger(FunctionSamples.class);

    /** System. */
    public static final String SYSTEM = "Graphics system";
    /** Lines. */
    public static final String LINES = "Lines and pixels";
    /** Shapes. */
    public static final String SHAPES = "Shapes";
    /** Colors. */
    public static final String COLORS = "Colors and fills";
    /** Text. */
    public static final String TEXT = "Text";
    /** Screen. */
    public static final String SCREEN = "Screen, pages and images";

    /** Groups of the menu, in order. */
    public static final List<String> CATEGORIES = List.of(SYSTEM, LINES, SHAPES, COLORS, TEXT, SCREEN);

    /** Every ported program, in the order they appear in each group. */
    public static final List<FunctionSampleDto> SAMPLES = buildSamples();

    /** Key code of Escape. */
    private static final int ESC = 27;
    /** Rows per column. */
    private static final int ROWS_PER_COLUMN = 9;
    /** Column width. */
    private static final int COLUMN_WIDTH = 205;
    /** First row y. */
    private static final int FIRST_ROW_Y = 90;
    /** Row height. */
    private static final int ROW_HEIGHT = 36;
    /** Left margin. */
    private static final int LEFT_MARGIN = 24;

    /** Utility class: it is not instantiated. */
    private FunctionSamples() {
    }

    /**
     * Entry point of the program.
     *
     * @param args the args
     */
    public static void main(String[] args) {
        LOG.info("Function samples started");
        for (Optional<String> category = chooseCategory(); category.isPresent(); category = chooseCategory()) {
            runCategory(category.get());
        }
        LOG.info("Function samples closed");
    }

    /**
     * Runs the samples that the user picks from a group, until ESC is pressed.
     *
     * @param category group of samples
     */
    private static void runCategory(String category) {
        for (Optional<FunctionSampleDto> sample = chooseSample(category); sample.isPresent();
                sample = chooseSample(category)) {
            LOG.info("Running sample {}", sample.get().name());
            runSafely(sample.get());
        }
    }

    /**
     * Programs of a group, in order.
     *
     * @param category group of samples
     * @return the samples, in order
     */
    public static List<FunctionSampleDto> samplesOf(String category) {
        return SAMPLES.stream().filter(sample -> sample.category().equals(category)).toList();
    }

    /**
     * Shows the groups; returns the chosen one or empty with ESC (or if the window cannot be opened).
     *
     * @return the chosen group, or empty with ESC
     */
    public static Optional<String> chooseCategory() {
        List<String> labels = CATEGORIES.stream()
                .map(category -> category + " (" + samplesOf(category).size() + ")")
                .toList();
        String footer = Constants.PRESS_NUMBER_PREFIX + labels.size() + " to choose a group, ESC: exit";
        Optional<Integer> index = choose("Function samples", footer, labels, '1');
        return index.map(CATEGORIES::get);
    }

    /**
     * Shows the programs of a group; returns the chosen one or empty with ESC.
     *
     * @param category group of samples
     * @return the chosen sample, or empty with ESC
     */
    public static Optional<FunctionSampleDto> chooseSample(String category) {
        List<FunctionSampleDto> samples = samplesOf(category);
        List<String> labels = samples.stream().map(FunctionSampleDto::name).toList();
        Optional<Integer> index = choose(category, "Press the letter of a program, ESC: back", labels, 'a');
        return index.map(samples::get);
    }

    /**
     * Opens the menu window, draws the labels with consecutive keys starting at {@code firstKey}
     * and waits for one of them.
     *
     * @param title title to show
     * @param footer text at the bottom
     * @param labels texts of the options
     * @param firstKey key of the first option
     * @return the chosen index, or empty with ESC
     */
    private static Optional<Integer> choose(String title, String footer, List<String> labels, char firstKey) {
        initGraph(DETECT, VGA, "");
        int errorCode = graphResult();
        if (errorCode != GR_OK) {
            LOG.atError()
                    .setMessage(Constants.MENU_OPEN_FAILED_LOG)
                    .addArgument(() -> graphErrorMsg(errorCode))
                    .log();
            return Optional.empty();
        }
        try {
            setWindowTitle(Constants.WINDOW_TITLE_PREFIX + title);
            setWindowScaling(ScalingMode.KEEP_ASPECT);
            drawMenu(title, footer, labels, firstKey);
            return readChoice(labels.size(), firstKey);
        } finally {
            closeGraph();
        }
    }

    /**
     * Reads keys until a valid option number or ESC is pressed.
     *
     * @param count the count
     * @param firstKey key of the first option
     * @return the chosen option, or empty with ESC
     */
    private static Optional<Integer> readChoice(int count, char firstKey) {
        while (true) {
            int key = getch();
            if (key == ESC) {
                return Optional.empty();
            }
            if (key == 0) {
                getch();
                continue;
            }
            int index = Character.toLowerCase(key) - firstKey;
            if (index >= 0 && index < count) {
                return Optional.of(index);
            }
            LOG.debug(Constants.MENU_KEY_IGNORED_LOG, key);
        }
    }

    /**
     * Draws the options of a menu.
     *
     * @param title title to show
     * @param footer text at the bottom
     * @param labels texts of the options
     * @param firstKey key of the first option
     */
    private static void drawMenu(String title, String footer, List<String> labels, char firstKey) {
        setBkColor(BgiColor.BLUE);
        clearDevice();
        setColor(BgiColor.WHITE);
        rectangle(4, 4, getMaxX() - 4, getMaxY() - 4);
        rectangle(8, 8, getMaxX() - 8, getMaxY() - 8);

        setTextJustify(HorizontalAlignment.CENTER, VerticalAlignment.TOP);
        setTextStyle(FontName.DEFAULT, TextDirection.HORIZONTAL, 2);
        setColor(BgiColor.YELLOW);
        outTextXY(getMaxX() / 2, 24, title);
        setTextStyle(FontName.DEFAULT, TextDirection.HORIZONTAL, 1);
        setColor(BgiColor.LIGHT_CYAN);
        outTextXY(getMaxX() / 2, 56, "SDL_bgi test programs ported to Java");

        setTextJustify(HorizontalAlignment.LEFT, VerticalAlignment.TOP);
        for (int i = 0; i < labels.size(); i++) {
            int x = LEFT_MARGIN + (i / ROWS_PER_COLUMN) * COLUMN_WIDTH;
            int y = FIRST_ROW_Y + (i % ROWS_PER_COLUMN) * ROW_HEIGHT;
            setColor(BgiColor.YELLOW);
            outTextXY(x, y, "[" + (char) (firstKey + i) + "]");
            setColor(BgiColor.WHITE);
            outTextXY(x + 36, y, labels.get(i));
        }

        setTextJustify(HorizontalAlignment.CENTER, VerticalAlignment.BOTTOM);
        setColor(BgiColor.YELLOW);
        outTextXY(getMaxX() / 2, getMaxY() - 20, footer);
    }

    /**
     * Runs a program; if it fails, the error is logged and the menu continues.
     *
     * @param sample sample to run
     */
    private static void runSafely(FunctionSampleDto sample) {
        try {
            sample.body().run();
        } catch (RuntimeException e) {
            LOG.error("Sample {} failed", sample.name(), e);
            closeGraph();
        }
    }

    /**
     * Creates the registry of all the samples.
     *
     * @return the samples
     */
    private static List<FunctionSampleDto> buildSamples() {
        SystemSamples system = new SystemSamples();
        LineSamples lines = new LineSamples();
        ShapeSamples shapes = new ShapeSamples();
        ColorSamples colors = new ColorSamples();
        TextSamples text = new TextSamples();
        ScreenSamples screen = new ScreenSamples();
        return List.of(
                new FunctionSampleDto(FunctionNames.INITGRAPH, SYSTEM, system::initGraphSample),
                new FunctionSampleDto(FunctionNames.CLOSEGRAPH, SYSTEM, system::closeGraphSample),
                new FunctionSampleDto(FunctionNames.DETECTGRAPH, SYSTEM, system::detectGraphSample),
                new FunctionSampleDto(FunctionNames.GETDRIVERNAME, SYSTEM, system::getDriverNameSample),
                new FunctionSampleDto(FunctionNames.GETGRAPHMODE, SYSTEM, system::getGraphModeSample),
                new FunctionSampleDto(FunctionNames.GETMODENAME, SYSTEM, system::getModeNameSample),
                new FunctionSampleDto(FunctionNames.GETMAXMODE, SYSTEM, system::getMaxModeSample),
                new FunctionSampleDto(FunctionNames.GETMODERANGE, SYSTEM, system::getModeRangeSample),
                new FunctionSampleDto(FunctionNames.GETMAXX, SYSTEM, system::getMaxXSample),
                new FunctionSampleDto(FunctionNames.GETMAXY, SYSTEM, system::getMaxYSample),
                new FunctionSampleDto(FunctionNames.GRAPHRESULT, SYSTEM, system::graphResultSample),
                new FunctionSampleDto(FunctionNames.GRAPHERRORMSG, SYSTEM, system::graphErrorMsgSample),
                new FunctionSampleDto(FunctionNames.GRAPHDEFAULTS, SYSTEM, system::graphDefaultsSample),
                new FunctionSampleDto(FunctionNames.RESTORECRTMODE, SYSTEM, system::restoreCrtModeSample),
                new FunctionSampleDto(FunctionNames.SETGRAPHMODE, SYSTEM, system::setGraphModeSample),
                new FunctionSampleDto(FunctionNames.SETGRAPHBUFSIZE, SYSTEM, system::setGraphBufSizeSample),

                new FunctionSampleDto(FunctionNames.LINE, LINES, lines::lineSample),
                new FunctionSampleDto(FunctionNames.LINEREL, LINES, lines::lineRelSample),
                new FunctionSampleDto(FunctionNames.LINETO, LINES, lines::lineToSample),
                new FunctionSampleDto(FunctionNames.MOVETO, LINES, lines::moveToSample),
                new FunctionSampleDto(FunctionNames.MOVEREL, LINES, lines::moveRelSample),
                new FunctionSampleDto(FunctionNames.GETX, LINES, lines::getXSample),
                new FunctionSampleDto(FunctionNames.GETY, LINES, lines::getYSample),
                new FunctionSampleDto(FunctionNames.PUTPIXEL, LINES, lines::putPixelSample),
                new FunctionSampleDto(FunctionNames.GETPIXEL, LINES, lines::getPixelSample),
                new FunctionSampleDto(FunctionNames.SETLINESTYLE, LINES, lines::setLineStyleSample),
                new FunctionSampleDto(FunctionNames.GETLINESETTINGS, LINES, lines::getLineSettingsSample),
                new FunctionSampleDto(FunctionNames.SETWRITEMODE, LINES, lines::setWriteModeSample),

                new FunctionSampleDto(FunctionNames.ARC, SHAPES, shapes::arcSample),
                new FunctionSampleDto(FunctionNames.GETARCCOORDS, SHAPES, shapes::getArcCoordsSample),
                new FunctionSampleDto(FunctionNames.CIRCLE, SHAPES, shapes::circleSample),
                new FunctionSampleDto(FunctionNames.ELLIPSE, SHAPES, shapes::ellipseSample),
                new FunctionSampleDto(FunctionNames.FILLELLIPSE, SHAPES, shapes::fillEllipseSample),
                new FunctionSampleDto(FunctionNames.PIESLICE, SHAPES, shapes::pieSliceSample),
                new FunctionSampleDto(FunctionNames.SECTOR, SHAPES, shapes::sectorSample),
                new FunctionSampleDto(FunctionNames.RECTANGLE, SHAPES, shapes::rectangleSample),
                new FunctionSampleDto(FunctionNames.BAR, SHAPES, shapes::barSample),
                new FunctionSampleDto(FunctionNames.BAR3D, SHAPES, shapes::bar3dSample),
                new FunctionSampleDto(FunctionNames.DRAWPOLY, SHAPES, shapes::drawPolySample),
                new FunctionSampleDto(FunctionNames.FILLPOLY, SHAPES, shapes::fillPolySample),
                new FunctionSampleDto(FunctionNames.FLOODFILL, SHAPES, shapes::floodFillSample),

                new FunctionSampleDto(FunctionNames.SETCOLOR, COLORS, colors::setColorSample),
                new FunctionSampleDto(FunctionNames.GETCOLOR, COLORS, colors::getColorSample),
                new FunctionSampleDto(FunctionNames.GETMAXCOLOR, COLORS, colors::getMaxColorSample),
                new FunctionSampleDto(FunctionNames.SETBKCOLOR, COLORS, colors::setBkColorSample),
                new FunctionSampleDto(FunctionNames.GETBKCOLOR, COLORS, colors::getBkColorSample),
                new FunctionSampleDto(FunctionNames.SETFILLSTYLE, COLORS, colors::setFillStyleSample),
                new FunctionSampleDto(FunctionNames.GETFILLSETTINGS, COLORS, colors::getFillSettingsSample),
                new FunctionSampleDto(FunctionNames.SETFILLPATTERN, COLORS, colors::setFillPatternSample),
                new FunctionSampleDto(FunctionNames.GETFILLPATTERN, COLORS, colors::getFillPatternSample),
                new FunctionSampleDto(FunctionNames.GETDEFAULTPALETTE, COLORS, colors::getDefaultPaletteSample),
                new FunctionSampleDto(FunctionNames.GETPALETTE, COLORS, colors::getPaletteSample),
                new FunctionSampleDto(FunctionNames.GETPALETTESIZE, COLORS, colors::getPaletteSizeSample),
                new FunctionSampleDto(FunctionNames.SETPALETTE, COLORS, colors::setPaletteSample),
                new FunctionSampleDto(FunctionNames.SETALLPALETTE, COLORS, colors::setAllPaletteSample),

                new FunctionSampleDto(FunctionNames.OUTTEXT, TEXT, text::outTextSample),
                new FunctionSampleDto(FunctionNames.OUTTEXTXY, TEXT, text::outTextXYSample),
                new FunctionSampleDto(FunctionNames.SETTEXTJUSTIFY, TEXT, text::setTextJustifySample),
                new FunctionSampleDto(FunctionNames.SETTEXTSTYLE, TEXT, text::setTextStyleSample),
                new FunctionSampleDto(FunctionNames.GETTEXTSETTINGS, TEXT, text::getTextSettingsSample),
                new FunctionSampleDto(FunctionNames.SETUSERCHARSIZE, TEXT, text::setUserCharSizeSample),
                new FunctionSampleDto(FunctionNames.TEXTHEIGHT, TEXT, text::textHeightSample),
                new FunctionSampleDto(FunctionNames.TEXTWIDTH, TEXT, text::textWidthSample),
                new FunctionSampleDto(FunctionNames.INSTALLUSERFONT, TEXT, text::installUserFontSample),

                new FunctionSampleDto(FunctionNames.CLEARDEVICE, SCREEN, screen::clearDeviceSample),
                new FunctionSampleDto(FunctionNames.CLEARVIEWPORT, SCREEN, screen::clearViewportSample),
                new FunctionSampleDto(FunctionNames.SETVIEWPORT, SCREEN, screen::setViewportSample),
                new FunctionSampleDto(FunctionNames.GETVIEWSETTINGS, SCREEN, screen::getViewSettingsSample),
                new FunctionSampleDto(FunctionNames.SETACTIVEPAGE, SCREEN, screen::setActivePageSample),
                new FunctionSampleDto(FunctionNames.GETACTIVEPAGE, SCREEN, screen::getActivePageSample),
                new FunctionSampleDto(FunctionNames.SETVISUALPAGE, SCREEN, screen::setVisualPageSample),
                new FunctionSampleDto(FunctionNames.GETVISUALPAGE, SCREEN, screen::getVisualPageSample),
                new FunctionSampleDto(FunctionNames.GETASPECTRATIO, SCREEN, screen::getAspectRatioSample),
                new FunctionSampleDto(FunctionNames.SETASPECTRATIO, SCREEN, screen::setAspectRatioSample),
                new FunctionSampleDto(FunctionNames.DELAY, SCREEN, screen::delaySample),
                new FunctionSampleDto(FunctionNames.KBHIT, SCREEN, screen::kbhitSample),
                new FunctionSampleDto(FunctionNames.IMAGESIZE, SCREEN, screen::imageSizeSample),
                new FunctionSampleDto(FunctionNames.GETIMAGE, SCREEN, screen::getImageSample),
                new FunctionSampleDto(FunctionNames.PUTIMAGE, SCREEN, screen::putImageSample));
    }
}
