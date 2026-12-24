package com.juniverse.graphics.examples.screenshot;

import com.juniverse.graphics.dto.SizeDto;
import com.juniverse.graphics.enums.ScalingMode;
import com.juniverse.graphics.platform.Display;
import com.juniverse.graphics.raster.FrameBuffer;

import java.util.function.BiConsumer;

/** Fake window that reports every presented page. */
public final class CaptureDisplay implements Display {

    /** Window identifier. */
    private final int id;
    /** Fixed size of the window. */
    private final SizeDto outputSize;
    /** Receives each presented page and its area. */
    private final BiConsumer<FrameBuffer, SizeDto> onPresent;

    /**
     * Creates the window.
     *
     * @param id         window identifier
     * @param outputSize fixed size of the window
     * @param onPresent  receives each presented page and its area
     */
    public CaptureDisplay(int id, SizeDto outputSize, BiConsumer<FrameBuffer, SizeDto> onPresent) {
        this.id = id;
        this.outputSize = outputSize;
        this.onPresent = onPresent;
    }

    /** {@inheritDoc} */
    @Override
    public int id() {
        return id;
    }

    /** {@inheritDoc} */
    @Override
    public void present(FrameBuffer page, SizeDto area, int borderArgb) {
        onPresent.accept(page, area);
    }

    /** {@inheritDoc} */
    @Override
    public SizeDto outputSize() {
        return outputSize;
    }

    /** Does nothing: the capture size is always that of the logical page. */
    @Override
    public void setScalingMode(ScalingMode mode) {
    }

    /** Does nothing: captures do not include the title. */
    @Override
    public void setTitle(String title) {
    }

    /** Does nothing: there is nothing to release. */
    @Override
    public void close() {
    }
}
