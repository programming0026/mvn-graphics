package com.juniverse.graphics.testing;

import com.juniverse.graphics.dto.CloseRequestedDto;
import com.juniverse.graphics.dto.DisplaySpecDto;
import com.juniverse.graphics.dto.ExposedDto;
import com.juniverse.graphics.dto.ExtendedKeyPressedDto;
import com.juniverse.graphics.dto.InputEvent;
import com.juniverse.graphics.dto.KeyTypedDto;
import com.juniverse.graphics.dto.MouseButtonChangedDto;
import com.juniverse.graphics.dto.MouseMovedDto;
import com.juniverse.graphics.dto.QuitRequestedDto;
import com.juniverse.graphics.dto.ResizedDto;
import com.juniverse.graphics.dto.ScreenSizeDto;
import com.juniverse.graphics.dto.SizeDto;
import com.juniverse.graphics.platform.Display;
import com.juniverse.graphics.platform.Platform;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.function.Consumer;

/**
 * In-memory platform for tests: it opens no real windows and allows
 * injecting input events.
 */
public final class FakePlatform implements Platform {

    /** Pending events. */
    private final Deque<InputEvent> pendingEvents = new ArrayDeque<>();
    /** Displays. */
    private final List<FakeDisplay> displays = new ArrayList<>();
    /** Closed. */
    private boolean closed;
    /** Messages of the error boxes. */
    private final List<String> errorMessages = new ArrayList<>();

    /** {@inheritDoc} */
    @Override
    public Display openDisplay(DisplaySpecDto spec) {
        FakeDisplay display = new FakeDisplay(displays.size() + 1, new SizeDto(spec.width(), spec.height()));
        displays.add(display);
        return display;
    }

    /**
     * Delivers the pending events. Events for a window that is not open yet wait for it (a
     * program can open several windows in a row).
     */
    @Override
    public void pollEvents(Consumer<InputEvent> consumer) {
        Deque<InputEvent> waiting = new ArrayDeque<>();
        while (!pendingEvents.isEmpty()) {
            InputEvent event = pendingEvents.poll();
            if (displayOf(event) > displays.size()) {
                waiting.add(event);
            } else {
                consumer.accept(event);
            }
        }
        pendingEvents.addAll(waiting);
    }

    /**
     * Display that an event belongs to.
     *
     * @param event event to process
     * @return the display identifier
     */
    private static int displayOf(InputEvent event) {
        return switch (event) {
            case KeyTypedDto e -> e.displayId();
            case ExtendedKeyPressedDto e -> e.displayId();
            case MouseMovedDto e -> e.displayId();
            case MouseButtonChangedDto e -> e.displayId();
            case CloseRequestedDto e -> e.displayId();
            case ResizedDto e -> e.displayId();
            case ExposedDto e -> e.displayId();
            case QuitRequestedDto e -> 0;
        };
    }

    /** {@inheritDoc} */
    @Override
    public ScreenSizeDto screenSize() {
        return new ScreenSizeDto(1920, 1080);
    }

    /** {@inheritDoc} */
    @Override
    public void showErrorMessage(String title, String message) {
        errorMessages.add(message);
    }

    /**
     * Error boxes shown so far.
     *
     * @return their messages
     */
    public List<String> errorMessages() {
        return errorMessages;
    }

    /** {@inheritDoc} */
    @Override
    public void close() {
        closed = true;
    }

    /** Queues an event to be delivered on the next poll. */
    public void enqueue(InputEvent event) {
        pendingEvents.add(event);
    }

    /**
     * Displays.
     *
     * @return the displays
     */
    public List<FakeDisplay> displays() {
        return displays;
    }

    /**
     * Tells whether it is closed.
     *
     * @return whether it is closed
     */
    public boolean isClosed() {
        return closed;
    }

}
