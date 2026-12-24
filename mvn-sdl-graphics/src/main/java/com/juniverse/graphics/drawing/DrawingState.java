package com.juniverse.graphics.drawing;

import com.juniverse.graphics.color.Palette;
import com.juniverse.graphics.dto.ArcCoordinatesDto;
import com.juniverse.graphics.dto.AspectRatioDto;
import com.juniverse.graphics.dto.FillSettingsDto;
import com.juniverse.graphics.dto.LineSettingsDto;
import com.juniverse.graphics.dto.PointDto;
import com.juniverse.graphics.dto.ViewportDto;
import com.juniverse.graphics.enums.BgiColor;
import com.juniverse.graphics.enums.FillPattern;
import com.juniverse.graphics.enums.RasterOperation;
import com.juniverse.graphics.style.PatternMask;

import java.util.Objects;

/**
 * Graphics state of a window: colors, styles, viewport and current position.
 * <p>
 * Equivalent to the drawing part of WinBGI's {@code WindowData}
 * structure. It only stores data; it draws nothing.
 */
public final class DrawingState {

    /** Screen width. */
    private int screenWidth;
    /** Screen height. */
    private int screenHeight;
    /** Palette. */
    private final Palette palette = new Palette();

    /** Color. */
    private int color;
    /** Background color. */
    private int backgroundColor;
    /** Line settings. */
    private LineSettingsDto lineSettings;
    /** Fill settings. */
    private FillSettingsDto fillSettings;
    /** User fill pattern. */
    private PatternMask userFillPattern;
    /** Write mode. */
    private RasterOperation writeMode;
    /** Viewport. */
    private ViewportDto viewport;
    /** Position. */
    private PointDto position;
    /** Last arc. */
    private ArcCoordinatesDto lastArc;
    /** Aspect ratio. */
    private AspectRatioDto aspectRatio;

    /**
     * Creates a new {@code DrawingState}.
     *
     * @param screenWidth the screen width
     * @param screenHeight the screen height
     */
    public DrawingState(int screenWidth, int screenHeight) {
        this.screenWidth = screenWidth;
        this.screenHeight = screenHeight;
        reset();
    }

    /** Restores all default values (equivalent to {@code graphdefaults}). */
    public void reset() {
        palette.reset();
        color = BgiColor.WHITE.code();
        backgroundColor = BgiColor.BLACK.code();
        lineSettings = LineSettingsDto.DEFAULT;
        fillSettings = FillSettingsDto.DEFAULT;
        userFillPattern = FillPattern.SOLID.mask();
        writeMode = RasterOperation.COPY;
        viewport = ViewportDto.fullScreen(screenWidth, screenHeight);
        position = new PointDto(0, 0);
        lastArc = ArcCoordinatesDto.EMPTY;
        aspectRatio = AspectRatioDto.SQUARE;
    }

    /**
     * Updates the screen size (for example, when maximizing the
     * window). If the viewport covered the whole screen, it grows with it.
     *
     * @param width width in pixels
     * @param height height in pixels
     */
    public void resizeScreen(int width, int height) {
        boolean fullScreenViewport = viewport.equals(ViewportDto.fullScreen(screenWidth, screenHeight));
        screenWidth = width;
        screenHeight = height;
        if (fullScreenViewport) {
            viewport = ViewportDto.fullScreen(width, height);
        }
    }

    /**
     * Screen width.
     *
     * @return the screen width
     */
    public int screenWidth() {
        return screenWidth;
    }

    /**
     * Screen height.
     *
     * @return the screen height
     */
    public int screenHeight() {
        return screenHeight;
    }

    /**
     * Palette.
     *
     * @return the palette
     */
    public Palette palette() {
        return palette;
    }

    /**
     * Color.
     *
     * @return the color
     */
    public int color() {
        return color;
    }

    /**
     * Sets the color.
     *
     * @param colorCode BGI color index or encoded RGB color
     */
    public void setColor(int colorCode) {
        this.color = colorCode;
    }

    /**
     * Current drawing color converted to ARGB.
     *
     * @return the ARGB pixel
     */
    public int colorArgb() {
        return palette.toArgb(color);
    }

    /**
     * Background color.
     *
     * @return the background color
     */
    public int backgroundColor() {
        return backgroundColor;
    }

    /**
     * Sets the background color.
     *
     * @param colorCode BGI color index or encoded RGB color
     */
    public void setBackgroundColor(int colorCode) {
        this.backgroundColor = colorCode;
    }

    /**
     * Current background color converted to ARGB.
     *
     * @return the ARGB pixel
     */
    public int backgroundArgb() {
        return palette.toArgb(backgroundColor);
    }

    /**
     * Line settings.
     *
     * @return the line settings
     */
    public LineSettingsDto lineSettings() {
        return lineSettings;
    }

    /**
     * Sets the line settings.
     *
     * @param lineSettings the line settings
     */
    public void setLineSettings(LineSettingsDto lineSettings) {
        this.lineSettings = Objects.requireNonNull(lineSettings);
    }

    /**
     * Fill settings.
     *
     * @return the fill settings
     */
    public FillSettingsDto fillSettings() {
        return fillSettings;
    }

    /**
     * Sets the fill settings.
     *
     * @param fillSettings the fill settings
     */
    public void setFillSettings(FillSettingsDto fillSettings) {
        this.fillSettings = Objects.requireNonNull(fillSettings);
    }

    /**
     * User fill pattern.
     *
     * @return the user fill pattern
     */
    public PatternMask userFillPattern() {
        return userFillPattern;
    }

    /**
     * Sets the user fill pattern.
     *
     * @param userFillPattern the user fill pattern
     */
    public void setUserFillPattern(PatternMask userFillPattern) {
        this.userFillPattern = Objects.requireNonNull(userFillPattern);
    }

    /**
     * Effective fill mask according to the current pattern.
     *
     * @return the mask
     */
    public PatternMask activeFillMask() {
        return fillSettings.pattern() == FillPattern.USER ? userFillPattern : fillSettings.pattern().mask();
    }

    /**
     * Write mode.
     *
     * @return the write mode
     */
    public RasterOperation writeMode() {
        return writeMode;
    }

    /**
     * Sets the write mode.
     *
     * @param writeMode the write mode
     */
    public void setWriteMode(RasterOperation writeMode) {
        this.writeMode = Objects.requireNonNull(writeMode);
    }

    /**
     * Viewport.
     *
     * @return the viewport
     */
    public ViewportDto viewport() {
        return viewport;
    }

    /**
     * Sets the viewport.
     *
     * @param viewport the viewport
     */
    public void setViewport(ViewportDto viewport) {
        this.viewport = Objects.requireNonNull(viewport);
    }

    /**
     * Current position (CP), relative to the viewport.
     *
     * @return the position
     */
    public PointDto position() {
        return position;
    }

    /**
     * Sets the position.
     *
     * @param position position to adjust
     */
    public void setPosition(PointDto position) {
        this.position = Objects.requireNonNull(position);
    }

    /**
     * Last arc.
     *
     * @return the last arc
     */
    public ArcCoordinatesDto lastArc() {
        return lastArc;
    }

    /**
     * Sets the last arc.
     *
     * @param lastArc the last arc
     */
    public void setLastArc(ArcCoordinatesDto lastArc) {
        this.lastArc = Objects.requireNonNull(lastArc);
    }

    /**
     * Aspect ratio.
     *
     * @return the aspect ratio
     */
    public AspectRatioDto aspectRatio() {
        return aspectRatio;
    }

    /**
     * Sets the aspect ratio.
     *
     * @param aspectRatio the aspect ratio
     */
    public void setAspectRatio(AspectRatioDto aspectRatio) {
        this.aspectRatio = Objects.requireNonNull(aspectRatio);
    }
}
