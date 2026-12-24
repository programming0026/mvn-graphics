package com.juniverse.graphics.text;

import com.juniverse.graphics.exception.FontLoadException;
import com.juniverse.graphics.util.Constants;
import java.nio.BufferUnderflowException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Arrays;

/**
 * Decoder of Borland {@code .CHR} stroke fonts (what {@code installuserfont} loads).
 * <p>
 * The file starts with {@code "PK\b\b"} and a text ended by {@code 0x1A}. The font block begins at
 * offset {@code 0x80}: signature, glyph count, first character, offset of the stroke data, cap
 * height, baseline and descender, followed by the table of glyph offsets, the table of widths and
 * the strokes. Each stroke takes two bytes: the high bits of both bytes are the operation (2 =
 * move, 3 = line, 0 = end of glyph) and the low 7 bits are signed X and Y, with Y growing upwards.
 * <p>
 * The result is normalized like the bundled fonts: segments with Y growing downwards from the top
 * of the capital letters, and a nominal height that includes the descender.
 */
public final class ChrFontDecoder {

    /** Block start. */
    private static final int BLOCK_START = 0x80;
    /** Op end. */
    private static final int OP_END = 0;
    /** Op move. */
    private static final int OP_MOVE = 2;
    /** Op line. */
    private static final int OP_LINE = 3;

    /**
     * Decodes the content of a {@code .CHR} file.
     *
     * @param data bytes to process
     * @param name name
     * @return the decoded value
     */
    public StrokeFont decode(byte[] data, String name) {
        try {
            return decodeBlock(data, name);
        } catch (IndexOutOfBoundsException | BufferUnderflowException e) {
            throw new FontLoadException("Truncated font file " + name, e);
        }
    }

    /**
     * Reads the font block of a .CHR file.
     *
     * @param data bytes to process
     * @param name name
     * @return the font
     */
    private StrokeFont decodeBlock(byte[] data, String name) {
        if (data.length < BLOCK_START + 16 || data[0] != 'P' || data[1] != 'K' || data[2] != 8 || data[3] != 8) {
            throw new FontLoadException(Constants.INVALID_FONT_FILE_MESSAGE + name);
        }
        ByteBuffer buffer = ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN);
        buffer.position(BLOCK_START + 1);
        int count = buffer.getShort() & 0xFFFF;
        buffer.get();
        int first = buffer.get() & 0xFF;
        int strokesStart = BLOCK_START + (buffer.getShort() & 0xFFFF);
        buffer.get();
        int capHeight = buffer.get();
        buffer.get();
        int descender = buffer.get();
        if (count == 0 || capHeight <= 0) {
            throw new FontLoadException(Constants.INVALID_FONT_FILE_MESSAGE + name);
        }

        int tablesStart = BLOCK_START + 16;
        int widthsStart = tablesStart + 2 * count;
        int last = first + count - 1;
        if (last < StrokeFont.FIRST_CODE) {
            throw new FontLoadException("Font without printable characters " + name);
        }
        int glyphs = last - StrokeFont.FIRST_CODE + 1;
        int[][] segments = new int[glyphs][];
        int[] advances = new int[glyphs];
        for (int glyph = 0; glyph < glyphs; glyph++) {
            int index = StrokeFont.FIRST_CODE + glyph - first;
            if (index < 0) {
                segments[glyph] = new int[0];
                continue;
            }
            int offset = buffer.getShort(tablesStart + 2 * index) & 0xFFFF;
            advances[glyph] = data[widthsStart + index] & 0xFF;
            segments[glyph] = strokes(data, strokesStart + offset, capHeight);
        }
        return new StrokeFont(capHeight - descender, segments, advances);
    }

    /**
     * Converts the strokes of a glyph into segments with Y growing downwards.
     *
     * @param data bytes to process
     * @param start the start
     * @param capHeight height of the capital letters
     * @return the segments
     */
    private static int[] strokes(byte[] data, int start, int capHeight) {
        int[] segments = new int[16];
        int used = 0;
        int penX = 0;
        int penY = 0;
        for (int position = start; position + 1 < data.length; position += 2) {
            int first = data[position] & 0xFF;
            int second = data[position + 1] & 0xFF;
            int operation = ((first & 0x80) >> 6) + ((second & 0x80) >> 7);
            if (operation == OP_END) {
                break;
            }
            int x = signed7(first);
            int y = capHeight - signed7(second);
            if (operation == OP_LINE) {
                if (used + 4 > segments.length) {
                    segments = Arrays.copyOf(segments, segments.length * 2);
                }
                segments[used++] = penX;
                segments[used++] = penY;
                segments[used++] = x;
                segments[used++] = y;
            }
            if (operation == OP_MOVE || operation == OP_LINE) {
                penX = x;
                penY = y;
            }
        }
        return Arrays.copyOf(segments, used);
    }

    /**
     * Reads a signed number of 7 bits.
     *
     * @param value value to use
     * @return the number
     */
    private static int signed7(int value) {
        return (byte) ((value & 0x7F) << 1) / 2;
    }
}
