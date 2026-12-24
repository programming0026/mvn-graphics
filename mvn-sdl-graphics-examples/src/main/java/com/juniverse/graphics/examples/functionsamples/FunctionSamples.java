package com.juniverse.graphics.examples.functionsamples;

import com.juniverse.graphics.color.BgiColor;
import com.juniverse.graphics.examples.dto.FunctionSample;
import com.juniverse.graphics.platform.ScalingMode;
import com.juniverse.graphics.text.FontName;
import com.juniverse.graphics.text.HorizontalAlignment;
import com.juniverse.graphics.text.TextDirection;
import com.juniverse.graphics.text.VerticalAlignment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;

import static com.juniverse.graphics.api.Bgi.*;

/**
 * The test programs of SDL_bgi ({@code test/*.c}, adapted from the Borland C 3.1 library
 * reference): one small program per BGI function, ported to Java.
 * <p>
 * A menu lists the groups; choosing one shows its programs, and choosing a program runs it in
 * its own window. Every program waits for keys; ESC ends it and returns to the menu.
 * To add a program, create its method in the class of its group and add it to {@link #SAMPLES}.
 */
public final class FunctionSamples {

    private static final Logger LOG = LoggerFactory.getLogger(FunctionSamples.class);

    public static final String SYSTEM = "Graphics system";
    public static final String LINES = "Lines and pixels";
    public static final String SHAPES = "Shapes";
    public static final String COLORS = "Colors and fills";
    public static final String TEXT = "Text";
    public static final String SCREEN = "Screen, pages and images";

    /** Groups of the menu, in order. */
    public static final List<String> CATEGORIES = List.of(SYSTEM, LINES, SHAPES, COLORS, TEXT, SCREEN);

    /** Every ported program, in the order they appear in each group. */
    public static final List<FunctionSample> SAMPLES = buildSamples();

    private static final int ESC = 27;
    private static final int ROWS_PER_COLUMN = 9;
    private static final int COLUMN_WIDTH = 205;
    private static final int FIRST_ROW_Y = 90;
    private static final int ROW_HEIGHT = 36;
    private static final int LEFT_MARGIN = 24;

    private FunctionSamples() {
    }

    public static void main(String[] args) {
        LOG.info("Function samples started");
        Optional<String> category;
        while ((category = chooseCategory()).isPresent()) {
            Optional<FunctionSample> sample;
            while ((sample = chooseSample(category.get())).isPresent()) {
                LOG.info("Running sample {}", sample.get().name());
                runSafely(sample.get());
            }
        }
        LOG.info("Function samples closed");
    }

    /** Programs of a group, in order. */
    public static List<FunctionSample> samplesOf(String category) {
        return SAMPLES.stream().filter(sample -> sample.category().equals(category)).toList();
    }

    /** Shows the groups; returns the chosen one or empty with ESC (or if the window cannot be opened). */
    public static Optional<String> chooseCategory() {
        List<String> labels = CATEGORIES.stream()
                .map(category -> category + " (" + samplesOf(category).size() + ")")
                .toList();
        Optional<Integer> index = choose("Function samples", "Press 1-" + labels.size() + " to choose a group, ESC: exit",
                labels, '1');
        return index.map(CATEGORIES::get);
    }

    /** Shows the programs of a group; returns the chosen one or empty with ESC. */
    public static Optional<FunctionSample> chooseSample(String category) {
        List<FunctionSample> samples = samplesOf(category);
        List<String> labels = samples.stream().map(FunctionSample::name).toList();
        Optional<Integer> index = choose(category, "Press the letter of a program, ESC: back", labels, 'a');
        return index.map(samples::get);
    }

    /**
     * Opens the menu window, draws the labels with consecutive keys starting at {@code firstKey}
     * and waits for one of them.
     */
    private static Optional<Integer> choose(String title, String footer, List<String> labels, char firstKey) {
        initGraph(DETECT, VGA, "");
        int errorCode = graphResult();
        if (errorCode != GR_OK) {
            LOG.atError()
                    .setMessage("Could not open the menu: {}")
                    .addArgument(() -> graphErrorMsg(errorCode))
                    .log();
            return Optional.empty();
        }
        try {
            setWindowTitle("SDL Graphics - " + title);
            setWindowScaling(ScalingMode.KEEP_ASPECT);
            drawMenu(title, footer, labels, firstKey);
            return readChoice(labels.size(), firstKey);
        } finally {
            closeGraph();
        }
    }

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
            LOG.debug("Ignored key in menu: {}", key);
        }
    }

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

    /** Runs a program; if it fails, the error is logged and the menu continues. */
    private static void runSafely(FunctionSample sample) {
        try {
            sample.body().run();
        } catch (RuntimeException e) {
            LOG.error("Sample {} failed", sample.name(), e);
            closeGraph();
        }
    }

    private static List<FunctionSample> buildSamples() {
        SystemSamples system = new SystemSamples();
        LineSamples lines = new LineSamples();
        ShapeSamples shapes = new ShapeSamples();
        ColorSamples colors = new ColorSamples();
        TextSamples text = new TextSamples();
        ScreenSamples screen = new ScreenSamples();
        return List.of(
                new FunctionSample("initgraph", SYSTEM, system::initGraphSample),
                new FunctionSample("closegraph", SYSTEM, system::closeGraphSample),
                new FunctionSample("detectgraph", SYSTEM, system::detectGraphSample),
                new FunctionSample("getdrivername", SYSTEM, system::getDriverNameSample),
                new FunctionSample("getgraphmode", SYSTEM, system::getGraphModeSample),
                new FunctionSample("getmodename", SYSTEM, system::getModeNameSample),
                new FunctionSample("getmaxmode", SYSTEM, system::getMaxModeSample),
                new FunctionSample("getmoderange", SYSTEM, system::getModeRangeSample),
                new FunctionSample("getmaxx", SYSTEM, system::getMaxXSample),
                new FunctionSample("getmaxy", SYSTEM, system::getMaxYSample),
                new FunctionSample("graphresult", SYSTEM, system::graphResultSample),
                new FunctionSample("grapherrormsg", SYSTEM, system::graphErrorMsgSample),
                new FunctionSample("graphdefaults", SYSTEM, system::graphDefaultsSample),
                new FunctionSample("restorecrtmode", SYSTEM, system::restoreCrtModeSample),
                new FunctionSample("setgraphmode", SYSTEM, system::setGraphModeSample),
                new FunctionSample("setgraphbufsize", SYSTEM, system::setGraphBufSizeSample),

                new FunctionSample("line", LINES, lines::lineSample),
                new FunctionSample("linerel", LINES, lines::lineRelSample),
                new FunctionSample("lineto", LINES, lines::lineToSample),
                new FunctionSample("moveto", LINES, lines::moveToSample),
                new FunctionSample("moverel", LINES, lines::moveRelSample),
                new FunctionSample("getx", LINES, lines::getXSample),
                new FunctionSample("gety", LINES, lines::getYSample),
                new FunctionSample("putpixel", LINES, lines::putPixelSample),
                new FunctionSample("getpixel", LINES, lines::getPixelSample),
                new FunctionSample("setlinestyle", LINES, lines::setLineStyleSample),
                new FunctionSample("getlinesettings", LINES, lines::getLineSettingsSample),
                new FunctionSample("setwritemode", LINES, lines::setWriteModeSample),

                new FunctionSample("arc", SHAPES, shapes::arcSample),
                new FunctionSample("getarccoords", SHAPES, shapes::getArcCoordsSample),
                new FunctionSample("circle", SHAPES, shapes::circleSample),
                new FunctionSample("ellipse", SHAPES, shapes::ellipseSample),
                new FunctionSample("fillellipse", SHAPES, shapes::fillEllipseSample),
                new FunctionSample("pieslice", SHAPES, shapes::pieSliceSample),
                new FunctionSample("sector", SHAPES, shapes::sectorSample),
                new FunctionSample("rectangle", SHAPES, shapes::rectangleSample),
                new FunctionSample("bar", SHAPES, shapes::barSample),
                new FunctionSample("bar3d", SHAPES, shapes::bar3dSample),
                new FunctionSample("drawpoly", SHAPES, shapes::drawPolySample),
                new FunctionSample("fillpoly", SHAPES, shapes::fillPolySample),
                new FunctionSample("floodfill", SHAPES, shapes::floodFillSample),

                new FunctionSample("setcolor", COLORS, colors::setColorSample),
                new FunctionSample("getcolor", COLORS, colors::getColorSample),
                new FunctionSample("getmaxcolor", COLORS, colors::getMaxColorSample),
                new FunctionSample("setbkcolor", COLORS, colors::setBkColorSample),
                new FunctionSample("getbkcolor", COLORS, colors::getBkColorSample),
                new FunctionSample("setfillstyle", COLORS, colors::setFillStyleSample),
                new FunctionSample("getfillsettings", COLORS, colors::getFillSettingsSample),
                new FunctionSample("setfillpattern", COLORS, colors::setFillPatternSample),
                new FunctionSample("getfillpattern", COLORS, colors::getFillPatternSample),
                new FunctionSample("getdefaultpalette", COLORS, colors::getDefaultPaletteSample),
                new FunctionSample("getpalette", COLORS, colors::getPaletteSample),
                new FunctionSample("getpalettesize", COLORS, colors::getPaletteSizeSample),
                new FunctionSample("setpalette", COLORS, colors::setPaletteSample),
                new FunctionSample("setallpalette", COLORS, colors::setAllPaletteSample),

                new FunctionSample("outtext", TEXT, text::outTextSample),
                new FunctionSample("outtextxy", TEXT, text::outTextXYSample),
                new FunctionSample("settextjustify", TEXT, text::setTextJustifySample),
                new FunctionSample("settextstyle", TEXT, text::setTextStyleSample),
                new FunctionSample("gettextsettings", TEXT, text::getTextSettingsSample),
                new FunctionSample("setusercharsize", TEXT, text::setUserCharSizeSample),
                new FunctionSample("textheight", TEXT, text::textHeightSample),
                new FunctionSample("textwidth", TEXT, text::textWidthSample),
                new FunctionSample("installuserfont", TEXT, text::installUserFontSample),

                new FunctionSample("cleardevice", SCREEN, screen::clearDeviceSample),
                new FunctionSample("clearviewport", SCREEN, screen::clearViewportSample),
                new FunctionSample("setviewport", SCREEN, screen::setViewportSample),
                new FunctionSample("getviewsettings", SCREEN, screen::getViewSettingsSample),
                new FunctionSample("setactivepage", SCREEN, screen::setActivePageSample),
                new FunctionSample("getactivepage", SCREEN, screen::getActivePageSample),
                new FunctionSample("setvisualpage", SCREEN, screen::setVisualPageSample),
                new FunctionSample("getvisualpage", SCREEN, screen::getVisualPageSample),
                new FunctionSample("getaspectratio", SCREEN, screen::getAspectRatioSample),
                new FunctionSample("setaspectratio", SCREEN, screen::setAspectRatioSample),
                new FunctionSample("delay", SCREEN, screen::delaySample),
                new FunctionSample("kbhit", SCREEN, screen::kbhitSample),
                new FunctionSample("imagesize", SCREEN, screen::imageSizeSample),
                new FunctionSample("getimage", SCREEN, screen::getImageSample),
                new FunctionSample("putimage", SCREEN, screen::putImageSample));
    }
}
