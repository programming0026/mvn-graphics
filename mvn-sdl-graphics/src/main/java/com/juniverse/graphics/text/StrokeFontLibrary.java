package com.juniverse.graphics.text;

import com.juniverse.graphics.dto.FontSpec;
import com.juniverse.graphics.exception.FontLoadException;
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

    private final StrokeFontCodec codec = new StrokeFontCodec();
    private final Map<FontName, StrokeFont> bundled = new EnumMap<>(FontName.class);
    private final List<StrokeFont> userFonts = new ArrayList<>();

    @Override
    public synchronized StrokeFont load(FontSpec spec) {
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

    @Override
    public synchronized int installUserFont(StrokeFont font) {
        if (userFonts.size() >= MAX_USER_FONTS) {
            throw new FontLoadException("Too many user fonts (maximum " + MAX_USER_FONTS + ")");
        }
        userFonts.add(font);
        return FontName.USER.ordinal() + userFonts.size() - 1;
    }

    @Override
    public synchronized boolean hasUserFont(int code) {
        int index = code - FontName.USER.ordinal();
        return index >= 0 && index < userFonts.size();
    }

    private StrokeFont readBundled(FontName font) {
        if (!font.isStroke()) {
            throw new FontLoadException("Not a stroke font: " + font);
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
