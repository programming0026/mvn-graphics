package com.juniverse.graphics.examples;

import com.juniverse.graphics.api.Bgi;
import com.juniverse.graphics.dto.InputEvent;
import com.juniverse.graphics.examples.dto.FunctionSample;
import com.juniverse.graphics.examples.functionsamples.FunctionSamples;
import com.juniverse.graphics.examples.functionsamples.TextConsole;
import com.juniverse.graphics.examples.functionsamples.TextSamples;
import com.juniverse.graphics.image.ImageIoFileStore;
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
    private static final int ESC = 27;
    private static final int KEYS_PER_SAMPLE = 1000;
    private static final int WINDOWS_PER_SAMPLE = 3;

    @TempDir
    public Path directory;

    @AfterEach
    public void tearDown() {
        System.clearProperty(TextSamples.USER_FONT_PROPERTY);
    }

    @Test
    public void everySampleRunsToTheEndAndClosesItsWindow() {
        for (FunctionSample sample : FunctionSamples.SAMPLES) {
            FakePlatform platform = configure();
            pressKeys(platform, ' ', KEYS_PER_SAMPLE);

            assertDoesNotThrow(() -> sample.body().run(), sample.name());

            assertFalse(Bgi.windowManager().hasOpenWindows(), sample.name());
            assertFalse(platform.displays().isEmpty(), sample.name());
            assertTrue(platform.displays().stream().allMatch(FakePlatform.FakeDisplay::isClosed), sample.name());
        }
    }

    @Test
    public void escapeEndsASampleWithoutExiting() {
        for (FunctionSample sample : FunctionSamples.SAMPLES) {
            FakePlatform platform = configure();
            pressKeys(platform, (char) ESC, 1);

            assertDoesNotThrow(() -> sample.body().run(), sample.name());

            assertFalse(Bgi.windowManager().hasOpenWindows(), sample.name());
        }
    }

    @Test
    public void installUserFontLoadsTheChrFileOfTheProperty() throws IOException {
        Path file = directory.resolve("tiny.chr");
        Files.write(file, tinyChr());
        System.setProperty(TextSamples.USER_FONT_PROPERTY, file.toString());
        FakePlatform platform = configure();
        pressKeys(platform, ' ', 5);

        FunctionSample sample = FunctionSamples.samplesOf(FunctionSamples.TEXT).stream()
                .filter(candidate -> candidate.name().equals("installuserfont")).findFirst().orElseThrow();

        assertDoesNotThrow(() -> sample.body().run());
        assertFalse(Bgi.windowManager().hasOpenWindows());
    }

    @Test
    public void samplesAreUniqueAndEveryGroupFitsInTheMenu() {
        Set<String> names = new HashSet<>();
        for (FunctionSample sample : FunctionSamples.SAMPLES) {
            assertTrue(names.add(sample.name()), "Duplicated sample " + sample.name());
            assertTrue(FunctionSamples.CATEGORIES.contains(sample.category()), sample.name());
        }
        for (String category : FunctionSamples.CATEGORIES) {
            int count = FunctionSamples.samplesOf(category).size();
            assertTrue(count > 0 && count <= 26, category + ": " + count);
        }
    }

    @Test
    public void everySdlBgiTestProgramHasASample() {
        // test/*.c of SDL_bgi
        Set<String> expected = Set.of("arc", "bar", "bar3d", "circle", "cleardevice", "clearviewport", "closegraph",
                "delay", "detectgraph", "drawpoly", "ellipse", "fillellipse", "fillpoly", "floodfill",
                "getactivepage", "getarccoords", "getaspectratio", "getbkcolor", "getcolor", "getdefaultpalette",
                "getdrivername", "getfillpattern", "getfillsettings", "getgraphmode", "getimage", "getlinesettings",
                "getmaxcolor", "getmaxmode", "getmaxx", "getmaxy", "getmodename", "getmoderange", "getpalette",
                "getpalettesize", "getpixel", "gettextsettings", "getviewsettings", "getvisualpage", "getx", "gety",
                "graphdefaults", "grapherrormsg", "graphresult", "imagesize", "initgraph", "installuserfont",
                "kbhit", "line", "linerel", "lineto", "moverel", "moveto", "outtext", "outtextxy", "pieslice",
                "putimage", "putpixel", "rectangle", "restorecrtmode", "sector", "setactivepage", "setallpalette",
                "setaspectratio", "setbkcolor", "setcolor", "setfillpattern", "setfillstyle", "setgraphbufsize", "setgraphmode",
                "setlinestyle", "setpalette", "settextjustify", "settextstyle", "setusercharsize", "setviewport",
                "setvisualpage", "setwritemode", "textheight", "textwidth");
        Set<String> actual = new HashSet<>();
        FunctionSamples.SAMPLES.forEach(sample -> actual.add(sample.name()));

        assertEquals(expected, actual);
    }

    @Test
    public void menuChoosesAGroupAndASample() {
        FakePlatform platform = configure();
        platform.enqueue(new InputEvent.KeyTyped(FIRST_DISPLAY_ID, 'x'));   // not a group: ignored
        platform.enqueue(new InputEvent.KeyTyped(FIRST_DISPLAY_ID, '5'));

        assertEquals(Optional.of(FunctionSamples.TEXT), FunctionSamples.chooseCategory());
        assertFalse(Bgi.windowManager().hasOpenWindows());

        platform = configure();
        platform.enqueue(new InputEvent.KeyTyped(FIRST_DISPLAY_ID, 'c'));

        Optional<FunctionSample> sample = FunctionSamples.chooseSample(FunctionSamples.TEXT);
        assertEquals("settextjustify", sample.orElseThrow().name());
        assertFalse(Bgi.windowManager().hasOpenWindows());
    }

    @Test
    public void menuEscapeGoesBack() {
        FakePlatform platform = configure();
        platform.enqueue(new InputEvent.KeyTyped(FIRST_DISPLAY_ID, ESC));
        assertTrue(FunctionSamples.chooseCategory().isEmpty());

        platform = configure();
        platform.enqueue(new InputEvent.KeyTyped(FIRST_DISPLAY_ID, ESC));
        assertTrue(FunctionSamples.chooseSample(FunctionSamples.SHAPES).isEmpty());
    }

    @Test
    public void samplesThatPrintInTextModeUseAConsoleWindow() {
        assertEquals(2, windowsOpenedBy("closegraph"));
        assertEquals(1, windowsOpenedBy("detectgraph"));
        assertEquals(1, windowsOpenedBy("grapherrormsg"));
        assertEquals(1, windowsOpenedBy("restorecrtmode"));
        assertEquals(1, windowsOpenedBy("setgraphmode"));
    }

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

    @Test
    public void setGraphBufSizeReturnsThePreviousSizeAndUserCharSizeActsAtOnce() {
        configure();
        assertEquals(4096, Bgi.setGraphBufSize(1000));
        assertEquals(1000, Bgi.setGraphBufSize(4096));
        Bgi.initGraph(Bgi.DETECT, 0, "");
        try {
            Bgi.setTextStyle(com.juniverse.graphics.text.FontName.TRIPLEX,
                    com.juniverse.graphics.text.TextDirection.HORIZONTAL, 4);
            int normal = Bgi.textWidth("Norm");
            Bgi.setUserCharSize(3, 1, 1, 1);
            assertEquals(3 * normal, Bgi.textWidth("Norm"), 3);
        } finally {
            Bgi.closeGraph();
        }
    }

    @Test
    public void setPaletteRepaintsWhatIsOnScreen() {
        configure();
        Bgi.initGraph(Bgi.DETECT, 0, "");
        try {
            Bgi.setColor(1);
            Bgi.line(0, 0, 50, 0);
            int before = Bgi.getPixel(10, 0);
            assertEquals(Bgi.convertToRgb(1), Bgi.convertToRgb(before));
            Bgi.setPalette(1, 0);   // blackout: the line already drawn disappears
            assertEquals(0, Bgi.convertToRgb(Bgi.getPixel(10, 0)));
        } finally {
            Bgi.closeGraph();
        }
    }

    @Test
    public void mainMenuListsFunctionSamples() {
        assertTrue(Main.EXAMPLES.stream().anyMatch(example -> example.title().equals("FunctionSamples")));
    }

    /** Number of windows a sample opens when it gets all the keys it needs. */
    private static int windowsOpenedBy(String name) {
        FakePlatform platform = configure();
        pressKeys(platform, ' ', KEYS_PER_SAMPLE);
        FunctionSample sample = FunctionSamples.SAMPLES.stream()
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
                platform.enqueue(new InputEvent.KeyTyped(display, key));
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
