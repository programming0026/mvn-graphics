package com.juniverse.graphics.text;

import com.juniverse.graphics.dto.FontSpec;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

/**
 * Composite rasterizer that chooses the engine according to the font: some fonts
 * have their own rasterizer (for example, {@link FontName#DEFAULT} with the
 * bitmap font) and the rest use a general one.
 * <p>
 * It allows adding engines for new fonts without modifying the
 * existing classes (open/closed principle).
 */
public final class FontRoutingRasterizer implements GlyphRasterizer, UserFontRegistry {

    private final Map<FontName, GlyphRasterizer> routes;
    private final GlyphRasterizer fallback;
    private final UserFontRegistry userFonts;

    /**
     * @param routes   specific rasterizer for each font
     * @param fallback rasterizer for fonts without their own route
     */
    public FontRoutingRasterizer(Map<FontName, GlyphRasterizer> routes, GlyphRasterizer fallback) {
        this(routes, fallback, null);
    }

    /**
     * @param routes    specific rasterizer for each font
     * @param fallback  rasterizer for fonts without their own route
     * @param userFonts registry of the installed user fonts, or null if they are not supported
     */
    public FontRoutingRasterizer(Map<FontName, GlyphRasterizer> routes, GlyphRasterizer fallback,
                                 UserFontRegistry userFonts) {
        this.userFonts = userFonts;
        this.routes = routes.isEmpty() ? new EnumMap<>(FontName.class) : new EnumMap<>(routes);
        this.fallback = Objects.requireNonNull(fallback);
    }

    /**
     * Standard configuration: default font as a bitmap, Borland's stroke fonts from the
     * bundled SDL_bgi tables (and the user fonts, as strokes), and AWT for any other font.
     */
    public static FontRoutingRasterizer standard() {
        Map<FontName, GlyphRasterizer> routes = new EnumMap<>(FontName.class);
        routes.put(FontName.DEFAULT, new BitmapGlyphRasterizer());
        StrokeFontLibrary library = new StrokeFontLibrary();
        GlyphRasterizer strokes = new StrokeGlyphRasterizer(library);
        for (FontName font : FontName.values()) {
            if (font.isStroke() || font.isUser()) {
                routes.put(font, strokes);
            }
        }
        return new FontRoutingRasterizer(routes, new AwtGlyphRasterizer(), library);
    }

    @Override
    public TextMask render(String text, FontSpec spec) {
        return route(spec).render(text, spec);
    }

    @Override
    public int textWidth(String text, FontSpec spec) {
        return route(spec).textWidth(text, spec);
    }

    @Override
    public int textHeight(String text, FontSpec spec) {
        return route(spec).textHeight(text, spec);
    }

    @Override
    public int installUserFont(StrokeFont font) {
        return requireUserFonts().installUserFont(font);
    }

    @Override
    public boolean hasUserFont(int code) {
        return userFonts != null && userFonts.hasUserFont(code);
    }

    private UserFontRegistry requireUserFonts() {
        if (userFonts == null) {
            throw new UnsupportedOperationException("This text engine does not support user fonts");
        }
        return userFonts;
    }

    private GlyphRasterizer route(FontSpec spec) {
        return routes.getOrDefault(spec.font(), fallback);
    }
}
