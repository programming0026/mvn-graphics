package com.juniverse.graphics.window;

import com.juniverse.graphics.exception.NoCurrentWindowException;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Open windows and which one is current. The identifier of a window is its
 * position; closed windows leave their position empty.
 */
public final class WindowRegistry {

    /** Windows by identifier; {@code null} where a window was closed. */
    private final List<GraphicsWindow> windows = new ArrayList<>();
    /** Identifier of the current window. */
    private int currentId = WindowManager.NO_CURRENT_WINDOW;

    /**
     * Identifier that the next window added will have.
     *
     * @return next identifier
     */
    public int nextId() {
        return windows.size();
    }

    /**
     * Adds a window and makes it the current one.
     *
     * @param window window whose identifier is {@link #nextId()}
     */
    public void add(GraphicsWindow window) {
        currentId = windows.size();
        windows.add(window);
    }

    /**
     * Puts another window in the position of an existing one.
     *
     * @param id          identifier of the window
     * @param replacement new window
     */
    public void replace(int id, GraphicsWindow replacement) {
        windows.set(id, replacement);
    }

    /**
     * Looks up an open window.
     *
     * @param id identifier of the window
     * @return the window, or empty if there is none with that identifier
     */
    public Optional<GraphicsWindow> find(int id) {
        if (id < 0 || id >= windows.size()) {
            return Optional.empty();
        }
        return Optional.ofNullable(windows.get(id));
    }

    /**
     * Looks up an open window by the identifier of its native window.
     *
     * @param displayId native identifier
     * @return the window, or empty if there is none
     */
    public Optional<GraphicsWindow> findByDisplay(int displayId) {
        return windows.stream().filter(w -> w != null && w.displayId() == displayId).findFirst();
    }

    /**
     * Current window.
     *
     * @return the window that receives the drawing calls
     * @throws NoCurrentWindowException if there is no current window
     */
    public GraphicsWindow current() {
        return find(currentId).orElseThrow(NoCurrentWindowException::new);
    }

    /**
     * Identifier of the current window.
     *
     * @return the identifier or {@link WindowManager#NO_CURRENT_WINDOW}
     */
    public int currentId() {
        return currentId;
    }

    /**
     * Changes the current window; invalid identifiers are ignored.
     *
     * @param id identifier of an open window
     */
    public void setCurrent(int id) {
        if (find(id).isPresent()) {
            currentId = id;
        }
    }

    /**
     * Tells whether any window is open.
     *
     * @return {@code true} if there is at least one
     */
    public boolean hasOpenWindows() {
        return windows.stream().anyMatch(Objects::nonNull);
    }

    /**
     * Tells whether any open window ends the program when closed.
     *
     * @return {@code true} if there is at least one
     */
    public boolean anyExitsOnClose() {
        return windows.stream().anyMatch(w -> w != null && w.options().exitOnClose());
    }

    /**
     * Closes a window, if it is open.
     *
     * @param id identifier of the window
     */
    public void close(int id) {
        find(id).ifPresent(window -> {
            window.close();
            windows.set(id, null);
            if (currentId == id) {
                currentId = WindowManager.NO_CURRENT_WINDOW;
            }
        });
    }

    /** Closes every window. */
    public void closeAll() {
        for (int id = 0; id < windows.size(); id++) {
            close(id);
        }
        currentId = WindowManager.NO_CURRENT_WINDOW;
    }

    /** Shows the pending changes of every open window. */
    public void presentPending() {
        for (GraphicsWindow window : windows) {
            if (window != null) {
                window.presentIfPending();
            }
        }
    }
}
