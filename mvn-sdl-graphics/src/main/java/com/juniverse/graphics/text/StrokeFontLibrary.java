package com.juniverse.graphics.text;

import com.juniverse.graphics.dto.FontSpecDto;
import com.juniverse.graphics.enums.FontName;
import com.juniverse.graphics.exception.FontLoadException;
import com.juniverse.graphics.util.Constants;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Stroke fonts of the library: the ten Borland fonts bundled in {@code /fonts/} (loaded on first
 * use) and the user fonts installed at run time.
 */
public final class StrokeFontLibrary implements StrokeFontSource, UserFontRegistry {

    /** Maximum number of user fonts, as in SDL_bgi. */
    public static final int MAX_USER_FONTS = 20;

    /** Codec. */
    private final StrokeFontCodec codec = new StrokeFontCodec();
    /** Bundled. */
    private final Map<FontName, StrokeFont> bundled = new EnumMap<>(FontName.class);
    /** User fonts. */
    private final List<StrokeFont> userFonts = new ArrayList<>();

    /** {@inheritDoc} */
    @Override
    public synchronized StrokeFont load(FontSpecDto spec) {
        if (spec.font() == FontName.USER) {
            int index = spec.userFont() - FontName.USER.ordinal();
            if (index < 0 || index >= userFonts.size()) {
                throw new FontLoadException("Invalid font number: " + spec.userFont());
            }
            return userFonts.get(index);
        }
        StrokeFont cached = bundled.get(spec.font());
        if (cached == null) {
            cached = readBundled(spec.font());
            bundled.put(spec.font(), cached);
        }
        return cached;
    }

    /** {@inheritDoc} */
    @Override
    public synchronized int installUserFont(StrokeFont font) {
        if (userFonts.size() >= MAX_USER_FONTS) {
            throw new FontLoadException("Too many user fonts (maximum " + MAX_USER_FONTS + ")");
        }
        userFonts.add(font);
        return FontName.USER.ordinal() + userFonts.size() - 1;
    }

    /** {@inheritDoc} */
    @Override
    public synchronized boolean hasUserFont(int code) {
        int index = code - FontName.USER.ordinal();
        return index >= 0 && index < userFonts.size();
    }

    /**
     * Loads a font bundled with the library.
     *
     * @param font font to use
     * @return the font
     */
    private StrokeFont readBundled(FontName font) {
        if (!font.isStroke()) {
            throw new FontLoadException(Constants.NOT_STROKE_FONT_MESSAGE + font);
        }
        String path = "/fonts/" + font.resourceName() + ".fnt";
        try (InputStream in = StrokeFontLibrary.class.getResourceAsStream(path)) {
            if (in == null) {
                throw new FontLoadException("Font resource not found: " + path);
            }
            return codec.read(in, path);
        } catch (IOException e) {
            throw new FontLoadException("Cannot read font resource " + path, e);
        }
    }
}
