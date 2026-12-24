package com.juniverse.graphics.text;

import com.juniverse.graphics.dto.FontSpec;
import com.juniverse.graphics.dto.GlyphCacheKey;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Rasterizer of Borland's stroke fonts, ported from SDL_bgi ({@code drawchar_internal}).
 * <p>
 * Each glyph segment is scaled by the magnification and drawn as a one-pixel line. Like SDL_bgi,
 * the scaled coordinates are truncated to integers and every character advances by the truncated
 * scaled width. The mask covers every pixel drawn (descenders go below the nominal height), while
 * {@link #textWidth} and {@link #textHeight} report the metrics of SDL_bgi.
 */
public final class StrokeGlyphRasterizer implements GlyphRasterizer {

    private static final int CACHE_SIZE = 256;
    /** Character drawn instead of those the font does not have. */
    private static final int MISSING_GLYPH = '?';

    private final StrokeFontSource fonts;
    private final Map<GlyphCacheKey, TextMask> cache = new LinkedHashMap<>(CACHE_SIZE, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<GlyphCacheKey, TextMask> eldest) {
            return size() > CACHE_SIZE;
        }
    };

    public StrokeGlyphRasterizer(StrokeFontSource fonts) {
        this.fonts = Objects.requireNonNull(fonts);
    }

    @Override
    public TextMask render(String text, FontSpec spec) {
        return cache.computeIfAbsent(new GlyphCacheKey(text, spec), key -> rasterize(key.text(), key.spec()));
    }

    @Override
    public int textWidth(String text, FontSpec spec) {
        StrokeFont font = fonts.load(spec);
        float magX = magnificationX(font, spec);
        float width = 0f;
        for (int i = 0; i < text.length(); i++) {
            int code = codeOf(font, text.charAt(i));
            width += code < 0 ? 0f : magX * font.advance(code);
        }
        return (int) width;
    }

    @Override
    public int textHeight(String text, FontSpec spec) {
        StrokeFont font = fonts.load(spec);
        return (int) (magnificationY(font, spec) * font.height());
    }

    private TextMask rasterize(String text, FontSpec spec) {
        StrokeFont font = fonts.load(spec);
        float magX = magnificationX(font, spec);
        float magY = magnificationY(font, spec);
        int nominalWidth = textWidth(text, spec);
        int nominalHeight = textHeight(text, spec);

        List<int[]> lines = new ArrayList<>();
        int maxX = nominalWidth - 1;
        int maxY = nominalHeight - 1;
        int originX = 0;
        for (int i = 0; i < text.length(); i++) {
            int code = codeOf(font, text.charAt(i));
            if (code < 0) {
                continue;
            }
            int[] glyph = font.segments(code);
            for (int k = 0; k + 3 < glyph.length; k += 4) {
                int x1 = originX + (int) (magX * glyph[k]);
                int y1 = (int) (magY * glyph[k + 1]);
                int x2 = x1 + (int) (magX * (glyph[k + 2] - glyph[k]));
                int y2 = y1 + (int) (magY * (glyph[k + 3] - glyph[k + 1]));
                lines.add(new int[] {x1, y1, x2, y2});
                maxX = Math.max(maxX, Math.max(x1, x2));
                maxY = Math.max(maxY, Math.max(y1, y2));
            }
            originX += (int) (magX * font.advance(code));
        }

        int width = Math.max(0, maxX + 1);
        int height = Math.max(1, maxY + 1);
        if (width == 0) {
            return TextMask.empty(Math.max(1, nominalHeight));
        }
        boolean[] bits = new boolean[width * height];
        for (int[] line : lines) {
            drawLine(bits, width, height, line[0], line[1], line[2], line[3]);
        }
        return new TextMask(width, height, bits);
    }

    private static float magnificationY(StrokeFont font, FontSpec spec) {
        // a user font carries the magnification itself; the others, their height in pixels
        return spec.font().isUser() ? spec.pixelSize() : spec.pixelSize() / font.height();
    }

    private static float magnificationX(StrokeFont font, FontSpec spec) {
        return (float) (magnificationY(font, spec) * spec.stretchX());
    }

    /**
     * Code of the glyph that represents the character: unknown characters become '?', then the
     * space; {@code -1} if the font has neither (a small user font), and the character is skipped.
     */
    private static int codeOf(StrokeFont font, char character) {
        // the tables are indexed by DOS code (a C char), not by Unicode
        int dosCode = CodePage437.toCode(character);
        if (dosCode >= 0 && font.hasGlyph(dosCode)) {
            return dosCode;
        }
        if (font.hasGlyph(MISSING_GLYPH)) {
            return MISSING_GLYPH;
        }
        return font.hasGlyph(' ') ? ' ' : -1;
    }

    /** Bresenham line; pixels outside the mask (negative coordinates) are discarded. */
    private static void drawLine(boolean[] bits, int width, int height, int x1, int y1, int x2, int y2) {
        int dx = Math.abs(x2 - x1);
        int dy = -Math.abs(y2 - y1);
        int stepX = x1 < x2 ? 1 : -1;
        int stepY = y1 < y2 ? 1 : -1;
        int error = dx + dy;
        int x = x1;
        int y = y1;
        while (true) {
            if (x >= 0 && x < width && y >= 0 && y < height) {
                bits[y * width + x] = true;
            }
            if (x == x2 && y == y2) {
                return;
            }
            int doubled = 2 * error;
            if (doubled >= dy) {
                error += dy;
                x += stepX;
            }
            if (doubled <= dx) {
                error += dx;
                y += stepY;
            }
        }
    }
}
