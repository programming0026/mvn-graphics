package com.juniverse.graphics.dto;

import com.juniverse.graphics.image.ImageFileStore;
import com.juniverse.graphics.text.GlyphRasterizer;

/**
 * Shared services that every window uses to draw text and to handle image files.
 *
 * @param glyphs    text rasterization engine
 * @param fileStore image file storage
 */
public record RenderingServicesDto(GlyphRasterizer glyphs, ImageFileStore fileStore) {
}
