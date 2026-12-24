package com.juniverse.graphics.testing;

import com.juniverse.graphics.dto.SizeDto;
import com.juniverse.graphics.enums.ScalingMode;
import com.juniverse.graphics.platform.Display;
import com.juniverse.graphics.raster.FrameBuffer;

/** Fake window that counts the presentations. */
public final class FakeDisplay implements Display {
    /** Identifier. */
    private final int id;
    /** Present count. */
    private int presentCount;
    /** Last border ARGB. */
    private int lastBorderArgb;
    /** Scaling mode. */
    private ScalingMode scalingMode = ScalingMode.RESIZE;
    /** Output size. */
    private SizeDto outputSize;
    /** Last page size. */
    private SizeDto lastPageSize;
    /** Closed. */
    private boolean closed;
    /** Last title. */
    private String title;

    /**
     * Creates a new {@code FakeDisplay}.
     *
     * @param id identifier of the window
     * @param outputSize the output size
     */
    public FakeDisplay(int id, SizeDto outputSize) {
        this.id = id;
        this.outputSize = outputSize;
    }

    /** {@inheritDoc} */
    @Override
    public SizeDto outputSize() {
        return outputSize;
    }

    /** Simulates the user resizing the window. */
    public void setOutputSize(SizeDto outputSize) {
        this.outputSize = outputSize;
    }

    /** Size of the last presented page. */
    public SizeDto lastPageSize() {
        return lastPageSize;
    }

    /** {@inheritDoc} */
    @Override
    public int id() {
        return id;
    }

    /** {@inheritDoc} */
    @Override
    public void present(FrameBuffer page, SizeDto area, int borderArgb) {
        presentCount++;
        lastBorderArgb = borderArgb;
        lastPageSize = area;
    }

    /** {@inheritDoc} */
    @Override
    public void setScalingMode(ScalingMode mode) {
        scalingMode = mode;
    }

    /**
     * Last border ARGB.
     *
     * @return the last border ARGB
     */
    public int lastBorderArgb() {
        return lastBorderArgb;
    }

    /**
     * Scaling mode.
     *
     * @return the scaling mode
     */
    public ScalingMode scalingMode() {
        return scalingMode;
    }

    /** {@inheritDoc} */
    @Override
    public void setTitle(String title) {
        this.title = title;
    }

    /**
     * Last title set on the window.
     *
     * @return the title, or {@code null} if it was never changed
     */
    public String title() {
        return title;
    }

    /** {@inheritDoc} */
    @Override
    public void close() {
        closed = true;
    }

    /**
     * Present count.
     *
     * @return the present count
     */
    public int presentCount() {
        return presentCount;
    }

    /**
     * Tells whether it is closed.
     *
     * @return whether it is closed
     */
    public boolean isClosed() {
        return closed;
    }
}
