package com.juniverse.graphics.platform;

import com.juniverse.graphics.dto.SizeDto;
import com.juniverse.graphics.enums.ScalingMode;
import com.juniverse.graphics.raster.FrameBuffer;

/**
 * Native window able to show the content of a page.
 */
public interface Display extends AutoCloseable {

    /**
     * Native identifier the platform uses to label events.
     *
     * @return the identifier
     */
    int id();

    /**
     * Shows the top-left region of the page on screen. If the
     * region size changed since the last time, the window adapts.
     *
     * @param page       page to show
     * @param area       visible region (may be smaller than the page)
     * @param borderArgb ARGB color of the window area not covered by the page
     */
    void present(FrameBuffer page, SizeDto area, int borderArgb);

    /**
     * Actual size in pixels of the window's client area.
     *
     * @return the size
     */
    SizeDto outputSize();

    /**
     * Changes how the page fits the window.
     *
     * @param mode mode to apply
     */
    void setScalingMode(ScalingMode mode);

    /**
     * Changes the window title.
     *
     * @param title title to show
     */
    void setTitle(String title);

    /** Releases the native resources of the window. */
    @Override
    void close();
}
