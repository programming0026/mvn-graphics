package com.juniverse.graphics.window;

import com.juniverse.graphics.api.Bgi;
import com.juniverse.graphics.dto.ResizedDto;
import com.juniverse.graphics.dto.SizeDto;
import com.juniverse.graphics.enums.BgiColor;
import com.juniverse.graphics.enums.GraphicsError;
import com.juniverse.graphics.enums.ScalingMode;
import com.juniverse.graphics.image.ImageIoFileStore;
import com.juniverse.graphics.testing.FakeDisplay;
import com.juniverse.graphics.testing.FakePlatform;
import com.juniverse.graphics.text.FontRoutingRasterizer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Observable behavior of the windows: refresh timing, waiting, titles, resizing and closing. */
public class WindowBehaviorTest {

    /** Nanoseconds that the fake clock advances on every reading. */
    private static final long TICK = 1_000_000L;

    /** Platform that receives the windows. */
    private FakePlatform platform;
    /** Time of the fake clock. */
    private AtomicLong nanos;

    /** Opens a window whose clock advances one millisecond per reading. */
    @BeforeEach
    public void setUp() {
        platform = new FakePlatform();
        nanos = new AtomicLong();
        Bgi.configure(new WindowManager(() -> platform, FontRoutingRasterizer.standard(), new ImageIoFileStore(),
                () -> { }, () -> nanos.addAndGet(TICK)));
        Bgi.initWindow(100, 80);
    }

    /** Closes every window. */
    @AfterEach
    public void tearDown() {
        Bgi.closeGraph();
    }

    /** Waiting lasts at least the requested time. */
    @Test
    public void delayWaitsTheRequestedTime() {
        long before = nanos.get();

        Bgi.delay(20);

        assertTrue(nanos.get() - before >= 20 * TICK);
    }

    /** Drawing many times in a row refreshes far less than once per operation. */
    @Test
    public void drawingRefreshesAtMostOncePerFrame() {
        FakeDisplay display = platform.displays().get(0);
        Bgi.delay(20);
        int before = display.presentCount();

        for (int i = 0; i < 8; i++) {
            Bgi.putPixel(i, i, BgiColor.WHITE);
        }

        assertTrue(display.presentCount() - before <= 1);
    }

    /** Titles and error boxes reach the platform. */
    @Test
    public void titlesAndErrorBoxesReachThePlatform() {
        Bgi.setWindowTitle("Title");
        Bgi.showErrorBox("Problem");

        assertEquals("Title", platform.displays().get(0).title());
        assertEquals(List.of("Problem"), platform.errorMessages());
    }

    /** Closing the current window leaves none selected, and the platform stops after the last one. */
    @Test
    public void closingTheCurrentWindowLeavesNoneSelected() {
        int first = Bgi.getCurrentWindow();
        int second = Bgi.initWindow(100, 80);
        assertTrue(second != first);

        Bgi.closeGraph(second);

        assertEquals(Bgi.NO_CURRENT_WINDOW, Bgi.getCurrentWindow());
        assertTrue(platform.displays().get(1).isClosed());
        assertFalse(platform.isClosed());
        Bgi.setCurrentWindow(first);
        Bgi.setCurrentWindow(second);
        assertEquals(first, Bgi.getCurrentWindow());
        Bgi.closeGraph(first);
        assertTrue(platform.isClosed());
        assertFalse(Bgi.windowManager().hasOpenWindows());
    }

    /** A resized window grows the drawing area, and scaled modes keep the original size. */
    @Test
    public void resizingGrowsTheDrawingAreaOnlyInResizeMode() {
        FakeDisplay display = platform.displays().get(0);
        Bgi.putPixel(5, 5, BgiColor.WHITE);
        display.setOutputSize(new SizeDto(160, 120));
        platform.enqueue(new ResizedDto(display.id()));

        assertTrue(Bgi.isResizeEvent());
        assertEquals(159, Bgi.getMaxX());
        assertEquals(119, Bgi.getMaxY());
        assertEquals(BgiColor.WHITE.code(), Bgi.getPixel(5, 5));

        Bgi.setWindowScaling(ScalingMode.STRETCH);
        display.setOutputSize(new SizeDto(300, 200));
        platform.enqueue(new ResizedDto(display.id()));
        Bgi.delay(20);
        assertEquals(159, Bgi.getMaxX());
        assertEquals(ScalingMode.STRETCH, display.scalingMode());
    }

    /** Restoring the defaults resets color, text position and automatic refresh. */
    @Test
    public void graphDefaultsRestoreTheState() {
        Bgi.setColor(BgiColor.RED);
        Bgi.moveTo(10, 10);
        Bgi.setRefreshingBgi(false);

        Bgi.graphDefaults();

        assertEquals(BgiColor.WHITE.code(), Bgi.getColor());
        assertEquals(0, Bgi.getX());
        assertTrue(Bgi.getRefreshingBgi());
    }

    /** Invalid pages are reported and leave the current ones in place. */
    @Test
    public void invalidPagesAreReported() {
        Bgi.setActivePage(99);
        int activeError = Bgi.graphResult();
        Bgi.setVisualPage(-1);

        assertTrue(activeError != GraphicsError.OK.code());
        assertTrue(Bgi.graphResult() != GraphicsError.OK.code());
        assertEquals(0, Bgi.getActivePage());
        assertEquals(0, Bgi.getVisualPage());
    }

    /** Only the visible page is refreshed when pages are selected. */
    @Test
    public void selectingThePageShownPresentsIt() {
        FakeDisplay display = platform.displays().get(0);
        Bgi.setActivePage(1);
        Bgi.delay(20);
        int before = display.presentCount();
        Bgi.putPixel(1, 1, BgiColor.WHITE);
        Bgi.delay(20);
        assertEquals(before, display.presentCount());

        Bgi.setVisualPage(1);
        Bgi.delay(20);

        assertTrue(display.presentCount() > before);
    }
}
