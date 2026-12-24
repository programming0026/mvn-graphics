package com.juniverse.graphics.text;

import com.juniverse.graphics.drawing.DrawingContext;
import com.juniverse.graphics.dto.CharScaleDto;
import com.juniverse.graphics.dto.FontSpecDto;
import com.juniverse.graphics.dto.PointDto;
import com.juniverse.graphics.dto.TextSettingsDto;
import com.juniverse.graphics.enums.FontName;
import com.juniverse.graphics.enums.HorizontalAlignment;
import com.juniverse.graphics.enums.RasterOperation;
import com.juniverse.graphics.enums.TextDirection;
import com.juniverse.graphics.enums.VerticalAlignment;

import java.util.Objects;

/**
 * Implementation of {@link TextOperations}.
 * <p>
 * It depends on the {@link GlyphRasterizer} abstraction to obtain the glyphs,
 * so the font engine can be freely replaced.
 */
public final class TextDrawer implements TextOperations {

    /** Context. */
    private final DrawingContext context;
    /** Text state. */
    private final TextState textState;
    /** Rasterizer. */
    private final GlyphRasterizer rasterizer;

    /**
     * Creates a new {@code TextDrawer}.
     *
     * @param context the context
     * @param textState the text state
     * @param rasterizer the rasterizer
     */
    public TextDrawer(DrawingContext context, TextState textState, GlyphRasterizer rasterizer) {
        this.context = Objects.requireNonNull(context);
        this.textState = Objects.requireNonNull(textState);
        this.rasterizer = Objects.requireNonNull(rasterizer);
    }

    /** {@inheritDoc} */
    @Override
    public void outText(String text) {
        PointDto position = context.state().position();
        outTextXY(position.x(), position.y(), text);
        TextSettingsDto settings = textState.settings();
        if (settings.direction() == TextDirection.HORIZONTAL && settings.horizontal() == HorizontalAlignment.LEFT) {
            context.state().setPosition(position.translate(textWidth(text), 0));
        }
    }

    /**
     * {@inheritDoc}
     * <p>
     * Horizontal text is justified with the metric size (as {@code textwidth} and
     * {@code textheight}), not with the pixels drawn.
     */
    @Override
    public void outTextXY(int x, int y, String text) {
        TextSettingsDto settings = textState.settings();
        FontSpecDto spec = textState.fontSpec();
        TextMask mask = rasterizer.render(text, spec);
        int justifyWidth;
        int justifyHeight;
        if (settings.direction() == TextDirection.VERTICAL) {
            mask = mask.rotateCounterClockwise();
            justifyWidth = mask.width();
            justifyHeight = mask.height();
        } else {
            justifyWidth = rasterizer.textWidth(text, spec);
            justifyHeight = rasterizer.textHeight(text, spec);
        }
        int originX = x + settings.horizontal().offset(justifyWidth);
        int originY = y + settings.vertical().offset(justifyHeight);
        int argb = context.state().colorArgb();
        for (int row = 0; row < mask.height(); row++) {
            for (int column = 0; column < mask.width(); column++) {
                if (mask.isSet(column, row)) {
                    context.canvas().plot(originX + column, originY + row, argb, RasterOperation.COPY);
                }
            }
        }
        context.changed();
    }

    /** {@inheritDoc} */
    @Override
    public int textWidth(String text) {
        return rasterizer.textWidth(text, textState.fontSpec());
    }

    /** {@inheritDoc} */
    @Override
    public int textHeight(String text) {
        return rasterizer.textHeight(text, textState.fontSpec());
    }

    /** {@inheritDoc} */
    @Override
    public void setTextStyle(FontName font, TextDirection direction, int charSize) {
        textState.setSettings(textState.settings().withStyle(font, direction, charSize));
        textState.setUserScaleActive(false);
    }

    /** {@inheritDoc} */
    @Override
    public void setUserFontStyle(int fontCode, TextDirection direction, int charSize) {
        textState.setSettings(textState.settings().withUserFont(fontCode, direction, charSize));
        textState.setUserScaleActive(false);
    }

    /** {@inheritDoc} */
    @Override
    public void setTextJustify(HorizontalAlignment horizontal, VerticalAlignment vertical) {
        textState.setSettings(textState.settings().withJustification(horizontal, vertical));
    }

    /** {@inheritDoc} */
    @Override
    public void setUserCharSize(int multX, int divX, int multY, int divY) {
        textState.setCharScale(new CharScaleDto(multX, divX, multY, divY));
        textState.setUserScaleActive(true);
    }

    /** {@inheritDoc} */
    @Override
    public TextSettingsDto textSettings() {
        return textState.settings();
    }
}
