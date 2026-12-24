package com.juniverse.graphics.api;

import com.juniverse.graphics.dto.PointDto;
import com.juniverse.graphics.enums.MouseEventKind;
import com.juniverse.graphics.input.MouseHandler;
import com.juniverse.graphics.window.GraphicsWindow;
import com.juniverse.graphics.window.WindowManager;

/**
 * Static facade with the classic WinBGI API.
 * <p>
 * Each method is equivalent to a {@code graphics.h} function, named in
 * camelCase ({@code putpixel} → {@link #putPixel}, {@code outtextxy} →
 * {@link #outTextXY}, ...). All operations act on the current window. The
 * facade contains no logic: it delegates to {@link WindowManager} and to
 * the components of {@link GraphicsWindow}.
 * <p>
 * The API is grouped by topic in the superclasses ({@link BgiContext},
 * {@link BgiWindows}, {@link BgiDrawing}, {@link BgiStyles} and
 * {@link BgiText}); this class adds the keyboard and the mouse. Programs only
 * need {@code Bgi}.
 * <p>
 * All calls must be made from the same thread.
 */
public final class Bgi extends BgiText {

    /** Utility class: it is not instantiated. */
    private Bgi() {
    }

    /**
     * Waits for a key. Extended keys return 0 and then their code.
     *
     * @return the key code
     */
    public static int getch() {
        return windowManager().readKey();
    }

    /**
     * Tells whether a key is pending.
     *
     * @return {@code true} if there is one
     */
    public static boolean kbhit() {
        return windowManager().keyAvailable();
    }

    /**
     * Same as the BGI function {@code mousex}.
     *
     * @return the mouse x
     */
    public static int mouseX() {
        windowManager().processEvents();
        return window().mouse().x();
    }

    /**
     * Same as the BGI function {@code mousey}.
     *
     * @return the mouse y
     */
    public static int mouseY() {
        windowManager().processEvents();
        return window().mouse().y();
    }

    /**
     * Same as the BGI function {@code ismouseclick}.
     *
     * @param kind kind of element
     * @return whether there is a pending click
     */
    public static boolean isMouseClick(MouseEventKind kind) {
        windowManager().processEvents();
        return window().mouse().hasClick(kind);
    }

    /**
     * Takes the next click of the given kind or {@link PointDto#NONE} if there is none.
     *
     * @param kind kind of element
     * @return the position, or {@code PointDto.NONE}
     */
    public static PointDto getMouseClick(MouseEventKind kind) {
        windowManager().processEvents();
        return window().mouse().pollClick(kind);
    }

    /**
     * Same as the BGI function {@code clearmouseclick}.
     *
     * @param kind kind of element
     */
    public static void clearMouseClick(MouseEventKind kind) {
        window().mouse().clearClicks(kind);
    }

    /**
     * Same as the BGI function {@code registermousehandler}.
     *
     * @param kind kind of element
     * @param handler handler to call, or {@code null}
     */
    public static void registerMouseHandler(MouseEventKind kind, MouseHandler handler) {
        window().mouse().registerHandler(kind, handler);
    }

    /**
     * Same as the BGI function {@code setmousequeuestatus}.
     *
     * @param kind kind of element
     * @param enabled whether it is enabled
     */
    public static void setMouseQueueStatus(MouseEventKind kind, boolean enabled) {
        window().mouse().setQueueStatus(kind, enabled);
    }
}
