package com.juniverse.graphics.window;

import com.juniverse.graphics.drawing.DrawingState;
import com.juniverse.graphics.drawing.SurfaceObserver;
import com.juniverse.graphics.dto.DisplaySpecDto;
import com.juniverse.graphics.dto.SizeDto;
import com.juniverse.graphics.enums.ScalingMode;
import com.juniverse.graphics.platform.Display;

import java.util.Objects;

/**
 * Visible surface of a window: its size, how it scales and when the visual
 * page has to be sent to the screen.
 */
public final class WindowSurface implements SurfaceObserver {

    /** Native window where the pages are shown. */
    private final Display display;
    /** Parameters the window was created with. */
    private final DisplaySpecDto spec;
    /** Pages of the window. */
    private final PageSet pages;
    /** Graphics state, which follows the surface size. */
    private final DrawingState drawingState;
    /** Automatic refresh policy. */
    private final FrameScheduler scheduler;

    /** Current width of the drawing area. */
    private int width;
    /** Current height of the drawing area. */
    private int height;
    /** Whether each operation refreshes the screen. */
    private boolean refreshing = true;
    /** Whether there are changes not shown yet. */
    private boolean presentPending = true;
    /** How the page fits the window. */
    private ScalingMode scalingMode = ScalingMode.RESIZE;

    /**
     * Creates the surface with the size of the specification.
     *
     * @param display      native window where the pages are shown
     * @param spec         parameters the window was created with
     * @param pages        pages of the window
     * @param drawingState graphics state of the window
     * @param scheduler    automatic refresh policy
     */
    public WindowSurface(Display display, DisplaySpecDto spec, PageSet pages, DrawingState drawingState,
                         FrameScheduler scheduler) {
        this.display = Objects.requireNonNull(display);
        this.spec = Objects.requireNonNull(spec);
        this.pages = Objects.requireNonNull(pages);
        this.drawingState = Objects.requireNonNull(drawingState);
        this.scheduler = Objects.requireNonNull(scheduler);
        this.width = spec.width();
        this.height = spec.height();
    }

    /**
     * Width of the drawing area.
     *
     * @return width in pixels
     */
    public int width() {
        return width;
    }

    /**
     * Height of the drawing area.
     *
     * @return height in pixels
     */
    public int height() {
        return height;
    }

    /**
     * Tells whether automatic refresh is enabled.
     *
     * @return {@code true} if each operation refreshes the screen
     */
    public boolean isRefreshing() {
        return refreshing;
    }

    /**
     * Enables or disables automatic refresh after each operation.
     *
     * @param refreshing new value
     */
    public void setRefreshing(boolean refreshing) {
        this.refreshing = refreshing;
    }

    /** Forces the visual page to be shown on the next cycle. */
    public void invalidate() {
        presentPending = true;
        scheduler.requestFrame();
    }

    /** Shows the visual page immediately. */
    public void refreshNow() {
        presentPending = false;
        display.present(pages.visual(), new SizeDto(width, height), drawingState.backgroundArgb());
    }

    /** Shows the visual page only if there are pending changes. */
    public void presentIfPending() {
        if (presentPending) {
            refreshNow();
        }
    }

    /** {@inheritDoc} */
    @Override
    public void surfaceChanged() {
        if (refreshing && pages.isViewingActivePage()) {
            invalidate();
        }
    }

    /**
     * Current scaling mode.
     *
     * @return how the page fits the window
     */
    public ScalingMode scalingMode() {
        return scalingMode;
    }

    /**
     * Changes how the page fits the window size and shows it again.
     *
     * @param scalingMode new scaling mode
     */
    public void setScalingMode(ScalingMode scalingMode) {
        this.scalingMode = Objects.requireNonNull(scalingMode);
        display.setScalingMode(scalingMode);
        adaptToWindow();
        invalidate();
    }

    /** Reacts to a change of the size of the native window. */
    public void windowResized() {
        adaptToWindow();
        invalidate();
    }

    /**
     * In {@link ScalingMode#RESIZE} mode, adjusts the visible drawing area to the
     * real size of the window, never going below the initial resolution.
     * <p>
     * The in-memory pages only grow: if the window shrinks or is
     * minimized, only the visible part changes ({@code getMaxX()},
     * {@code getMaxY()}); what was drawn outside it is kept and becomes
     * visible again when the window is enlarged.
     */
    private void adaptToWindow() {
        if (scalingMode != ScalingMode.RESIZE) {
            return;
        }
        SizeDto output = display.outputSize();
        int newWidth = Math.max(spec.width(), output.width());
        int newHeight = Math.max(spec.height(), output.height());
        if (newWidth == width && newHeight == height) {
            return;
        }
        pages.ensureCapacity(newWidth, newHeight, drawingState.backgroundArgb());
        drawingState.resizeScreen(newWidth, newHeight);
        width = newWidth;
        height = newHeight;
    }
}
