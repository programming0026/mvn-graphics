package com.juniverse.graphics.window;

import com.juniverse.graphics.dto.CloseRequestedDto;
import com.juniverse.graphics.dto.ExposedDto;
import com.juniverse.graphics.dto.ExtendedKeyPressedDto;
import com.juniverse.graphics.dto.InputEvent;
import com.juniverse.graphics.dto.KeyTypedDto;
import com.juniverse.graphics.dto.MouseButtonChangedDto;
import com.juniverse.graphics.dto.MouseMovedDto;
import com.juniverse.graphics.dto.QuitRequestedDto;
import com.juniverse.graphics.dto.ResizedDto;

import java.util.Objects;

/** Sends each event to its window and remembers whether the program has to end. */
public final class EventDispatcher {

    /** Open windows. */
    private final WindowRegistry windows;
    /** Whether a window asked to end the program. */
    private boolean exitRequested;

    /**
     * Creates the dispatcher.
     *
     * @param windows open windows
     */
    public EventDispatcher(WindowRegistry windows) {
        this.windows = Objects.requireNonNull(windows);
    }

    /**
     * Handles one event.
     *
     * @param event event read from the platform
     */
    public void dispatch(InputEvent event) {
        switch (event) {
            case QuitRequestedDto ignored -> exitRequested |= windows.anyExitsOnClose();
            case CloseRequestedDto close -> windows.findByDisplay(close.displayId())
                    .ifPresent(window -> exitRequested |= window.options().exitOnClose());
            case KeyTypedDto key -> route(key.displayId(), event);
            case ExtendedKeyPressedDto key -> route(key.displayId(), event);
            case MouseMovedDto move -> route(move.displayId(), event);
            case MouseButtonChangedDto button -> route(button.displayId(), event);
            case ExposedDto exposed -> route(exposed.displayId(), event);
            case ResizedDto resized -> route(resized.displayId(), event);
        }
    }

    /**
     * Tells whether the program has to end, and forgets the request.
     *
     * @return {@code true} if it was requested since the last call
     */
    public boolean takeExitRequest() {
        boolean requested = exitRequested;
        exitRequested = false;
        return requested;
    }

    /**
     * Rasterizer in charge of a specification.
     *
     * @param displayId native identifier of the window
     * @param event event to process
     */
    private void route(int displayId, InputEvent event) {
        windows.findByDisplay(displayId).ifPresent(window -> window.handle(event));
    }
}
