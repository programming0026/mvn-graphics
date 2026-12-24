package com.juniverse.graphics.window;

import com.juniverse.graphics.color.Palette;
import com.juniverse.graphics.drawing.DrawingContext;
import com.juniverse.graphics.drawing.DrawingState;
import com.juniverse.graphics.drawing.FillDrawer;
import com.juniverse.graphics.drawing.FillOperations;
import com.juniverse.graphics.drawing.LineDrawer;
import com.juniverse.graphics.drawing.LineOperations;
import com.juniverse.graphics.drawing.ScreenClearer;
import com.juniverse.graphics.drawing.ScreenOperations;
import com.juniverse.graphics.drawing.ShapeDrawer;
import com.juniverse.graphics.drawing.ShapeOperations;
import com.juniverse.graphics.drawing.SurfaceObserver;
import com.juniverse.graphics.dto.DisplaySpecDto;
import com.juniverse.graphics.dto.GraphicsModeDto;
import com.juniverse.graphics.dto.InputEvent;
import com.juniverse.graphics.dto.RenderingServicesDto;
import com.juniverse.graphics.dto.WindowOptionsDto;
import com.juniverse.graphics.enums.GraphicsError;
import com.juniverse.graphics.enums.ScalingMode;
import com.juniverse.graphics.image.ImageOperations;
import com.juniverse.graphics.image.ImageTransfer;
import com.juniverse.graphics.input.KeyboardBuffer;
import com.juniverse.graphics.input.MouseTracker;
import com.juniverse.graphics.platform.Display;
import com.juniverse.graphics.raster.ViewportCanvas;
import com.juniverse.graphics.text.TextDrawer;
import com.juniverse.graphics.text.TextOperations;
import com.juniverse.graphics.text.TextState;

import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * BGI graphics window.
 * <p>
 * Composes the pieces of a window (pages, state, painters, surface and
 * input). Each specific responsibility lives in its own class; this one only
 * connects them.
 */
public final class GraphicsWindow implements SurfaceObserver {

    /** Identifier. */
    private final int id;
    /** Display. */
    private final Display display;
    /** Spec. */
    private final DisplaySpecDto spec;
    /** Mode. */
    private GraphicsModeDto mode;
    /** Options. */
    private final WindowOptionsDto options;

    /** Pages. */
    private final PageSet pages;
    /** Drawing state. */
    private final DrawingState drawingState;
    /** Text state. */
    private final TextState textState = new TextState();
    /** Surface. */
    private final WindowSurface surface;
    /** Input. */
    private final WindowEventHandler input;

    /** Lines. */
    private final LineOperations lines;
    /** Shapes. */
    private final ShapeOperations shapes;
    /** Fills. */
    private final FillOperations fills;
    /** Screen. */
    private final ScreenOperations screen;
    /** Text. */
    private final TextOperations text;
    /** Images. */
    private final ImageOperations images;

    /** Last error. */
    private GraphicsError lastError = GraphicsError.OK;

    /**
     * Creates a window on an already opened native display.
     *
     * @param id        BGI identifier of the window (index returned by initWindow)
     * @param display   native window where the pages are shown
     * @param spec      parameters the window was created with (they define the drawing area)
     * @param mode      BGI graphics mode associated with the window
     * @param options   behavior options
     * @param scheduler automatic refresh policy
     * @param services  text rasterization engine and image file storage
     */
    public GraphicsWindow(int id, Display display, DisplaySpecDto spec, GraphicsModeDto mode, WindowOptionsDto options,
                          FrameScheduler scheduler, RenderingServicesDto services) {
        this.id = id;
        this.display = Objects.requireNonNull(display);
        this.spec = Objects.requireNonNull(spec);
        this.mode = Objects.requireNonNull(mode);
        this.options = Objects.requireNonNull(options);
        this.drawingState = new DrawingState(spec.width(), spec.height());
        this.pages = new PageSet(spec.width(), spec.height(), drawingState.backgroundArgb());
        if (options.doubleBuffered()) {
            pages.setActive(1);
        }
        this.surface = new WindowSurface(display, spec, pages, drawingState, scheduler);
        this.input = new WindowEventHandler(surface);

        ViewportCanvas canvas = new ViewportCanvas(pages::active, drawingState::viewport);
        DrawingContext context = new DrawingContext(drawingState, canvas, this);
        this.lines = new LineDrawer(context);
        this.shapes = new ShapeDrawer(context);
        this.fills = new FillDrawer(context);
        this.screen = new ScreenClearer(context, pages::active);
        this.text = new TextDrawer(context, textState, services.glyphs());
        this.images = new ImageTransfer(context, services.fileStore());
    }

    /**
     * Identifier.
     *
     * @return the identifier
     */
    public int id() {
        return id;
    }

    /**
     * Native identifier of the window (used to route events).
     *
     * @return the display identifier
     */
    public int displayId() {
        return display.id();
    }

    /**
     * Width.
     *
     * @return the width
     */
    public int width() {
        return surface.width();
    }

    /**
     * Height in pixels.
     *
     * @return the height
     */
    public int height() {
        return surface.height();
    }

    /**
     * Options.
     *
     * @return the options
     */
    public WindowOptionsDto options() {
        return options;
    }

    /**
     * Parameters the window was created with.
     *
     * @return the specification
     */
    public DisplaySpecDto spec() {
        return spec;
    }

    /**
     * BGI graphics mode of the window (equivalent to {@code getgraphmode}/{@code getdrivername}).
     *
     * @return the graphics mode
     */
    public GraphicsModeDto graphicsMode() {
        return mode;
    }

    /**
     * Draws the ing state.
     *
     * @return the drawing state
     */
    public DrawingState drawingState() {
        return drawingState;
    }

    /**
     * Lines.
     *
     * @return the lines
     */
    public LineOperations lines() {
        return lines;
    }

    /**
     * Shapes.
     *
     * @return the shapes
     */
    public ShapeOperations shapes() {
        return shapes;
    }

    /**
     * Fills.
     *
     * @return the fills
     */
    public FillOperations fills() {
        return fills;
    }

    /**
     * Screen.
     *
     * @return the screen
     */
    public ScreenOperations screen() {
        return screen;
    }

    /**
     * Text.
     *
     * @return the text
     */
    public TextOperations text() {
        return text;
    }

    /**
     * Images.
     *
     * @return the images
     */
    public ImageOperations images() {
        return images;
    }

    /**
     * Keyboard.
     *
     * @return the keyboard
     */
    public KeyboardBuffer keyboard() {
        return input.keyboard();
    }

    /**
     * Mouse.
     *
     * @return the mouse
     */
    public MouseTracker mouse() {
        return input.mouse();
    }

    /**
     * Pages.
     *
     * @return the pages
     */
    public PageSet pages() {
        return pages;
    }

    /**
     * Sets the title.
     *
     * @param title title to show
     */
    public void setTitle(String title) {
        display.setTitle(title);
    }

    /**
     * Changes the palette and repaints what is on the pages with the new colors, as the hardware
     * palette of EGA/VGA did ({@code setpalette}, {@code setallpalette}, {@code setrgbpalette}).
     *
     * @param change modification to apply to the palette
     */
    public void changePalette(Consumer<Palette> change) {
        Palette palette = drawingState.palette();
        int[] before = palette.entries();
        change.accept(palette);
        Map<Integer, Integer> replacements = palette.repaintsSince(before);
        if (!replacements.isEmpty()) {
            pages.remapColors(replacements);
            surfaceChanged();
        }
    }

    /** Restores all default values (equivalent to {@code graphdefaults}). */
    public void graphDefaults() {
        drawingState.reset();
        textState.reset();
        surface.setRefreshing(true);
    }

    /**
     * Re-enters a graphics mode of the same resolution (equivalent to
     * {@code setgraphmode} without a size change): clears all pages,
     * restores the default values and keeps the native window.
     *
     * @param newMode graphics mode to apply
     */
    public void resetGraphMode(GraphicsModeDto newMode) {
        mode = Objects.requireNonNull(newMode);
        graphDefaults();
        pages.setActive(options.doubleBuffered() ? 1 : 0);
        pages.setVisual(0);
        pages.clearAll(drawingState.backgroundArgb());
        invalidate();
    }

    /**
     * Records an error for {@code graphresult}.
     *
     * @param error error to record
     */
    public void reportError(GraphicsError error) {
        lastError = Objects.requireNonNull(error);
    }

    /**
     * Returns the last error and resets it to {@link GraphicsError#OK}.
     *
     * @return the error
     */
    public GraphicsError takeLastError() {
        GraphicsError error = lastError;
        lastError = GraphicsError.OK;
        return error;
    }

    /**
     * Sets the active page.
     *
     * @param page page number
     */
    public void setActivePage(int page) {
        if (!pages.setActive(page)) {
            reportError(GraphicsError.ERROR);
        }
    }

    /**
     * Sets the visual page.
     *
     * @param page page number
     */
    public void setVisualPage(int page) {
        if (pages.setVisual(page)) {
            invalidate();
        } else {
            reportError(GraphicsError.ERROR);
        }
    }

    /** Swaps pages 0 and 1 and shows the one just drawn. */
    public void swapBuffers() {
        pages.swap();
        invalidate();
    }

    /**
     * Tells whether it is refreshing.
     *
     * @return whether it is refreshing
     */
    public boolean isRefreshing() {
        return surface.isRefreshing();
    }

    /**
     * Enables or disables automatic refresh after each operation.
     *
     * @param refreshing whether the screen refreshes by itself
     */
    public void setRefreshing(boolean refreshing) {
        surface.setRefreshing(refreshing);
    }

    /** Forces the visual page to be shown on the next cycle. */
    public void invalidate() {
        surface.invalidate();
    }

    /** Shows the visual page immediately. */
    public void refreshNow() {
        surface.refreshNow();
    }

    /**
     * Scaling mode.
     *
     * @return the scaling mode
     */
    public ScalingMode scalingMode() {
        return surface.scalingMode();
    }

    /**
     * Changes how the page fits the window size and shows it again.
     *
     * @param scalingMode way of fitting the page to the window
     */
    public void setScalingMode(ScalingMode scalingMode) {
        surface.setScalingMode(scalingMode);
    }

    /** Shows the visual page only if there are pending changes. */
    public void presentIfPending() {
        surface.presentIfPending();
    }

    /** {@inheritDoc} */
    @Override
    public void surfaceChanged() {
        surface.surfaceChanged();
    }

    /**
     * Applies a keyboard, mouse or expose event to this window.
     *
     * @param event event to process
     */
    public void handle(InputEvent event) {
        input.handle(event);
    }

    /**
     * Tells whether the window changed size (equivalent to {@code isresizeevent}).
     *
     * @return {@code true} if it was resized
     */
    public boolean isResizeEvent() {
        return input.isResizeEvent();
    }

    /** Discards the resize notice (equivalent to {@code clearresizeevent}). */
    public void clearResizeEvent() {
        input.clearResizeEvent();
    }

    /** Closes the native window. */
    public void close() {
        display.close();
    }
}
