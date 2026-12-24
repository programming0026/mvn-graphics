package com.juniverse.graphics.util;

/** Values used by more than one class of the library. */
public final class Constants {

    /** File name of the EGA/VGA driver. */
    public static final String EGAVGA_DRIVER_FILE = "EGAVGA";
    /** Start of the message for a font code that does not exist. */
    public static final String INVALID_FONT_MESSAGE = "Invalid font: ";
    /** Start of the message for a font file that cannot be decoded. */
    public static final String INVALID_FONT_FILE_MESSAGE = "Invalid font file ";
    /** Start of the message for a font that has no strokes. */
    public static final String NOT_STROKE_FONT_MESSAGE = "Not a stroke font: ";
    /** Message of a text engine that cannot install fonts. */
    public static final String NO_USER_FONTS_MESSAGE = "This text engine does not support user fonts";
    /** Start of the messages about a badly defined glyph. */
    public static final String GLYPH_MESSAGE_PREFIX = "Glyph '";
    /** End of the messages about a number of rows. */
    public static final String ROWS_MESSAGE_SUFFIX = " rows";

    /** Utility class: it is not instantiated. */
    private Constants() {
    }
}
