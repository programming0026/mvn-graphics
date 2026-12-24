package com.juniverse.graphics.examples;

import com.juniverse.graphics.api.Bgi;
import com.juniverse.graphics.dto.KeyTypedDto;
import com.juniverse.graphics.enums.FontName;
import com.juniverse.graphics.enums.TextDirection;
import com.juniverse.graphics.examples.dto.FunctionSampleDto;
import com.juniverse.graphics.examples.functionsamples.FunctionSamples;
import com.juniverse.graphics.examples.functionsamples.TextConsole;
import com.juniverse.graphics.examples.functionsamples.TextSamples;
import com.juniverse.graphics.image.ImageIoFileStore;
import com.juniverse.graphics.testing.FakeDisplay;
import com.juniverse.graphics.testing.FakePlatform;
import com.juniverse.graphics.text.FontRoutingRasterizer;
import com.juniverse.graphics.window.WindowManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Runs every function sample on a fake platform, simulating key presses, and checks the menu.
 */
public class FunctionSamplesTest {

    /** Identifier that FakePlatform assigns to the first window. */
    private static final int FIRST_DISPLAY_ID = 1;
    /** Key code of Escape. */
    private static final int ESC = 27;
    /** Keys per sample. */
    private static final int KEYS_PER_SAMPLE = 1000;
    /** Windows per sample. */
    private static final int WINDOWS_PER_SAMPLE = 3;

    /** Directory. */
    @TempDir
    public Path directory;

    /** Restores the state after each test. */
    @AfterEach
    public void tearDown() {
        System.clearProperty(TextSamples.USER_FONT_PROPERTY);
    }

    /** Verifies that every sample runs to the end and closes its window. */
    @Test
    public void everySampleRunsToTheEndAndClosesItsWindow() {
        for (FunctionSampleDto sample : FunctionSamples.SAMPLES) {
            FakePlatform platform = configure();
            pressKeys(platform, ' ', KEYS_PER_SAMPLE);

            assertDoesNotThrow(() -> sample.body().run(), sample.name());

            assertFalse(Bgi.windowManager().hasOpenWindows(), sample.name());
            assertFalse(platform.displays().isEmpty(), sample.name());
            assertTrue(platform.displays().stream().allMatch(FakeDisplay::isClosed), sample.name());
        }
    }

    /** Verifies that escape ends a sample without exiting. */
    @Test
    public void escapeEndsASampleWithoutExiting() {
        for (FunctionSampleDto sample : FunctionSamples.SAMPLES) {
            FakePlatform platform = configure();
            pressKeys(platform, (char) ESC, 1);

            assertDoesNotThrow(() -> sample.body().run(), sample.name());

            assertFalse(Bgi.windowManager().hasOpenWindows(), sample.name());
        }
    }

    /** Verifies that install user font loads the chr file of the property. */
    @Test
    public void installUserFontLoadsTheChrFileOfTheProperty() throws IOException {
        Path file = directory.resolve("tiny.chr");
        Files.write(file, tinyChr());
        System.setProperty(TextSamples.USER_FONT_PROPERTY, file.toString());
        FakePlatform platform = configure();
        pressKeys(platform, ' ', 5);

        FunctionSampleDto sample = FunctionSamples.samplesOf(FunctionSamples.TEXT).stream()
                .filter(candidate -> candidate.name().equals("installuserfont")).findFirst().orElseThrow();

        assertDoesNotThrow(() -> sample.body().run());
        assertFalse(Bgi.windowManager().hasOpenWindows());
    }

    /** Verifies that samples are unique and every group fits in the menu. */
    @Test
    public void samplesAreUniqueAndEveryGroupFitsInTheMenu() {
        Set<String> names = new HashSet<>();
        for (FunctionSampleDto sample : FunctionSamples.SAMPLES) {
            assertTrue(names.add(sample.name()), "Duplicated sample " + sample.name());
            assertTrue(FunctionSamples.CATEGORIES.contains(sample.category()), sample.name());
        }
        for (String category : FunctionSamples.CATEGORIES) {
            int count = FunctionSamples.samplesOf(category).size();
            assertTrue(count > 0 && count <= 26, category + ": " + count);
        }
    }

    /** The expected names are those of the {@code test/*.c} programs of SDL_bgi. */
    @Test
    public void everySdlBgiTestProgramHasASample() {
        Set<String> expected = Set.of("arc", "bar", "bar3d", "circle", "cleardevice", "clearviewport", "closegraph",
                "delay", "detectgraph", "drawpoly", "ellipse", "fillellipse", "fillpoly", "floodfill",
                "getactivepage", "getarccoords", "getaspectratio", "getbkcolor", "getcolor", "getdefaultpalette",
                "getdrivername", "getfillpattern", "getfillsettings", "getgraphmode", "getimage", "getlinesettings",
                "getmaxcolor", "getmaxmode", "getmaxx", "getmaxy", "getmodename", "getmoderange", "getpalette",
                "getpalettesize", "getpixel", "gettextsettings", "getviewsettings", "getvisualpage", "getx", "gety",
                "graphdefaults", "grapherrormsg", "graphresult", "imagesize", "initgraph", "installuserfont",
                "kbhit", "line", "linerel", "lineto", "moverel", "moveto", "outtext", "outtextxy", "pieslice",
                "putimage", "putpixel", "rectangle", "restorecrtmode", "sector", "setactivepage", "setallpalette",
                "setaspectratio", "setbkcolor", "setcolor", "setfillpattern", "setfillstyle", "setgraphbufsize",
                "setgraphmode",
                "setlinestyle", "setpalette", "settextjustify", "settextstyle", "setusercharsize", "setviewport",
                "setvisualpage", "setwritemode", "textheight", "textwidth");
        Set<String> actual = new HashSet<>();
        FunctionSamples.SAMPLES.forEach(sample -> actual.add(sample.name()));

        assertEquals(expected, actual);
    }

    /** The first key, {@code x}, is not a group and is ignored. */
    @Test
    public void menuChoosesAGroupAndASample() {
        FakePlatform platform = configure();
        platform.enqueue(new KeyTypedDto(FIRST_DISPLAY_ID, 'x'));
        platform.enqueue(new KeyTypedDto(FIRST_DISPLAY_ID, '5'));

        assertEquals(Optional.of(FunctionSamples.TEXT), FunctionSamples.chooseCategory());
        assertFalse(Bgi.windowManager().hasOpenWindows());

        platform = configure();
        platform.enqueue(new KeyTypedDto(FIRST_DISPLAY_ID, 'c'));

        Optional<FunctionSampleDto> sample = FunctionSamples.chooseSample(FunctionSamples.TEXT);
        assertEquals("settextjustify", sample.orElseThrow().name());
        assertFalse(Bgi.windowManager().hasOpenWindows());
    }

    /** Verifies that menu escape goes back. */
    @Test
    public void menuEscapeGoesBack() {
        FakePlatform platform = configure();
        platform.enqueue(new KeyTypedDto(FIRST_DISPLAY_ID, ESC));
        assertTrue(FunctionSamples.chooseCategory().isEmpty());

        platform = configure();
        platform.enqueue(new KeyTypedDto(FIRST_DISPLAY_ID, ESC));
        assertTrue(FunctionSamples.chooseSample(FunctionSamples.SHAPES).isEmpty());
    }

    /** Verifies that samples that print in text mode use a console window. */
    @Test
    public void samplesThatPrintInTextModeUseAConsoleWindow() {
        assertEquals(2, windowsOpenedBy("closegraph"));
        assertEquals(1, windowsOpenedBy("detectgraph"));
        assertEquals(1, windowsOpenedBy("grapherrormsg"));
        assertEquals(1, windowsOpenedBy("restorecrtmode"));
        assertEquals(1, windowsOpenedBy("setgraphmode"));
    }

    /** Verifies that text console scrolls and wraps like the text mode. */
    @Test
    public void textConsoleScrollsAndWrapsLikeTheTextMode() {
        FakePlatform platform = configure();
        assertDoesNotThrow(() -> {
            TextConsole console = TextConsole.open("test");
            for (int line = 0; line < 40; line++) {
                console.print("line %d\n", line);
            }
            console.print("x".repeat(200));
            console.clear();
            Bgi.closeGraph();
        });
        assertEquals(1, platform.displays().size());
    }

    /** Verifies that set graph buf size returns the previous size and user char size acts at once. */
    @Test
    public void setGraphBufSizeReturnsThePreviousSizeAndUserCharSizeActsAtOnce() {
        configure();
        assertEquals(4096, Bgi.setGraphBufSize(1000));
        assertEquals(1000, Bgi.setGraphBufSize(4096));
        Bgi.initGraph(Bgi.DETECT, 0, "");
        try {
            Bgi.setTextStyle(FontName.TRIPLEX,
                    TextDirection.HORIZONTAL, 4);
            int normal = Bgi.textWidth("Norm");
            Bgi.setUserCharSize(3, 1, 1, 1);
            assertEquals(3 * normal, Bgi.textWidth("Norm"), 3);
        } finally {
            Bgi.closeGraph();
        }
    }

    /** Blacking out an entry makes the line already drawn with it disappear. */
    @Test
    public void setPaletteRepaintsWhatIsOnScreen() {
        configure();
        Bgi.initGraph(Bgi.DETECT, 0, "");
        try {
            Bgi.setColor(1);
            Bgi.line(0, 0, 50, 0);
            int before = Bgi.getPixel(10, 0);
            assertEquals(Bgi.convertToRgb(1), Bgi.convertToRgb(before));
            Bgi.setPalette(1, 0);
            assertEquals(0, Bgi.convertToRgb(Bgi.getPixel(10, 0)));
        } finally {
            Bgi.closeGraph();
        }
    }

    /** Verifies that main menu lists function samples. */
    @Test
    public void mainMenuListsFunctionSamples() {
        assertTrue(Main.EXAMPLES.stream().anyMatch(example -> example.title().equals("FunctionSamples")));
    }

    /** Number of windows a sample opens when it gets all the keys it needs. */
    private static int windowsOpenedBy(String name) {
        FakePlatform platform = configure();
        pressKeys(platform, ' ', KEYS_PER_SAMPLE);
        FunctionSampleDto sample = FunctionSamples.SAMPLES.stream()
                .filter(candidate -> candidate.name().equals(name)).findFirst().orElseThrow();
        sample.body().run();
        return platform.displays().size();
    }

    /** New platform and a clock that advances 1 ms per reading, so the delays take no real time. */
    private static FakePlatform configure() {
        FakePlatform platform = new FakePlatform();
        AtomicLong nanos = new AtomicLong();
        Bgi.configure(new WindowManager(() -> platform, FontRoutingRasterizer.standard(),
                new ImageIoFileStore(), () -> { }, () -> nanos.addAndGet(1_000_000L)));
        return platform;
    }

    /** Keys for the first windows of a sample (some open a second one, in "text mode"). */
    private static void pressKeys(FakePlatform platform, char key, int count) {
        for (int display = FIRST_DISPLAY_ID; display < FIRST_DISPLAY_ID + WINDOWS_PER_SAMPLE; display++) {
            for (int i = 0; i < count; i++) {
                platform.enqueue(new KeyTypedDto(display, key));
            }
        }
    }

    /** Minimal .CHR file: glyphs for ' ' and '!', cap height 10, descender -2. */
    private static byte[] tinyChr() {
        byte[] file = new byte[0x80 + 22 + 6];
        byte[] header = {'P', 'K', 8, 8, 'T', 'E', 'S', 'T', 13, 10, 0x1A};
        System.arraycopy(header, 0, file, 0, header.length);
        int block = 0x80;
        file[block] = '+';
        file[block + 1] = 2;
        file[block + 4] = 32;
        file[block + 5] = 22;
        file[block + 8] = 10;
        file[block + 10] = (byte) -2;
        file[block + 16 + 2] = 2;
        file[block + 16 + 4] = 3;
        file[block + 16 + 5] = 5;
        byte[] strokes = {0, 0, (byte) 0x81, 10, (byte) 0x81, (byte) 0x80};
        System.arraycopy(strokes, 0, file, block + 22, strokes.length);
        return file;
    }
}
