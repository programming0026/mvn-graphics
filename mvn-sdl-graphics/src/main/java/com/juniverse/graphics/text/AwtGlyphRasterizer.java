package com.juniverse.graphics.text;

import com.juniverse.graphics.dto.FontSpecDto;
import com.juniverse.graphics.dto.GlyphCacheKeyDto;
import com.juniverse.graphics.util.Headless;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.font.FontRenderContext;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.awt.image.Raster;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Text rasterizer based on Java fonts (AWT in headless mode).
 * <p>
 * The text is drawn without anti-aliasing on a grayscale image and
 * converted into a {@link TextMask}. Results are stored in an LRU
 * cache because BGI programs tend to repeat the same texts.
 */
public final class AwtGlyphRasterizer implements GlyphRasterizer {

    /** Cache size. */
    private static final int CACHE_SIZE = 256;
    /** Threshold. */
    private static final int THRESHOLD = 128;
    /** Character shown in place of those the font cannot draw. */
    private static final int MISSING_GLYPH = '?';

    static {
        Headless.enableIfUnset();
    }

    /** Cache. */
    private final Map<GlyphCacheKeyDto, TextMask> cache = new LinkedHashMap<>(CACHE_SIZE, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<GlyphCacheKeyDto, TextMask> eldest) {
            return size() > CACHE_SIZE;
        }
    };

    /** {@inheritDoc} */
    @Override
    public TextMask render(String text, FontSpecDto spec) {
        return cache.computeIfAbsent(new GlyphCacheKeyDto(text, spec), key -> rasterize(key.text(), key.spec()));
    }

    /**
     * Creates the mask of a text.
     *
     * @param requestedText the requested text
     * @param spec specification of the font
     * @return the mask
     */
    private static TextMask rasterize(String requestedText, FontSpecDto spec) {
        Font font = toAwtFont(spec);
        String text = displayableText(requestedText, font);
        BufferedImage probe = new BufferedImage(1, 1, BufferedImage.TYPE_BYTE_GRAY);
        Graphics2D probeGraphics = probe.createGraphics();
        FontMetrics metrics = probeGraphics.getFontMetrics(font);
        FontRenderContext renderContext = probeGraphics.getFontRenderContext();
        int ascent = metrics.getAscent();
        int height = Math.max(1, ascent + metrics.getDescent());
        int width = (int) Math.ceil(font.getStringBounds(text, renderContext).getWidth());
        probeGraphics.dispose();

        if (text.isEmpty() || width <= 0) {
            return TextMask.empty(height);
        }

        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_BYTE_GRAY);
        Graphics2D graphics = image.createGraphics();
        graphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_OFF);
        graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        graphics.setFont(font);
        graphics.setColor(Color.WHITE);
        graphics.drawString(text, 0, ascent);
        graphics.dispose();

        Raster raster = image.getRaster();
        boolean[] bits = new boolean[width * height];
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                bits[y * width + x] = raster.getSample(x, y, 0) >= THRESHOLD;
            }
        }
        return new TextMask(width, height, bits);
    }

    /**
     * Replaces with {@link #MISSING_GLYPH} the characters that cannot be
     * drawn: control characters (for example, U+0080..U+009F, which is what you
     * get when converting DOS codes 128..159 to {@code char}) and those
     * the font does not have. Without this, AWT draws an empty box for each one.
     * It is the same criterion used by {@link BitmapFont}.
     *
     * @param text text to draw
     * @param font font to use
     * @return the text
     */
    private static String displayableText(String text, Font font) {
        StringBuilder displayable = new StringBuilder(text.length());
        text.codePoints().forEach(codePoint -> displayable.appendCodePoint(
                Character.isISOControl(codePoint) || !font.canDisplay(codePoint) ? MISSING_GLYPH : codePoint));
        return displayable.toString();
    }

    /**
     * Creates the AWT font of a specification.
     *
     * @param spec specification of the font
     * @return the font
     */
    private static Font toAwtFont(FontSpecDto spec) {
        Font font = new Font(spec.font().family(), spec.font().style(), 1).deriveFont(spec.pixelSize());
        if (spec.stretchX() != 1.0) {
            font = font.deriveFont(AffineTransform.getScaleInstance(spec.stretchX(), 1.0));
        }
        return font;
    }

}
