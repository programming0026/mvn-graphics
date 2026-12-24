package com.juniverse.graphics.enums;

/**
 * BGI error codes ({@code graph_errors}) with their messages.
 */
public enum GraphicsError {
    /** No error. */
    OK(0, "No error"),
    /** (BGI) graphics not installed (use initgraph). */
    NO_INIT_GRAPH(-1, "(BGI) graphics not installed (use initgraph)"),
    /** Graphics hardware not detected. */
    NOT_DETECTED(-2, "Graphics hardware not detected"),
    /** Device driver file not found. */
    FILE_NOT_FOUND(-3, "Device driver file not found"),
    /** Invalid device driver file. */
    INVALID_DRIVER(-4, "Invalid device driver file"),
    /** Not enough memory to load driver. */
    NO_LOAD_MEM(-5, "Not enough memory to load driver"),
    /** Out of memory in scan fill. */
    NO_SCAN_MEM(-6, "Out of memory in scan fill"),
    /** Out of memory in flood fill. */
    NO_FLOOD_MEM(-7, "Out of memory in flood fill"),
    /** Font file not found. */
    FONT_NOT_FOUND(-8, "Font file not found"),
    /** Not enough memory to load font. */
    NO_FONT_MEM(-9, "Not enough memory to load font"),
    /** Invalid graphics mode for selected driver. */
    INVALID_MODE(-10, "Invalid graphics mode for selected driver"),
    /** Graphics error. */
    ERROR(-11, "Graphics error"),
    /** Graphics I/O error. */
    IO_ERROR(-12, "Graphics I/O error"),
    /** Invalid font file. */
    INVALID_FONT(-13, "Invalid font file"),
    /** Invalid font number. */
    INVALID_FONT_NUM(-14, "Invalid font number"),
    /** Invalid device number. */
    INVALID_DEVICE_NUM(-15, "Invalid device number"),
    /** Invalid version number. */
    INVALID_VERSION(-18, "Invalid version number");

    /** Code. */
    private final int code;
    /** Message. */
    private final String message;

    /**
     * Creates a new {@code GraphicsError}.
     *
     * @param code numeric code
     * @param message message to show
     */
    GraphicsError(int code, String message) {
        this.code = code;
        this.message = message;
    }

    /**
     * BGI numeric code (0 = no error, negative = error).
     *
     * @return the code
     */
    public int code() {
        return code;
    }

    /**
     * Descriptive message (equivalent to {@code grapherrormsg}).
     *
     * @return the message
     */
    public String message() {
        return message;
    }

    /**
     * Looks up the error corresponding to a numeric code.
     *
     * @param code numeric code
     * @return the value
     */
    public static GraphicsError fromCode(int code) {
        for (GraphicsError error : values()) {
            if (error.code == code) {
                return error;
            }
        }
        return ERROR;
    }
}
