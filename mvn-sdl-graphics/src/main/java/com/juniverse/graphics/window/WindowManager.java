package com.juniverse.graphics.window;

import com.juniverse.graphics.dto.DisplaySpecDto;
import com.juniverse.graphics.dto.GraphicsModeDto;
import com.juniverse.graphics.dto.RenderingServicesDto;
import com.juniverse.graphics.dto.ScreenSizeDto;
import com.juniverse.graphics.dto.WindowOptionsDto;
import com.juniverse.graphics.enums.GraphicsDriver;
import com.juniverse.graphics.enums.GraphicsError;
import com.juniverse.graphics.exception.NoCurrentWindowException;
import com.juniverse.graphics.image.ImageFileStore;
import com.juniverse.graphics.platform.Display;
import com.juniverse.graphics.platform.Platform;
import com.juniverse.graphics.text.GlyphRasterizer;
import com.juniverse.graphics.text.UserFontRegistry;
import com.juniverse.graphics.util.Constants;

import java.util.Objects;
import java.util.Optional;
import java.util.function.LongSupplier;
import java.util.function.Supplier;

/**
 * Manages the open graphics windows, the current window and the
 * event cycle.
 * <p>
 * BGI is an immediate-mode, blocking API ({@code getch}, {@code delay}),
 * so there is no separate UI thread: events are processed on the
 * program's thread every time it waits or, at most once per
 * frame (about 60 FPS), while it draws. This way SDL is always used from a single thread.
 */
public final class WindowManager implements FrameScheduler {

    /** Minimum interval between automatic refreshes (about 60 frames per second). */
    private static final long FRAME_INTERVAL_NANOS = 1_000_000_000L / 60;

    /** Maximum pause between event polls while waiting. */
    private static final long POLL_SLEEP_MILLIS = 5;

    /** Identifier meaning there is no current window. */
    public static final int NO_CURRENT_WINDOW = -1;
    /** Size of the internal graphics buffer in BGI ({@code setgraphbufsize}), in bytes. */
    public static final int DEFAULT_GRAPH_BUFFER_SIZE = 4096;

    /** Session. */
    private final PlatformSession session;
    /** Glyphs. */
    private final GlyphRasterizer glyphs;
    /** Drawing services handed to every window. */
    private final RenderingServicesDto services;
    /** Exit action. */
    private final Runnable exitAction;
    /** Clock. */
    private final LongSupplier clock;

    /** Windows. */
    private final WindowRegistry windows = new WindowRegistry();
    /** Events. */
    private final EventDispatcher events = new EventDispatcher(windows);
    /** Processing. */
    private boolean processing;
    /** Pending error. */
    private GraphicsError pendingError = GraphicsError.OK;
    /** Graph buffer size. */
    private int graphBufferSize = DEFAULT_GRAPH_BUFFER_SIZE;
    /** Last frame time in nanoseconds. */
    private long lastFrameNanos;

    /**
     * @param platformFactory creates the platform the first time a window is opened
     * @param glyphs          text engine shared by the windows
     * @param fileStore       image storage shared by the windows
     * @param exitAction      action run when the user closes a window with
     *                        {@link WindowOptionsDto#exitOnClose()} (normally {@code System.exit})
     * @param clock           monotonic clock in nanoseconds
     */
    public WindowManager(Supplier<Platform> platformFactory, GlyphRasterizer glyphs, ImageFileStore fileStore,
                         Runnable exitAction, LongSupplier clock) {
        this.session = new PlatformSession(platformFactory);
        this.glyphs = Objects.requireNonNull(glyphs);
        this.services = new RenderingServicesDto(glyphs, Objects.requireNonNull(fileStore));
        this.exitAction = Objects.requireNonNull(exitAction);
        this.clock = Objects.requireNonNull(clock);
    }

    /**
     * Opens a new window and makes it the current window.
     *
     * @return BGI identifier of the window
     * @param spec parameters of the window
     * @param options options to apply
     */
    public int openWindow(DisplaySpecDto spec, WindowOptionsDto options) {
        return openWindow(spec, options, windowMode(spec));
    }

    /**
     * Opens a new window associated with a BGI graphics mode (used by
     * {@code initGraph}) and makes it the current window.
     *
     * @return BGI identifier of the window
     * @param spec parameters of the window
     * @param options options to apply
     * @param mode mode to apply
     */
    public int openWindow(DisplaySpecDto spec, WindowOptionsDto options, GraphicsModeDto mode) {
        int id = windows.nextId();
        windows.add(createWindow(id, spec, options, mode));
        return id;
    }

    /**
     * Changes the graphics mode of a window (equivalent to {@code setgraphmode}):
     * the screen is cleared and the default values are restored. If the
     * resolution is the same the window is reused; if it changes, the window is
     * recreated with the new resolution. In both cases it keeps its identifier
     * and its scaling mode.
     *
     * @param id identifier of the window
     * @param mode mode to apply
     */
    public void changeMode(int id, GraphicsModeDto mode) {
        GraphicsWindow old = find(id).orElseThrow(NoCurrentWindowException::new);
        if (mode.width() == old.spec().width() && mode.height() == old.spec().height()) {
            old.resetGraphMode(mode);
            return;
        }
        DisplaySpecDto spec = new DisplaySpecDto(mode.width(), mode.height(), old.spec().title(),
                DisplaySpecDto.CENTERED, DisplaySpecDto.CENTERED);
        old.close();
        GraphicsWindow replacement = createWindow(id, spec, old.options(), mode);
        replacement.setScalingMode(old.scalingMode());
        windows.replace(id, replacement);
    }

    /**
     * Creates a window on a new native display and shows it.
     *
     * @param id identifier of the window
     * @param spec parameters of the window
     * @param options options to apply
     * @param mode mode to apply
     * @return the window
     */
    private GraphicsWindow createWindow(int id, DisplaySpecDto spec, WindowOptionsDto options, GraphicsModeDto mode) {
        Display display = session.platform().openDisplay(spec);
        GraphicsWindow window = new GraphicsWindow(id, display, spec, mode, options, this, services);
        window.refreshNow();
        return window;
    }

    /**
     * Mode reported for windows opened with {@code initWindow} (VGA, free size).
     *
     * @param spec parameters of the window
     * @return the mode
     */
    private static GraphicsModeDto windowMode(DisplaySpecDto spec) {
        GraphicsModeDto vgaHigh = GraphicsDriver.VGA.highestMode().orElseThrow();
        return new GraphicsModeDto(GraphicsDriver.VGA, vgaHigh.number(), "VGA", spec.width(), spec.height());
    }

    /**
     * Remembers the size requested with {@code setgraphbufsize} and returns the previous one. There is
     * no internal buffer to size here, so it only keeps the value, as BGI programs expect.
     *
     * @param size size to use
     * @return the previous size
     */
    public int setGraphBufferSize(int size) {
        int previous = graphBufferSize;
        graphBufferSize = size;
        return previous;
    }

    /**
     * Records an error that does not belong to any window (for example, a failed initGraph).
     *
     * @param error error to record
     */
    public void reportError(GraphicsError error) {
        pendingError = Objects.requireNonNull(error);
    }

    /**
     * Returns and resets the last error (equivalent to {@code graphresult}).
     * Global errors take priority over those of the current window.
     *
     * @return the error
     */
    public GraphicsError takeLastError() {
        if (pendingError != GraphicsError.OK) {
            GraphicsError error = pendingError;
            pendingError = GraphicsError.OK;
            return error;
        }
        return find(currentId()).map(GraphicsWindow::takeLastError).orElse(GraphicsError.NO_INIT_GRAPH);
    }

    /**
     * Registry of the user fonts ({@code installuserfont}) of the text engine.
     *
     * @return the registry
     */
    public UserFontRegistry userFonts() {
        if (glyphs instanceof UserFontRegistry registry) {
            return registry;
        }
        throw new UnsupportedOperationException(Constants.NO_USER_FONTS_MESSAGE);
    }

    /**
     * Window that receives the drawing calls.
     *
     * @return the window
     */
    public GraphicsWindow current() {
        return windows.current();
    }

    /**
     * Looks up an open window by its identifier.
     *
     * @param id identifier of the window
     * @return the window, or empty
     */
    public Optional<GraphicsWindow> find(int id) {
        return windows.find(id);
    }

    /**
     * Current identifier.
     *
     * @return the current identifier
     */
    public int currentId() {
        return windows.currentId();
    }

    /**
     * Changes the current window; invalid identifiers are ignored.
     *
     * @param id identifier of the window
     */
    public void setCurrent(int id) {
        windows.setCurrent(id);
    }

    /**
     * Has open windows.
     *
     * @return whether any window is open
     */
    public boolean hasOpenWindows() {
        return windows.hasOpenWindows();
    }

    /**
     * Closes a specific window.
     *
     * @param id identifier of the window
     */
    public void close(int id) {
        windows.close(id);
        if (!hasOpenWindows()) {
            session.close();
        }
    }

    /** Closes all windows and releases the platform. */
    public void closeAll() {
        windows.closeAll();
        session.close();
    }

    /** {@inheritDoc} */
    @Override
    public void requestFrame() {
        if (clock.getAsLong() - lastFrameNanos >= FRAME_INTERVAL_NANOS) {
            processEvents();
        }
    }

    /**
     * Processes pending events and shows the windows with changes. Exit runs
     * after the polling, so as not to release the platform while its events
     * are still being read.
     */
    public void processEvents() {
        if (processing || !session.isOpen()) {
            return;
        }
        processing = true;
        try {
            session.pollEvents(events::dispatch);
            if (events.takeExitRequest()) {
                exit();
                return;
            }
            windows.presentPending();
            lastFrameNanos = clock.getAsLong();
        } finally {
            processing = false;
        }
    }

    /**
     * Waits the given time keeping the windows alive (equivalent to {@code delay}).
     *
     * @param millis time to wait, in milliseconds
     */
    public void delay(long millis) {
        long deadline = clock.getAsLong() + millis * 1_000_000L;
        processEvents();
        long remaining;
        while ((remaining = deadline - clock.getAsLong()) > 0) {
            sleep(Math.min(POLL_SLEEP_MILLIS, Math.max(1, remaining / 1_000_000L)));
            processEvents();
        }
    }

    /**
     * Waits for and returns the next key of the current window (equivalent to {@code getch}).
     *
     * @return the key code
     */
    public int readKey() {
        processEvents();
        while (!current().keyboard().hasKey()) {
            sleep(POLL_SLEEP_MILLIS);
            processEvents();
        }
        return current().keyboard().poll();
    }

    /**
     * Tells whether a key is pending in the current window (equivalent to {@code kbhit}).
     *
     * @return {@code true} if there is one
     */
    public boolean keyAvailable() {
        processEvents();
        return current().keyboard().hasKey();
    }

    /**
     * Size of the main screen.
     *
     * @return the size
     */
    public ScreenSizeDto screenSize() {
        return session.platform().screenSize();
    }

    /**
     * Shows an error box (equivalent to {@code showerrorbox}).
     *
     * @param message message to show
     */
    public void showError(String message) {
        session.platform().showErrorMessage("Error", message);
    }

    /** Runs the exit action. */
    private void exit() {
        closeAll();
        exitAction.run();
    }

    /**
     * Pauses the current thread.
     *
     * @param millis time to wait, in milliseconds
     */
    private static void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
