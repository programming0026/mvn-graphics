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
import com.juniverse.graphics.enums.MouseEventKind;
import com.juniverse.graphics.input.KeyboardBuffer;
import com.juniverse.graphics.input.MouseTracker;

import java.util.Objects;

/** Applies the input events of a window to its keyboard, mouse and surface. */
public final class WindowEventHandler {

    /** Keys typed in the window. */
    private final KeyboardBuffer keyboard = new KeyboardBuffer();
    /** Mouse state of the window. */
    private final MouseTracker mouse = new MouseTracker();
    /** Surface that is repainted or resized. */
    private final WindowSurface surface;
    /** Whether the window changed size since the notice was cleared. */
    private boolean resizeEvent;

    /**
     * Creates the handler of a window.
     *
     * @param surface surface of the window
     */
    public WindowEventHandler(WindowSurface surface) {
        this.surface = Objects.requireNonNull(surface);
    }

    /**
     * Keys typed in the window.
     *
     * @return the keyboard buffer
     */
    public KeyboardBuffer keyboard() {
        return keyboard;
    }

    /**
     * Mouse state of the window.
     *
     * @return the mouse tracker
     */
    public MouseTracker mouse() {
        return mouse;
    }

    /**
     * Applies a keyboard, mouse or expose event. Closing and quitting are
     * handled by {@link WindowManager}.
     *
     * @param event event of this window
     */
    public void handle(InputEvent event) {
        switch (event) {
            case KeyTypedDto key -> keyboard.push(key.code());
            case ExtendedKeyPressedDto key -> keyboard.pushExtended(key.key());
            case MouseMovedDto move -> mouse.record(MouseEventKind.MOVE, clampX(move.x()), clampY(move.y()));
            case MouseButtonChangedDto button -> handleButton(button);
            case ExposedDto ignored -> surface.invalidate();
            case ResizedDto ignored -> {
                resizeEvent = true;
                surface.windowResized();
            }
            case CloseRequestedDto ignored -> {
            }
            case QuitRequestedDto ignored -> {
            }
        }
    }

    /**
     * Tells whether the window changed size.
     *
     * @return {@code true} until the notice is cleared
     */
    public boolean isResizeEvent() {
        return resizeEvent;
    }

    /** Discards the resize notice. */
    public void clearResizeEvent() {
        resizeEvent = false;
    }

    /**
     * Records the mouse events of a button change.
     *
     * @param button mouse button
     */
    private void handleButton(MouseButtonChangedDto button) {
        int x = clampX(button.x());
        int y = clampY(button.y());
        if (!button.pressed()) {
            mouse.record(MouseEventKind.up(button.button()), x, y);
            return;
        }
        mouse.record(MouseEventKind.down(button.button()), x, y);
        if (button.clicks() >= 2) {
            mouse.record(MouseEventKind.doubleClick(button.button()), x, y);
        }
    }

    /**
     * When scaling the window, black bands may appear: a click on them is
     * adjusted to the nearest edge of the drawing area.
     *
     * @param x x coordinate, in pixels
     * @return the adjusted coordinate
     */
    private int clampX(int x) {
        return Math.max(0, Math.min(surface.width() - 1, x));
    }

    /**
     * Keeps a vertical coordinate inside the drawing area.
     *
     * @param y y coordinate, in pixels
     * @return the adjusted coordinate
     */
    private int clampY(int y) {
        return Math.max(0, Math.min(surface.height() - 1, y));
    }
}
