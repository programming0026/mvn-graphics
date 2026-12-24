package com.juniverse.graphics.api;

import com.juniverse.graphics.dto.ExtendedKeyPressedDto;
import com.juniverse.graphics.dto.KeyTypedDto;
import com.juniverse.graphics.dto.MouseButtonChangedDto;
import com.juniverse.graphics.dto.MouseMovedDto;
import com.juniverse.graphics.dto.PointDto;
import com.juniverse.graphics.dto.ResizedDto;
import com.juniverse.graphics.enums.BgiColor;
import com.juniverse.graphics.enums.ExtendedKey;
import com.juniverse.graphics.enums.FillPattern;
import com.juniverse.graphics.enums.FontName;
import com.juniverse.graphics.enums.GraphicsError;
import com.juniverse.graphics.enums.HorizontalAlignment;
import com.juniverse.graphics.enums.LineStyle;
import com.juniverse.graphics.enums.MouseButton;
import com.juniverse.graphics.enums.MouseEventKind;
import com.juniverse.graphics.enums.RasterOperation;
import com.juniverse.graphics.enums.ScalingMode;
import com.juniverse.graphics.enums.TextDirection;
import com.juniverse.graphics.enums.VerticalAlignment;
import com.juniverse.graphics.image.BgiImage;
import com.juniverse.graphics.image.ImageIoFileStore;
import com.juniverse.graphics.testing.FakePlatform;
import com.juniverse.graphics.text.FontRoutingRasterizer;
import com.juniverse.graphics.window.WindowManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Tests of the {@code Bgi} facade on top of an in-memory platform. */
public class BgiFacadeTest {

    /** Width of the test window. */
    private static final int WIDTH = 200;
    /** Height of the test window. */
    private static final int HEIGHT = 120;

    /** Folder for image files. */
    @TempDir
    private Path directory;

    /** Platform that receives the windows. */
    private FakePlatform platform;

    /** Opens a window on a fresh platform. */
    @BeforeEach
    public void setUp() {
        platform = new FakePlatform();
        Bgi.configure(new WindowManager(() -> platform, FontRoutingRasterizer.standard(), new ImageIoFileStore(),
                () -> { }, System::nanoTime));
        Bgi.initWindow(WIDTH, HEIGHT);
    }

    /** Closes every window so that the next test can reconfigure the facade. */
    @AfterEach
    public void tearDown() {
        Bgi.closeGraph();
    }

    /** The window reports its size and refuses reconfiguration while open. */
    @Test
    public void windowSizeIsReportedAndReconfigurationIsRejected() {
        assertEquals(WIDTH - 1, Bgi.getMaxX());
        assertEquals(HEIGHT - 1, Bgi.getMaxY());
        assertEquals(WIDTH, Bgi.getWindowWidth());
        assertEquals(HEIGHT, Bgi.getWindowHeight());
        assertEquals(1920, Bgi.getMaxWidth());
        assertEquals(1080, Bgi.getMaxHeight());
        assertThrows(IllegalStateException.class, () -> Bgi.configure(Bgi.windowManager()));
    }

    /** Lines move the current position and paint with the current color. */
    @Test
    public void linesMoveTheCurrentPosition() {
        Bgi.setColor(BgiColor.RED);
        Bgi.moveTo(10, 10);
        Bgi.lineTo(20, 10);
        Bgi.lineRel(0, 5);
        Bgi.moveRel(3, 2);
        Bgi.line(0, 0, 5, 0);

        assertEquals(23, Bgi.getX());
        assertEquals(17, Bgi.getY());
        assertEquals(BgiColor.RED.code(), Bgi.getColor());
        assertEquals(BgiColor.RED.code(), Bgi.getPixel(15, 10));
        assertEquals(BgiColor.RED.code(), Bgi.getPixel(3, 0));
    }

    /** Outlines paint their border and leave the inside untouched. */
    @Test
    public void outlinesPaintTheBorderOnly() {
        Bgi.setColor(BgiColor.WHITE);
        Bgi.rectangle(10, 10, 30, 30);
        Bgi.circle(60, 60, 10);
        Bgi.arc(100, 60, 0, 90, 10);
        Bgi.ellipse(140, 60, 0, 360, 15, 8);

        int white = BgiColor.WHITE.code();
        assertEquals(white, Bgi.getPixel(10, 20));
        assertEquals(white, Bgi.getPixel(70, 60));
        assertEquals(white, Bgi.getPixel(155, 60));
        assertEquals(BgiColor.BLACK.code(), Bgi.getPixel(20, 20));
        assertEquals(140, Bgi.getArcCoords().x());
    }

    /** Polylines and polygons accept interleaved coordinates or points. */
    @Test
    public void polygonsAcceptCoordinatesAndPoints() {
        Bgi.setColor(BgiColor.GREEN);
        Bgi.drawPoly(0, 0, 10, 0);
        Bgi.drawPoly(List.of(new PointDto(0, 4), new PointDto(10, 4)));
        Bgi.setFillStyle(FillPattern.SOLID, BgiColor.BLUE);
        Bgi.fillPoly(20, 20, 40, 20, 40, 40, 20, 40);
        Bgi.fillPoly(List.of(new PointDto(60, 20), new PointDto(80, 20), new PointDto(70, 40)));

        assertEquals(BgiColor.GREEN.code(), Bgi.getPixel(5, 0));
        assertEquals(BgiColor.GREEN.code(), Bgi.getPixel(5, 4));
        assertEquals(BgiColor.BLUE.code(), Bgi.getPixel(30, 30));
        assertEquals(BgiColor.BLUE.code(), Bgi.getPixel(70, 25));
        assertThrows(IllegalArgumentException.class, () -> Bgi.drawPoly(1, 2, 3));
    }

    /** Filled shapes use the fill settings. */
    @Test
    public void filledShapesUseTheFillSettings() {
        Bgi.setFillStyle(FillPattern.SOLID, BgiColor.CYAN.code());
        Bgi.bar(0, 0, 10, 10);
        Bgi.bar3d(20, 10, 30, 30, 4, true);
        Bgi.fillEllipse(60, 30, 10, 8);
        Bgi.pieSlice(100, 60, 0, 90, 20);
        Bgi.sector(150, 60, 0, 90, 20, 12);

        int cyan = BgiColor.CYAN.code();
        assertEquals(cyan, Bgi.getPixel(5, 5));
        assertEquals(cyan, Bgi.getPixel(25, 20));
        assertEquals(cyan, Bgi.getPixel(60, 30));
        assertEquals(cyan, Bgi.getPixel(105, 55));
        assertEquals(cyan, Bgi.getPixel(155, 55));
        assertEquals(FillPattern.SOLID, Bgi.getFillSettings().pattern());
    }

    /** Flood fill stops at the border color, and clearing removes the drawing. */
    @Test
    public void floodFillStopsAtTheBorderAndClearingErases() {
        Bgi.setColor(BgiColor.WHITE);
        Bgi.rectangle(10, 10, 30, 30);
        Bgi.setFillStyle(FillPattern.SOLID, BgiColor.MAGENTA);
        Bgi.floodFill(20, 20, BgiColor.WHITE);
        Bgi.floodFill(80, 80, BgiColor.WHITE.code());

        assertEquals(BgiColor.MAGENTA.code(), Bgi.getPixel(20, 20));

        Bgi.clearViewport();
        assertEquals(BgiColor.BLACK.code(), Bgi.getPixel(20, 20));
        Bgi.putPixel(1, 1, BgiColor.YELLOW);
        Bgi.clearDevice();
        assertEquals(BgiColor.BLACK.code(), Bgi.getPixel(1, 1));
    }

    /** Captured images can be pasted somewhere else. */
    @Test
    public void imagesCanBeCopiedAndPasted() {
        Bgi.putPixel(1, 1, BgiColor.YELLOW.code());
        BgiImage image = Bgi.getImage(0, 0, 3, 3);
        Bgi.putImage(50, 50, image, RasterOperation.COPY);

        assertEquals(BgiColor.YELLOW.code(), Bgi.getPixel(51, 51));
        assertEquals(BgiImage.byteSize(4, 4), Bgi.imageSize(0, 0, 3, 3));
    }

    /** Image files round trip, and failures are recorded as I/O errors. */
    @Test
    public void imageFilesRoundTripAndReportFailures() throws Exception {
        String file = directory.resolve("screen.png").toString();
        Bgi.putPixel(2, 2, BgiColor.RED);
        Bgi.writeImageFile(file);
        Bgi.clearDevice();
        Bgi.readImageFile(file);
        assertEquals(BgiColor.RED.code(), Bgi.getPixel(2, 2));

        Path broken = Files.writeString(directory.resolve("broken.png"), "not an image");
        assertThrows(UncheckedIOException.class, () -> Bgi.readImageFile(broken.toString()));
        assertEquals(GraphicsError.IO_ERROR.code(), Bgi.graphResult());

        String unreachable = directory.resolve("missing").resolve("out.png").toString();
        assertThrows(UncheckedIOException.class, () -> Bgi.writeImageFile(unreachable));
        assertEquals(GraphicsError.IO_ERROR.code(), Bgi.graphResult());
    }

    /** Line, fill, write mode and viewport settings are remembered. */
    @Test
    public void drawingSettingsAreRemembered() {
        Bgi.setLineStyle(LineStyle.DASHED, 0, Bgi.THICK_WIDTH);
        assertEquals(LineStyle.DASHED, Bgi.getLineSettings().style());

        int[] rows = {1, 2, 3, 4, 5, 6, 7, 8};
        Bgi.setFillPattern(rows, BgiColor.GREEN.code());
        assertArrayEquals(rows, Bgi.getFillPattern());
        assertEquals(FillPattern.USER, Bgi.getFillSettings().pattern());

        Bgi.setFillStyle(FillPattern.USER, BgiColor.RED);
        assertEquals(GraphicsError.ERROR.code(), Bgi.graphResult());

        Bgi.setViewport(10, 10, 50, 50, true);
        assertEquals(10, Bgi.getViewSettings().left());
        assertEquals(0, Bgi.getX());

        Bgi.setWriteMode(RasterOperation.XOR);
        Bgi.putPixel(0, 0, BgiColor.WHITE);
        Bgi.graphDefaults();
        assertEquals(0, Bgi.getViewSettings().left());
    }

    /** Background, palette and color helpers agree with each other. */
    @Test
    public void paletteChangesAreVisibleInColorValues() {
        Bgi.setBkColor(BgiColor.BLUE);
        assertEquals(BgiColor.BLUE.code(), Bgi.getBkColor());
        assertEquals(BgiColor.MAX_COLOR, Bgi.getMaxColor());

        Bgi.setRgbPalette(1, 10, 20, 30);
        assertEquals(10, Bgi.redValue(1));
        assertEquals(20, Bgi.greenValue(1));
        assertEquals(30, Bgi.blueValue(1));

        Bgi.setPalette(2, Bgi.rgb(1, 2, 3));
        assertEquals(0x010203, Bgi.convertToRgb(2));
        Bgi.setAllPalette(Bgi.getDefaultPalette());
        assertArrayEquals(Bgi.getDefaultPalette(), Bgi.getPalette());
        assertEquals(Bgi.getPaletteSize(), Bgi.getPalette().length);
        assertTrue(Bgi.isBgiColor(3));
        assertTrue(Bgi.isRgbColor(Bgi.rgb(1, 2, 3)));
        assertFalse(Bgi.isRgbColor(3));
    }

    /** Text settings and measures follow the selected font. */
    @Test
    public void textSettingsFollowTheSelectedFont() {
        Bgi.setTextStyle(FontName.DEFAULT, TextDirection.HORIZONTAL, 1);
        Bgi.setTextJustify(HorizontalAlignment.LEFT, VerticalAlignment.TOP);
        assertEquals(16, Bgi.textWidth("ab"));
        assertEquals(8, Bgi.textHeight("ab"));

        Bgi.outText("ab");
        Bgi.outTextXY(0, 20, "cd");
        assertEquals(16, Bgi.getX());

        Bgi.setUserCharSize(2, 1, 3, 1);
        Bgi.setTextStyle(FontName.DEFAULT, TextDirection.HORIZONTAL, Bgi.USER_CHAR_SIZE);
        assertEquals(128, Bgi.textWidth("ab"));
    }

    /** Pages are drawn and shown independently. */
    @Test
    public void pagesCanBeSwapped() {
        Bgi.setActivePage(1);
        assertEquals(1, Bgi.getActivePage());
        assertEquals(0, Bgi.getVisualPage());
        Bgi.swapBuffers();
        Bgi.setVisualPage(1);
        assertEquals(1, Bgi.getVisualPage());
        assertTrue(Bgi.getMaxPages() > 1);
    }

    /** Automatic refresh can be turned off and forced by hand. */
    @Test
    public void refreshCanBeControlled() {
        Bgi.setRefreshingBgi(false);
        assertFalse(Bgi.getRefreshingBgi());
        int before = platform.displays().get(0).presentCount();
        Bgi.refreshAllBgi();
        Bgi.refreshBgi(0, 0, 10, 10);

        assertEquals(before + 2, platform.displays().get(0).presentCount());
    }

    /** Several windows can be opened, selected and closed. */
    @Test
    public void windowsCanBeSelectedAndClosed() {
        int first = Bgi.getCurrentWindow();
        int second = Bgi.initWindow(100, 80, "second", 5, 5);
        assertEquals(second, Bgi.getCurrentWindow());
        Bgi.setCurrentWindow(first);
        Bgi.setWindowTitle("renamed");
        Bgi.closeGraph(second);
        int third = Bgi.initWindow(100, 80, "third", 0, 0, true, false);
        Bgi.closeGraph(Bgi.CURRENT_WINDOW);

        assertFalse(Bgi.windowManager().find(third).isPresent());
    }

    /** The graphics modes of the driver can be queried and changed. */
    @Test
    public void graphicsModesCanBeQueriedAndChanged() {
        Bgi.closeGraph();
        Bgi.initGraph(Bgi.VGA, Bgi.VGAHI, "");

        assertEquals(Bgi.VGAHI, Bgi.getGraphMode());
        assertEquals(Bgi.VGAHI, Bgi.getMaxMode());
        assertTrue(Bgi.getModeName(Bgi.VGALO).contains("640"));
        assertEquals("Invalid mode", Bgi.getModeName(99));
        assertArrayEquals(new int[]{0, 2}, Bgi.getModeRange(Bgi.VGA));
        assertArrayEquals(new int[]{-1, -1}, Bgi.getModeRange(99));
        assertEquals("EGAVGA", Bgi.getDriverName());
        assertEquals(Bgi.detectGraph().driver().code(), Bgi.VGA);

        Bgi.setGraphMode(Bgi.VGALO);
        assertEquals(199, Bgi.getMaxY());
        Bgi.setGraphMode(99);
        assertEquals(GraphicsError.INVALID_MODE.code(), Bgi.graphResult());
        Bgi.restoreCrtMode();
    }

    /** Invalid drivers and modes are reported through the error code. */
    @Test
    public void invalidDriverOrModeIsReported() {
        Bgi.closeGraph();

        Bgi.initGraph(99, 0, "");
        int driverError = Bgi.graphResult();
        Bgi.initGraph(Bgi.VGA, 99, "");

        assertEquals(GraphicsError.INVALID_DRIVER.code(), driverError);
        assertEquals(GraphicsError.INVALID_MODE.code(), Bgi.graphResult());
        assertFalse(GraphicsError.INVALID_MODE.message().isBlank());
        assertEquals(GraphicsError.INVALID_MODE.message(),
                Bgi.graphErrorMsg(GraphicsError.INVALID_MODE.code()));
        Bgi.initGraph();
    }

    /** Aspect ratio, buffer size, scaling and the error box are accepted. */
    @Test
    public void miscellaneousSettingsAreAccepted() {
        Bgi.setAspectRatio(3, 4);
        assertEquals(3, Bgi.getAspectRatio().x());
        int previous = Bgi.setGraphBufSize(8192);
        assertEquals(8192, Bgi.setGraphBufSize(previous));
        Bgi.setWindowScaling(ScalingMode.STRETCH);
        assertEquals(ScalingMode.STRETCH, Bgi.getWindowScaling());
        Bgi.showErrorBox("message");
        Bgi.delay(1);
    }

    /** Keys and resize events arrive from the platform. */
    @Test
    public void keysAndResizeEventsArrive() {
        int display = platform.displays().get(0).id();
        platform.enqueue(new KeyTypedDto(display, 'a'));
        platform.enqueue(new ExtendedKeyPressedDto(display, ExtendedKey.UP));
        platform.enqueue(new ResizedDto(display));

        assertTrue(Bgi.kbhit());
        assertEquals('a', Bgi.getch());
        assertEquals(0, Bgi.getch());
        assertEquals(ExtendedKey.UP.code(), Bgi.getch());
        assertTrue(Bgi.isResizeEvent());
        Bgi.clearResizeEvent();
        assertFalse(Bgi.isResizeEvent());
    }

    /** Mouse movement, clicks and handlers are tracked. */
    @Test
    public void mouseClicksReachTheQueueAndTheHandlers() {
        int display = platform.displays().get(0).id();
        List<PointDto> handled = new ArrayList<>();
        Bgi.registerMouseHandler(MouseEventKind.LEFT_BUTTON_DOWN, (x, y) -> handled.add(new PointDto(x, y)));
        platform.enqueue(new MouseMovedDto(display, 7, 9));
        platform.enqueue(new MouseButtonChangedDto(display, MouseButton.LEFT, true, 2, 11, 12));

        assertTrue(Bgi.isMouseClick(MouseEventKind.LEFT_BUTTON_DOUBLE_CLICK));
        assertEquals(11, Bgi.mouseX());
        assertEquals(12, Bgi.mouseY());
        assertEquals(new PointDto(11, 12), Bgi.getMouseClick(MouseEventKind.LEFT_BUTTON_DOWN));
        assertEquals(List.of(new PointDto(11, 12)), handled);

        Bgi.clearMouseClick(MouseEventKind.LEFT_BUTTON_DOUBLE_CLICK);
        Bgi.setMouseQueueStatus(MouseEventKind.MOVE, false);
        assertFalse(Bgi.isMouseClick(MouseEventKind.LEFT_BUTTON_DOUBLE_CLICK));
    }
}
