package com.juniverse.graphics.input;

import com.juniverse.graphics.dto.PointDto;
import com.juniverse.graphics.enums.MouseEventKind;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

/**
 * Mouse state of a window: position, pending clicks and handlers.
 * <p>
 * By default each event kind keeps only the last click; with
 * {@link #setQueueStatus} all of them can be queued (same as WinBGI).
 */
public final class MouseTracker {

    /** Clicks. */
    private final Map<MouseEventKind, Deque<PointDto>> clicks = new EnumMap<>(MouseEventKind.class);
    /** Queuing. */
    private final Map<MouseEventKind, Boolean> queuing = new EnumMap<>(MouseEventKind.class);
    /** Handlers. */
    private final Map<MouseEventKind, MouseHandler> handlers = new EnumMap<>(MouseEventKind.class);
    /** Position. */
    private PointDto position = new PointDto(0, 0);

    /** Creates a new {@code MouseTracker}. */
    public MouseTracker() {
        for (MouseEventKind kind : MouseEventKind.values()) {
            clicks.put(kind, new ArrayDeque<>());
            queuing.put(kind, false);
        }
    }

    /**
     * Records an event, updates the position and invokes the handler if there is one.
     *
     * @param kind kind of element
     * @param x x coordinate, in pixels
     * @param y y coordinate, in pixels
     */
    public void record(MouseEventKind kind, int x, int y) {
        Deque<PointDto> queue = clicks.get(kind);
        if (!queuing.get(kind)) {
            queue.clear();
        }
        PointDto where = new PointDto(x, y);
        queue.addLast(where);
        position = where;
        MouseHandler handler = handlers.get(kind);
        if (handler != null) {
            handler.handle(x, y);
        }
    }

    /**
     * Mouse x coordinate (equivalent to {@code mousex}).
     *
     * @return the x
     */
    public int x() {
        return position.x();
    }

    /**
     * Mouse y coordinate (equivalent to {@code mousey}).
     *
     * @return the y
     */
    public int y() {
        return position.y();
    }

    /**
     * Tells whether there is a pending event of that kind (equivalent to {@code ismouseclick}).
     *
     * @param kind kind of element
     * @return {@code true} if there is one
     */
    public boolean hasClick(MouseEventKind kind) {
        return !clicks.get(kind).isEmpty();
    }

    /**
     * Takes the next pending event (equivalent to {@code getmouseclick}).
     *
     * @return the position of the event, or {@link PointDto#NONE} if there is none
     * @param kind kind of element
     */
    public PointDto pollClick(MouseEventKind kind) {
        PointDto click = clicks.get(kind).pollFirst();
        return click == null ? PointDto.NONE : click;
    }

    /**
     * Discards the pending events of that kind (equivalent to {@code clearmouseclick}).
     *
     * @param kind kind of element
     */
    public void clearClicks(MouseEventKind kind) {
        clicks.get(kind).clear();
    }

    /**
     * Enables or disables event queueing (equivalent to {@code setmousequeuestatus}).
     *
     * @param kind kind of element
     * @param enabled whether it is enabled
     */
    public void setQueueStatus(MouseEventKind kind, boolean enabled) {
        queuing.put(Objects.requireNonNull(kind), enabled);
    }

    /**
     * Registers a handler; {@code null} removes the existing one.
     *
     * @param kind kind of element
     * @param handler handler to call, or {@code null}
     */
    public void registerHandler(MouseEventKind kind, MouseHandler handler) {
        if (handler == null) {
            handlers.remove(kind);
        } else {
            handlers.put(kind, handler);
        }
    }
}
