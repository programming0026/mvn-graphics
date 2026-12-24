package com.juniverse.graphics.platform;

import com.juniverse.graphics.dto.DisplaySpecDto;
import com.juniverse.graphics.dto.ScreenSizeDto;
import com.juniverse.graphics.dto.InputEvent;

import java.util.function.Consumer;

/**
 * Services the library needs from the window system.
 * <p>
 * It is the port that isolates the core from any concrete technology (SDL3 in
 * the default implementation). For tests or another backend it is enough to
 * provide another implementation.
 */
public interface Platform extends AutoCloseable {

    /**
     * Creates and shows a native window.
     *
     * @param spec parameters of the window
     * @return the display
     */
    Display openDisplay(DisplaySpecDto spec);

    /**
     * Delivers all pending events to the consumer without blocking.
     *
     * @param consumer receiver of the events
     */
    void pollEvents(Consumer<InputEvent> consumer);

    /**
     * Size of the main screen.
     *
     * @return the size
     */
    ScreenSizeDto screenSize();

    /**
     * Shows an error dialog.
     *
     * @param title title to show
     * @param message message to show
     */
    void showErrorMessage(String title, String message);

    /** Releases the global resources of the platform. */
    @Override
    void close();
}
