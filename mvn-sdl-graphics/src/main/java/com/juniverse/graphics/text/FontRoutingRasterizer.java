package com.juniverse.graphics.text;

import com.juniverse.graphics.dto.FontSpecDto;
import com.juniverse.graphics.enums.FontName;
import com.juniverse.graphics.util.Constants;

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

    /** Routes. */
    private final Map<FontName, GlyphRasterizer> routes;
    /** Fallback. */
    private final GlyphRasterizer fallback;
    /** User fonts. */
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
     *
     * @return the rasterizer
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

    /** {@inheritDoc} */
    @Override
    public TextMask render(String text, FontSpecDto spec) {
        return route(spec).render(text, spec);
    }

    /** {@inheritDoc} */
    @Override
    public int textWidth(String text, FontSpecDto spec) {
        return route(spec).textWidth(text, spec);
    }

    /** {@inheritDoc} */
    @Override
    public int textHeight(String text, FontSpecDto spec) {
        return route(spec).textHeight(text, spec);
    }

    /** {@inheritDoc} */
    @Override
    public int installUserFont(StrokeFont font) {
        return requireUserFonts().installUserFont(font);
    }

    /** {@inheritDoc} */
    @Override
    public boolean hasUserFont(int code) {
        return userFonts != null && userFonts.hasUserFont(code);
    }

    /**
     * Returns the user font registry or fails.
     *
     * @return the registry
     */
    private UserFontRegistry requireUserFonts() {
        if (userFonts == null) {
            throw new UnsupportedOperationException(Constants.NO_USER_FONTS_MESSAGE);
        }
        return userFonts;
    }

    /**
     * Rasterizer in charge of a specification.
     *
     * @param spec specification of the font
     * @return the rasterizer
     */
    private GlyphRasterizer route(FontSpecDto spec) {
        return routes.getOrDefault(spec.font(), fallback);
    }
}
