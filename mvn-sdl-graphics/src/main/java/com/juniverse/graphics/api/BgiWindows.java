package com.juniverse.graphics.api;

import com.juniverse.graphics.driver.ModeResolver;
import com.juniverse.graphics.dto.AspectRatioDto;
import com.juniverse.graphics.dto.DisplaySpecDto;
import com.juniverse.graphics.dto.FailedModeDto;
import com.juniverse.graphics.dto.GraphicsModeDto;
import com.juniverse.graphics.dto.ResolvedModeDto;
import com.juniverse.graphics.dto.WindowOptionsDto;
import com.juniverse.graphics.enums.GraphicsDriver;
import com.juniverse.graphics.enums.GraphicsError;
import com.juniverse.graphics.enums.ScalingMode;

/**
 * Window creation, graphics modes, dimensions and general control of the
 * {@link Bgi} facade.
 */
public class BgiWindows extends BgiContext {

    /** Default title. */
    private static final String DEFAULT_TITLE = "Windows BGI";

    /** Only the facade classes extend this one. */
    protected BgiWindows() {
    }

    /**
     * Initializes the graphics mode as in Borland:
     * <pre>{@code
     * int gd = DETECT, gm = VGA;
     * initGraph(gd, gm, "");
     * }</pre>
     * With {@link #DETECT} the mode is ignored and VGA/VGAHI (640x480) is used. With
     * a specific driver a window is opened with the mode's resolution
     * (for example {@code initGraph(VGA, VGAMED, "")} opens 640x350). The path
     * of the drivers is ignored: no .BGI files are needed.
     * <p>
     * If the driver or the mode are not valid no window is opened and
     * {@link #graphResult()} returns the error code.
     *
     * @param graphDriver graphics driver number
     * @param graphMode graphics mode number
     * @param pathToDriver folder of the BGI drivers, ignored
     */
    public static void initGraph(int graphDriver, int graphMode, String pathToDriver) {
        switch (ModeResolver.resolve(graphDriver, graphMode)) {
            case ResolvedModeDto resolved -> openGraphMode(resolved.mode());
            case FailedModeDto failed -> windowManager().reportError(switch (failed.reason()) {
                case INVALID_DRIVER -> GraphicsError.INVALID_DRIVER;
                case INVALID_MODE -> GraphicsError.INVALID_MODE;
            });
        }
    }

    /** Equivalent to {@code initGraph(DETECT, 0, "")}: opens a 640x480 VGA window. */
    public static void initGraph() {
        initGraph(DETECT, 0, "");
    }

    /**
     * Same as the BGI function {@code opengraphmode}.
     *
     * @param mode mode to apply
     */
    private static void openGraphMode(GraphicsModeDto mode) {
        DisplaySpecDto spec = DisplaySpecDto.centeredOnScreen(mode.width(), mode.height(), DEFAULT_TITLE);
        windowManager().openWindow(spec, WindowOptionsDto.DEFAULT, mode);
    }

    /**
     * Driver and mode that autodetection would choose (equivalent to {@code detectgraph}).
     *
     * @return the graphics mode
     */
    public static GraphicsModeDto detectGraph() {
        return ModeResolver.DETECTED;
    }

    /**
     * Number of the current graphics mode (equivalent to {@code getgraphmode}).
     *
     * @return the mode number
     */
    public static int getGraphMode() {
        return window().graphicsMode().number();
    }

    /**
     * Highest mode number of the current driver (equivalent to {@code getmaxmode}).
     *
     * @return the mode number
     */
    public static int getMaxMode() {
        return window().graphicsMode().driver().highestModeNumber();
    }

    /**
     * Description of a mode of the current driver (equivalent to {@code getmodename}).
     *
     * @param modeNumber number of the mode
     * @return the description
     */
    public static String getModeName(int modeNumber) {
        GraphicsDriver driver = window().graphicsMode().driver();
        return driver.mode(modeNumber).map(GraphicsModeDto::description).orElse("Invalid mode");
    }

    /**
     * Mode range of a driver (equivalent to {@code getmoderange}).
     *
     * @return {@code {lowestMode, highestMode}}, or {@code {-1, -1}} if the driver does not exist
     * @param graphDriver graphics driver number
     */
    public static int[] getModeRange(int graphDriver) {
        return GraphicsDriver.fromCode(graphDriver)
                .map(driver -> new int[]{driver.lowestModeNumber(), driver.highestModeNumber()})
                .orElse(new int[]{-1, -1});
    }

    /**
     * Changes the graphics mode of the current window (equivalent to {@code setgraphmode}):
     * the window adopts the mode's resolution, is cleared and goes back to the default
     * values.
     *
     * @param graphMode graphics mode number
     */
    public static void setGraphMode(int graphMode) {
        GraphicsDriver driver = window().graphicsMode().driver();
        driver.mode(graphMode).ifPresentOrElse(
                mode -> windowManager().changeMode(windowManager().currentId(), mode),
                () -> window().reportError(GraphicsError.INVALID_MODE));
    }

    /**
     * In BGI this returns to text mode. Here there is no text mode, so the graphics
     * window stays open; it is kept for compatibility.
     */
    public static void restoreCrtMode() {
        windowManager().processEvents();
    }

    /**
     * Opens a graphics window.
     *
     * @param width width in pixels
     * @param height height in pixels
     * @return the identifier of the window
     */
    public static int initWindow(int width, int height) {
        return initWindow(width, height, DEFAULT_TITLE);
    }

    /**
     * Opens a graphics window.
     *
     * @param width width in pixels
     * @param height height in pixels
     * @param title title to show
     * @return the identifier of the window
     */
    public static int initWindow(int width, int height, String title) {
        return openWindow(DisplaySpecDto.centeredOnScreen(width, height, title), WindowOptionsDto.DEFAULT);
    }

    /**
     * Opens a graphics window.
     *
     * @param width width in pixels
     * @param height height in pixels
     * @param title title to show
     * @param left left edge, inclusive
     * @param top top edge, inclusive
     * @return the identifier of the window
     */
    public static int initWindow(int width, int height, String title, int left, int top) {
        return openWindow(new DisplaySpecDto(width, height, title, left, top), WindowOptionsDto.DEFAULT);
    }

    /**
     * Opens a graphics window (equivalent to {@code initwindow}).
     *
     * @param doubleBuffer if true, drawing goes to page 1 and page 0 is displayed
     * @param closeFlag    if true, closing the window terminates the program
     * @return window identifier
     * @param width width in pixels
     * @param height height in pixels
     * @param title title to show
     * @param left left edge, inclusive
     * @param top top edge, inclusive
     */
    public static int initWindow(int width, int height, String title, int left, int top,
                                 boolean doubleBuffer, boolean closeFlag) {
        return openWindow(new DisplaySpecDto(width, height, title, left, top),
                new WindowOptionsDto(doubleBuffer, closeFlag));
    }

    /**
     * Opens a window and makes it current.
     *
     * @param spec parameters of the window
     * @param options options to apply
     * @return the identifier of the window
     */
    private static int openWindow(DisplaySpecDto spec, WindowOptionsDto options) {
        return windowManager().openWindow(spec, options);
    }

    /** Closes all windows. */
    public static void closeGraph() {
        closeGraph(ALL_WINDOWS);
    }

    /**
     * Closes one window, the current one ({@link #CURRENT_WINDOW}) or all of them ({@link #ALL_WINDOWS}).
     *
     * @param windowId identifier of the window
     */
    public static void closeGraph(int windowId) {
        switch (windowId) {
            case ALL_WINDOWS -> windowManager().closeAll();
            case CURRENT_WINDOW -> windowManager().close(windowManager().currentId());
            default -> windowManager().close(windowId);
        }
    }

    /**
     * Same as the BGI function {@code getcurrentwindow}.
     *
     * @return the current window
     */
    public static int getCurrentWindow() {
        return windowManager().currentId();
    }

    /**
     * Same as the BGI function {@code setcurrentwindow}.
     *
     * @param windowId identifier of the window
     */
    public static void setCurrentWindow(int windowId) {
        windowManager().setCurrent(windowId);
    }

    /**
     * Changes the title of the current window.
     *
     * @param title title to show
     */
    public static void setWindowTitle(String title) {
        window().setTitle(title);
    }

    /** Same as the BGI function {@code graphdefaults}. */
    public static void graphDefaults() {
        window().graphDefaults();
    }

    /**
     * Returns and resets the code of the last error (equivalent to {@code graphresult}).
     *
     * @return the error code
     */
    public static int graphResult() {
        return windowManager().takeLastError().code();
    }

    /**
     * Same as the BGI function {@code grapherrormsg}.
     *
     * @param errorCode BGI error code
     * @return the error message
     */
    public static String graphErrorMsg(int errorCode) {
        return GraphicsError.fromCode(errorCode).message();
    }

    /**
     * Name of the current driver (for example "EGAVGA"), as in Borland.
     *
     * @return the name
     */
    public static String getDriverName() {
        return window().graphicsMode().driver().fileName();
    }

    /**
     * Same as the BGI function {@code getaspectratio}.
     *
     * @return the aspect ratio
     */
    public static AspectRatioDto getAspectRatio() {
        return state().aspectRatio();
    }

    /**
     * Same as the BGI function {@code setaspectratio}.
     *
     * @param xAspect horizontal aspect
     * @param yAspect vertical aspect
     */
    public static void setAspectRatio(int xAspect, int yAspect) {
        state().setAspectRatio(new AspectRatioDto(xAspect, yAspect));
    }

    /**
     * {@code setgraphbufsize}: sets the size of the internal graphics buffer and returns the previous
     * one (4096 at first). It must be called before {@code initgraph}. There is no such buffer here, so
     * the value is only remembered.
     *
     * @param bufferSize size in bytes
     * @return the previous size
     */
    public static int setGraphBufSize(int bufferSize) {
        return windowManager().setGraphBufferSize(bufferSize);
    }

    /**
     * Same as the BGI function {@code showerrorbox}.
     *
     * @param message message to show
     */
    public static void showErrorBox(String message) {
        windowManager().showError(message);
    }

    /**
     * Waits the given milliseconds without freezing the window.
     *
     * @param milliseconds time to wait
     */
    public static void delay(int milliseconds) {
        windowManager().delay(milliseconds);
    }

    /**
     * Same as the BGI function {@code getmaxx}.
     *
     * @return the max x
     */
    public static int getMaxX() {
        return window().width() - 1;
    }

    /**
     * Same as the BGI function {@code getmaxy}.
     *
     * @return the max y
     */
    public static int getMaxY() {
        return window().height() - 1;
    }

    /**
     * Same as the BGI function {@code getwindowwidth}.
     *
     * @return the window width
     */
    public static int getWindowWidth() {
        return window().width();
    }

    /**
     * Same as the BGI function {@code getwindowheight}.
     *
     * @return the window height
     */
    public static int getWindowHeight() {
        return window().height();
    }

    /**
     * Width of the main screen.
     *
     * @return the width in pixels
     */
    public static int getMaxWidth() {
        return windowManager().screenSize().width();
    }

    /**
     * Height of the main screen.
     *
     * @return the height in pixels
     */
    public static int getMaxHeight() {
        return windowManager().screenSize().height();
    }

    /**
     * Tells whether the user resized the window (equivalent to {@code isresizeevent}).
     *
     * @return {@code true} if it was resized
     */
    public static boolean isResizeEvent() {
        windowManager().processEvents();
        return window().isResizeEvent();
    }

    /** Same as the BGI function {@code clearresizeevent}. */
    public static void clearResizeEvent() {
        window().clearResizeEvent();
    }

    /**
     * Defines how the drawing adapts when the window is maximized or resized:
     * {@link ScalingMode#KEEP_ASPECT} (default, keeps the
     * aspect ratio and fills the rest with the background color) or
     * {@link ScalingMode#STRETCH} (covers the whole window, even if it gets distorted).
     *
     * @param mode mode to apply
     */
    public static void setWindowScaling(ScalingMode mode) {
        window().setScalingMode(mode);
    }

    /**
     * Same as the BGI function {@code getwindowscaling}.
     *
     * @return the window scaling
     */
    public static ScalingMode getWindowScaling() {
        return window().scalingMode();
    }
}
