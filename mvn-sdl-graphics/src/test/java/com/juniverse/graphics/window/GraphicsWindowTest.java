package com.juniverse.graphics.window;

import com.juniverse.graphics.color.ColorCode;
import com.juniverse.graphics.dto.CloseRequestedDto;
import com.juniverse.graphics.dto.DisplaySpecDto;
import com.juniverse.graphics.dto.ExtendedKeyPressedDto;
import com.juniverse.graphics.dto.FillSettingsDto;
import com.juniverse.graphics.dto.GraphicsModeDto;
import com.juniverse.graphics.dto.KeyTypedDto;
import com.juniverse.graphics.dto.MouseButtonChangedDto;
import com.juniverse.graphics.dto.MouseMovedDto;
import com.juniverse.graphics.dto.PointDto;
import com.juniverse.graphics.dto.ResizedDto;
import com.juniverse.graphics.dto.SizeDto;
import com.juniverse.graphics.dto.ViewportDto;
import com.juniverse.graphics.dto.WindowOptionsDto;
import com.juniverse.graphics.enums.BgiColor;
import com.juniverse.graphics.enums.ExtendedKey;
import com.juniverse.graphics.enums.FillPattern;
import com.juniverse.graphics.enums.FontName;
import com.juniverse.graphics.enums.GraphicsDriver;
import com.juniverse.graphics.enums.GraphicsError;
import com.juniverse.graphics.enums.MouseButton;
import com.juniverse.graphics.enums.MouseEventKind;
import com.juniverse.graphics.enums.RasterOperation;
import com.juniverse.graphics.enums.ScalingMode;
import com.juniverse.graphics.enums.TextDirection;
import com.juniverse.graphics.exception.NoCurrentWindowException;
import com.juniverse.graphics.image.BgiImage;
import com.juniverse.graphics.image.ImageIoFileStore;
import com.juniverse.graphics.testing.FakeDisplay;
import com.juniverse.graphics.testing.FakePlatform;
import com.juniverse.graphics.text.FontRoutingRasterizer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Tests of {@code GraphicsWindow}. */
public class GraphicsWindowTest {

    /** Platform. */
    private FakePlatform platform;
    /** Manager. */
    private WindowManager manager;
    /** Window. */
    private GraphicsWindow window;
    /** Exited. */
    private boolean exited;

    /** Prepares the objects that each test uses. */
    @BeforeEach
    public void setUp() {
        platform = new FakePlatform();
        manager = new WindowManager(() -> platform, FontRoutingRasterizer.standard(), new ImageIoFileStore(),
                () -> exited = true, System::nanoTime);
        manager.openWindow(DisplaySpecDto.centeredOnScreen(200, 100, "test"), WindowOptionsDto.DEFAULT);
        window = manager.current();
    }

    /** Verifies that put pixel and get pixel use color codes. */
    @Test
    public void putPixelAndGetPixelUseColorCodes() {
        window.shapes().putPixel(10, 10, BgiColor.YELLOW.code());
        window.shapes().putPixel(11, 10, ColorCode.rgb(1, 2, 3));

        assertEquals(BgiColor.YELLOW.code(), window.shapes().getPixel(10, 10));
        assertEquals(ColorCode.rgb(1, 2, 3), window.shapes().getPixel(11, 10));
        assertEquals(BgiColor.BLACK.code(), window.shapes().getPixel(0, 0));
    }

    /** Verifies that xor rectangle drawn twice restores background. */
    @Test
    public void xorRectangleDrawnTwiceRestoresBackground() {
        window.drawingState().setWriteMode(RasterOperation.XOR);
        window.shapes().rectangle(10, 10, 50, 40);
        assertEquals(BgiColor.WHITE.code(), window.shapes().getPixel(10, 10));
        window.shapes().rectangle(10, 10, 50, 40);
        assertEquals(BgiColor.BLACK.code(), window.shapes().getPixel(10, 10));
        assertEquals(BgiColor.BLACK.code(), window.shapes().getPixel(50, 40));
    }

    /** Verifies that bar uses fill color and viewport offset. */
    @Test
    public void barUsesFillColorAndViewportOffset() {
        window.drawingState().setViewport(new ViewportDto(20, 20, 120, 80, true));
        window.drawingState().setFillSettings(new FillSettingsDto(FillPattern.SOLID, BgiColor.RED.code()));
        window.fills().bar(0, 0, 5, 5);

        assertEquals(BgiColor.RED.code(), window.shapes().getPixel(0, 0));
        window.drawingState().setViewport(ViewportDto.fullScreen(200, 100));
        assertEquals(BgiColor.RED.code(), window.shapes().getPixel(20, 20));
        assertEquals(BgiColor.BLACK.code(), window.shapes().getPixel(19, 19));
    }

    /** Verifies that flood fill fills closed circle. */
    @Test
    public void floodFillFillsClosedCircle() {
        window.shapes().circle(100, 50, 20);
        window.drawingState().setFillSettings(new FillSettingsDto(FillPattern.SOLID, BgiColor.GREEN.code()));
        window.fills().floodFill(100, 50, BgiColor.WHITE.code());

        assertEquals(BgiColor.GREEN.code(), window.shapes().getPixel(100, 50));
        assertEquals(BgiColor.BLACK.code(), window.shapes().getPixel(150, 50));
    }

    /** Verifies that line to moves current position. */
    @Test
    public void lineToMovesCurrentPosition() {
        window.lines().moveTo(5, 5);
        window.lines().lineTo(30, 5);
        window.lines().lineRel(0, 10);

        assertEquals(30, window.lines().getX());
        assertEquals(15, window.lines().getY());
        assertEquals(BgiColor.WHITE.code(), window.shapes().getPixel(20, 5));
        assertEquals(BgiColor.WHITE.code(), window.shapes().getPixel(30, 12));
    }

    /** Verifies that text draws pixels and advances position. */
    @Test
    public void textDrawsPixelsAndAdvancesPosition() {
        int width = window.text().textWidth("Hola");
        window.text().outText("Hola");

        assertTrue(width > 0);
        assertEquals(width, window.lines().getX());
        boolean anyPixel = false;
        for (int y = 0; y < window.text().textHeight("Hola"); y++) {
            for (int x = 0; x < width; x++) {
                anyPixel |= window.shapes().getPixel(x, y) == BgiColor.WHITE.code();
            }
        }
        assertTrue(anyPixel);
    }

    /** Verifies that get image and put image copy pixels. */
    @Test
    public void getImageAndPutImageCopyPixels() {
        window.shapes().putPixel(1, 1, BgiColor.CYAN.code());
        BgiImage image = window.images().getImage(0, 0, 2, 2);
        window.images().putImage(100, 50, image, RasterOperation.COPY);

        assertEquals(3, image.width());
        assertEquals(BgiColor.CYAN.code(), window.shapes().getPixel(101, 51));
    }

    /** Verifies that image files round trip. */
    @Test
    public void imageFilesRoundTrip(@TempDir Path folder) throws Exception {
        window.shapes().putPixel(3, 4, BgiColor.LIGHT_RED.code());
        Path file = folder.resolve("captura.png");
        window.images().writeImageFile(file, 0, 0, 9, 9);
        window.screen().clearDevice();
        window.images().readImageFile(file, 0, 0, Integer.MAX_VALUE, Integer.MAX_VALUE);

        assertEquals(BgiColor.LIGHT_RED.code(), window.shapes().getPixel(3, 4));
    }

    /** Verifies that swap buffers alternates pages. */
    @Test
    public void swapBuffersAlternatesPages() {
        window.swapBuffers();
        assertEquals(1, window.pages().activeIndex());
        assertEquals(0, window.pages().visualIndex());
        window.swapBuffers();
        assertEquals(0, window.pages().activeIndex());
        assertEquals(1, window.pages().visualIndex());
    }

    /** Verifies that events are routed to window. */
    @Test
    public void eventsAreRoutedToWindow() {
        int displayId = window.displayId();
        platform.enqueue(new KeyTypedDto(displayId, 'x'));
        platform.enqueue(new ExtendedKeyPressedDto(displayId, ExtendedKey.F1));
        platform.enqueue(new MouseButtonChangedDto(displayId, MouseButton.LEFT, true, 2, 4, 5));

        assertEquals('x', manager.readKey());
        assertEquals(0, manager.readKey());
        assertEquals(ExtendedKey.F1.code(), manager.readKey());
        assertEquals(new PointDto(4, 5), window.mouse().pollClick(MouseEventKind.LEFT_BUTTON_DOWN));
        assertTrue(window.mouse().hasClick(MouseEventKind.LEFT_BUTTON_DOUBLE_CLICK));
    }

    /** Verifies that closing with exit flag runs exit action. */
    @Test
    public void closingWithExitFlagRunsExitAction() {
        platform.enqueue(new CloseRequestedDto(window.displayId()));
        manager.processEvents();

        assertTrue(exited);
        assertFalse(manager.hasOpenWindows());
        assertTrue(platform.isClosed());
        assertThrows(NoCurrentWindowException.class, manager::current);
    }

    /** Verifies that drawing refreshes display when refreshing is enabled. */
    @Test
    public void drawingRefreshesDisplayWhenRefreshingIsEnabled() {
        FakeDisplay display = platform.displays().get(0);
        int before = display.presentCount();
        window.fills().fillPoly(List.of(new PointDto(0, 0), new PointDto(20, 0), new PointDto(10, 20)));
        manager.processEvents();
        assertTrue(display.presentCount() > before);

        window.setRefreshing(false);
        manager.processEvents();
        int afterDisable = display.presentCount();
        window.lines().line(0, 0, 10, 10);
        manager.processEvents();
        assertEquals(afterDisable, display.presentCount());
    }

    /** Verifies that resize is reported and forces repaint. */
    @Test
    public void resizeIsReportedAndForcesRepaint() {
        FakeDisplay display = platform.displays().get(0);
        window.setRefreshing(false);
        manager.processEvents();
        int before = display.presentCount();

        platform.enqueue(new ResizedDto(window.displayId()));
        manager.processEvents();

        assertTrue(window.isResizeEvent());
        assertTrue(display.presentCount() > before);
        window.clearResizeEvent();
        assertFalse(window.isResizeEvent());
    }

    /** Verifies that mouse outside drawing area is clamped. */
    @Test
    public void mouseOutsideDrawingAreaIsClamped() {
        platform.enqueue(new MouseMovedDto(window.displayId(), -15, 500));
        manager.processEvents();

        assertEquals(0, window.mouse().x());
        assertEquals(99, window.mouse().y());
    }

    /** Verifies that change mode recreates window with mode resolution. */
    @Test
    public void changeModeRecreatesWindowWithModeResolution() {
        GraphicsModeDto egaHigh = GraphicsDriver.EGA.mode(1).orElseThrow();
        manager.changeMode(window.id(), egaHigh);
        GraphicsWindow changed = manager.current();

        assertEquals(window.id(), changed.id());
        assertEquals(640, changed.width());
        assertEquals(350, changed.height());
        assertEquals(egaHigh, changed.graphicsMode());
        assertTrue(platform.displays().get(0).isClosed());
    }

    /** Verifies that window border uses background color and scaling mode is forwarded. */
    @Test
    public void windowBorderUsesBackgroundColorAndScalingModeIsForwarded() {
        FakeDisplay display = platform.displays().get(0);
        window.drawingState().setBackgroundColor(BgiColor.BLUE.code());
        window.refreshNow();
        assertEquals(0xFF0000A8, display.lastBorderArgb());

        window.setScalingMode(ScalingMode.STRETCH);
        assertEquals(ScalingMode.STRETCH, display.scalingMode());
        assertEquals(ScalingMode.STRETCH, window.scalingMode());
    }

    /** When a smaller window is restored, the area does not drop below the initial resolution. */
    @Test
    public void resizeModeGrowsDrawingAreaWithWindowAndKeepsDrawing() {
        FakeDisplay display = platform.displays().get(0);
        window.shapes().putPixel(5, 5, BgiColor.YELLOW.code());

        display.setOutputSize(new SizeDto(400, 300));
        platform.enqueue(new ResizedDto(window.displayId()));
        manager.processEvents();

        assertEquals(400, window.width());
        assertEquals(300, window.height());
        assertEquals(new ViewportDto(0, 0, 399, 299, false), window.drawingState().viewport());
        assertEquals(BgiColor.YELLOW.code(), window.shapes().getPixel(5, 5));
        assertEquals(new SizeDto(400, 300), display.lastPageSize());

        display.setOutputSize(new SizeDto(100, 50));
        platform.enqueue(new ResizedDto(window.displayId()));
        manager.processEvents();
        assertEquals(200, window.width());
        assertEquals(100, window.height());
        assertEquals(new SizeDto(200, 100), display.lastPageSize());
    }

    /**
     * Restoring or minimizing only shrinks the visible part: after maximizing again the
     * rectangle is still there.
     */
    @Test
    public void drawingOutsideVisibleAreaSurvivesShrinkingAndRegrowingWindow() {
        FakeDisplay display = platform.displays().get(0);
        display.setOutputSize(new SizeDto(400, 300));
        platform.enqueue(new ResizedDto(window.displayId()));
        manager.processEvents();
        window.shapes().rectangle(300, 200, 350, 250);

        display.setOutputSize(new SizeDto(0, 0));
        platform.enqueue(new ResizedDto(window.displayId()));
        manager.processEvents();
        assertEquals(200, window.width());

        display.setOutputSize(new SizeDto(400, 300));
        platform.enqueue(new ResizedDto(window.displayId()));
        manager.processEvents();
        assertEquals(400, window.width());
        assertEquals(BgiColor.WHITE.code(), window.shapes().getPixel(300, 200));
        assertEquals(BgiColor.WHITE.code(), window.shapes().getPixel(350, 250));
    }

    /** Verifies that other scaling modes keep logical resolution. */
    @Test
    public void otherScalingModesKeepLogicalResolution() {
        FakeDisplay display = platform.displays().get(0);
        window.setScalingMode(ScalingMode.KEEP_ASPECT);

        display.setOutputSize(new SizeDto(400, 300));
        platform.enqueue(new ResizedDto(window.displayId()));
        manager.processEvents();

        assertEquals(200, window.width());
        assertEquals(100, window.height());
    }

    /** Verifies that change mode with same resolution reuses window and keeps scaling. */
    @Test
    public void changeModeWithSameResolutionReusesWindowAndKeepsScaling() {
        window.setScalingMode(ScalingMode.KEEP_ASPECT);
        window.shapes().putPixel(5, 5, BgiColor.YELLOW.code());
        window.drawingState().setColor(BgiColor.RED.code());
        GraphicsModeDto sameSize = new GraphicsModeDto(GraphicsDriver.VGA, 2, "VGA", 200, 100);

        manager.changeMode(window.id(), sameSize);

        assertEquals(window, manager.current());
        assertFalse(platform.displays().get(0).isClosed());
        assertEquals(ScalingMode.KEEP_ASPECT, window.scalingMode());
        assertEquals(BgiColor.BLACK.code(), window.shapes().getPixel(5, 5));
        assertEquals(BgiColor.WHITE.code(), window.drawingState().color());
    }

    /** Verifies that global errors have priority in graph result. */
    @Test
    public void globalErrorsHavePriorityInGraphResult() {
        manager.reportError(GraphicsError.INVALID_MODE);

        assertEquals(GraphicsError.INVALID_MODE, manager.takeLastError());
        assertEquals(GraphicsError.OK, manager.takeLastError());
    }

    /** Each pixel keeps its index: one drawn later with BLUE has the new color too. */
    @Test
    public void changingAPaletteEntryRepaintsThePixelsThatUseIt() {
        window.shapes().putPixel(5, 5, BgiColor.BLUE.code());
        window.shapes().putPixel(6, 5, BgiColor.GREEN.code());

        window.changePalette(palette -> palette.setEntry(BgiColor.BLUE.code(), BgiColor.RED.code()));

        assertEquals(ColorCode.OPAQUE | BgiColor.RED.defaultRgb(), window.pages().active().get(5, 5));
        assertEquals(ColorCode.OPAQUE | BgiColor.GREEN.defaultRgb(), window.pages().active().get(6, 5));
        window.shapes().putPixel(7, 5, BgiColor.BLUE.code());
        assertEquals(window.pages().active().get(5, 5), window.pages().active().get(7, 5));
    }

    /** Verifies that replacing the whole palette repaints swapped colors. */
    @Test
    public void replacingTheWholePaletteRepaintsSwappedColors() {
        window.shapes().putPixel(1, 1, BgiColor.BLUE.code());
        window.shapes().putPixel(2, 1, BgiColor.GREEN.code());
        int[] swapped = window.drawingState().palette().entries();
        swapped[BgiColor.BLUE.code()] = BgiColor.GREEN.defaultRgb();
        swapped[BgiColor.GREEN.code()] = BgiColor.BLUE.defaultRgb();

        window.changePalette(palette -> palette.setAll(swapped));

        assertEquals(ColorCode.OPAQUE | BgiColor.GREEN.defaultRgb(), window.pages().active().get(1, 1));
        assertEquals(ColorCode.OPAQUE | BgiColor.BLUE.defaultRgb(), window.pages().active().get(2, 1));
    }

    /**
     * With blue and black sharing a color, restoring blue must not turn the black
     * background blue.
     */
    @Test
    public void aColorSharedByTwoEntriesIsNotRepainted() {
        window.shapes().putPixel(3, 3, BgiColor.BLUE.code());
        int[] original = window.drawingState().palette().entries();
        window.changePalette(palette -> palette.setEntry(BgiColor.BLUE.code(), BgiColor.BLACK.code()));
        assertEquals(ColorCode.OPAQUE, window.pages().active().get(3, 3));

        window.changePalette(palette -> palette.setAll(original));

        assertEquals(ColorCode.OPAQUE, window.pages().active().get(3, 3));
        assertEquals(ColorCode.OPAQUE, window.pages().active().get(50, 50));
    }

    /** Verifies that user char size applies to the current style until the next set text style. */
    @Test
    public void userCharSizeAppliesToTheCurrentStyleUntilTheNextSetTextStyle() {
        window.text().setTextStyle(FontName.TRIPLEX, TextDirection.HORIZONTAL, 4);
        int normal = window.text().textWidth("Norm");

        window.text().setUserCharSize(1, 3, 1, 1);
        int narrow = window.text().textWidth("Norm");
        window.text().setUserCharSize(3, 1, 1, 1);
        int wide = window.text().textWidth("Norm");
        window.text().setTextStyle(FontName.TRIPLEX, TextDirection.HORIZONTAL, 4);

        assertEquals(normal / 3, narrow, 1);
        assertEquals(normal * 3, wide, 3);
        assertEquals(normal, window.text().textWidth("Norm"));
        assertEquals(31, window.text().textHeight("Norm"));
    }

    /** Verifies that graph buffer size returns the previous value. */
    @Test
    public void graphBufferSizeReturnsThePreviousValue() {
        assertEquals(WindowManager.DEFAULT_GRAPH_BUFFER_SIZE, manager.setGraphBufferSize(1000));
        assertEquals(1000, manager.setGraphBufferSize(WindowManager.DEFAULT_GRAPH_BUFFER_SIZE));
    }
}
