package com.juniverse.graphics.text;

import com.juniverse.graphics.exception.FontLoadException;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * Compact binary format of the bundled stroke fonts ({@code /fonts/*.fnt}), big-endian:
 * magic {@code "BGF1"}, height, glyph count and, for each glyph, its advance, segment count and
 * the coordinates {@code x1,y1,x2,y2} of its segments (all values are signed 16 bits).
 */
public final class StrokeFontCodec {

    /** Magic. */
    private static final int MAGIC = 0x42474631;

    /**
     * Writes a font in the bundled format.
     *
     * @param font font to use
     * @param target destination of the data
     */
    public void write(StrokeFont font, OutputStream target) throws IOException {
        DataOutputStream out = new DataOutputStream(target);
        out.writeInt(MAGIC);
        out.writeShort(font.height());
        out.writeShort(font.glyphCount());
        for (int index = 0; index < font.glyphCount(); index++) {
            int code = StrokeFont.FIRST_CODE + index;
            int[] segments = font.segments(code);
            out.writeShort(font.advance(code));
            out.writeShort(segments.length / 4);
            for (int value : segments) {
                out.writeShort(value);
            }
        }
        out.flush();
    }

    /**
     * Reads a font in the bundled format.
     *
     * @param source origin of the data
     * @param name name
     * @return the font
     */
    public StrokeFont read(InputStream source, String name) {
        try {
            DataInputStream in = new DataInputStream(source);
            if (in.readInt() != MAGIC) {
                throw new FontLoadException("Invalid stroke font " + name);
            }
            int height = in.readShort();
            int count = in.readShort();
            int[][] segments = new int[count][];
            int[] advances = new int[count];
            for (int glyph = 0; glyph < count; glyph++) {
                advances[glyph] = in.readShort();
                int[] values = new int[in.readShort() * 4];
                for (int i = 0; i < values.length; i++) {
                    values[i] = in.readShort();
                }
                segments[glyph] = values;
            }
            return new StrokeFont(height, segments, advances);
        } catch (IOException | IllegalArgumentException e) {
            throw new FontLoadException("Cannot read stroke font " + name, e);
        }
    }
}
