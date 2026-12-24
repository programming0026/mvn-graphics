package com.juniverse.graphics.enums;

/**
 * WinBGI mouse event kinds.
 * <p>
 * The codes match the Windows messages that WinBGI used
 * ({@code WM_MOUSEMOVE}, {@code WM_LBUTTONDOWN}, ...), to make it easier to
 * migrate existing programs.
 */
public enum MouseEventKind {
    /** Move mouse event. */
    MOVE(0x0200),
    /** Left button down mouse event. */
    LEFT_BUTTON_DOWN(0x0201),
    /** Left button up mouse event. */
    LEFT_BUTTON_UP(0x0202),
    /** Left button double click mouse event. */
    LEFT_BUTTON_DOUBLE_CLICK(0x0203),
    /** Right button down mouse event. */
    RIGHT_BUTTON_DOWN(0x0204),
    /** Right button up mouse event. */
    RIGHT_BUTTON_UP(0x0205),
    /** Right button double click mouse event. */
    RIGHT_BUTTON_DOUBLE_CLICK(0x0206),
    /** Middle button down mouse event. */
    MIDDLE_BUTTON_DOWN(0x0207),
    /** Middle button up mouse event. */
    MIDDLE_BUTTON_UP(0x0208),
    /** Middle button double click mouse event. */
    MIDDLE_BUTTON_DOUBLE_CLICK(0x0209);

    /** Code. */
    private final int code;

    /**
     * Creates a new {@code MouseEventKind}.
     *
     * @param code numeric code
     */
    MouseEventKind(int code) {
        this.code = code;
    }

    /**
     * Numeric code equivalent to the Windows message.
     *
     * @return the code
     */
    public int code() {
        return code;
    }

    /**
     * Gets the event kind from its code.
     *
     * @param code numeric code
     * @return the value
     */
    public static MouseEventKind fromCode(int code) {
        for (MouseEventKind kind : values()) {
            if (kind.code == code) {
                return kind;
            }
        }
        throw new IllegalArgumentException("Invalid mouse event kind: " + code);
    }

    /**
     * Button-pressed event for the given button.
     *
     * @param button mouse button
     * @return the event kind
     */
    public static MouseEventKind down(MouseButton button) {
        return switch (button) {
            case LEFT -> LEFT_BUTTON_DOWN;
            case RIGHT -> RIGHT_BUTTON_DOWN;
            case MIDDLE -> MIDDLE_BUTTON_DOWN;
        };
    }

    /**
     * Button-released event for the given button.
     *
     * @param button mouse button
     * @return the event kind
     */
    public static MouseEventKind up(MouseButton button) {
        return switch (button) {
            case LEFT -> LEFT_BUTTON_UP;
            case RIGHT -> RIGHT_BUTTON_UP;
            case MIDDLE -> MIDDLE_BUTTON_UP;
        };
    }

    /**
     * Double-click event for the given button.
     *
     * @param button mouse button
     * @return the event kind
     */
    public static MouseEventKind doubleClick(MouseButton button) {
        return switch (button) {
            case LEFT -> LEFT_BUTTON_DOUBLE_CLICK;
            case RIGHT -> RIGHT_BUTTON_DOUBLE_CLICK;
            case MIDDLE -> MIDDLE_BUTTON_DOUBLE_CLICK;
        };
    }
}
