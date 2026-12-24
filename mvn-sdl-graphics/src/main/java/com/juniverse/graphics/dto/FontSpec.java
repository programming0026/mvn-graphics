package com.juniverse.graphics.dto;

import com.juniverse.graphics.text.FontName;

/**
 * Concrete description of the font a text is rasterized with.
 *
 * @param font      BGI font
 * @param pixelSize font size in pixels. For the bundled stroke fonts, the height in pixels of the
 *                  character cell (nominal font height times the vertical magnification). For a
 *                  user font ({@link FontName#USER}), the vertical magnification itself
 * @param stretchX  horizontal stretch factor (1 = natural proportion)
 * @param userFont  BGI code of the installed font when {@code font} is {@link FontName#USER}, else 0
 */
public record FontSpec(FontName font, float pixelSize, double stretchX, int userFont) {

    /** Base size used as reference by {@code USER_CHAR_SIZE} (equivalent to charSize 4). */
    private static final int USER_REFERENCE_SIZE = 4;

    public FontSpec {
        if (pixelSize <= 0 || stretchX <= 0) {
            throw new IllegalArgumentException("Invalid font size");
        }
    }

    /** Specification of a built-in font (not a user font). */
    public FontSpec(FontName font, float pixelSize, double stretchX) {
        this(font, pixelSize, stretchX, 0);
    }

    /** Computes the specification from the current text settings. */
    public static FontSpec from(TextSettings settings, CharScale scale) {
        return from(settings, scale, false);
    }

    /**
     * Computes the specification from the current text settings.
     *
     * @param userScaleActive whether {@code setusercharsize} was called after the last {@code settextstyle}:
     *                        like Turbo C (and SDL_bgi), its factors are then the magnification whatever the
     *                        character size is, and the next {@code settextstyle} undoes it
     */
    public static FontSpec from(TextSettings settings, CharScale scale, boolean userScaleActive) {
        FontName font = settings.font();
        boolean user = settings.charSize() == TextSettings.USER_CHAR_SIZE;
        if (font.isUser()) {
            // SDL_bgi: charSize 0 uses the setusercharsize factors as the magnification itself;
            // otherwise it estimates it from the size (it is exactly 1 for charSize 4).
            if (user || userScaleActive) {
                return new FontSpec(font, (float) scale.scaleY(), scale.scaleX() / scale.scaleY(),
                        settings.userFont());
            }
            float size = settings.charSize();
            return new FontSpec(font, size * (size / 27f - 1f / 54f) + 26f / 54f, 1.0, settings.userFont());
        }
        if (font.isStroke()) {
            // SDL_bgi: charSize 0 uses the setusercharsize factors as the magnification itself.
            if (user || userScaleActive) {
                float size = (float) (font.nativeHeight() * scale.scaleY());
                return new FontSpec(font, Math.max(1f, size), scale.scaleX() / scale.scaleY());
            }
            return new FontSpec(font, font.heightForCharSize(settings.charSize()), 1.0);
        }
        if (user) {
            float size = (float) (font.baseSize() * USER_REFERENCE_SIZE * scale.scaleY());
            return new FontSpec(font, Math.max(1f, size), scale.scaleX() / scale.scaleY());
        }
        if (userScaleActive) {
            // SDL_bgi: the factors multiply the bare 8x8 cell
            float size = (float) (font.baseSize() * scale.scaleY());
            return new FontSpec(font, Math.max(1f, size), scale.scaleX() / scale.scaleY());
        }
        return new FontSpec(font, font.baseSize() * (float) settings.charSize(), 1.0);
    }
}
