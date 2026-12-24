package com.juniverse.graphics.text;

import com.juniverse.graphics.dto.FontSpec;

/**
 * Provides the stroke fonts to {@link StrokeGlyphRasterizer}. Allows loading them from the
 * classpath, files or memory (tests) without changing the rasterizer.
 */
public interface StrokeFontSource {

    /** Stroke font that the specification asks for (a bundled font or an installed user font). */
    StrokeFont load(FontSpec spec);
}
