package com.juniverse.graphics.raster;

import com.juniverse.graphics.dto.RectDto;
import com.juniverse.graphics.dto.ViewportDto;
import com.juniverse.graphics.enums.RasterOperation;

import java.util.Objects;
import java.util.function.Supplier;

/**
 * Implementation of {@link Canvas} that translates coordinates to the current
 * viewport and applies clipping on the active page.
 * <p>
 * The page and the viewport are obtained through suppliers so that the canvas
 * always draws on the current active page without needing to be recreated.
 */
public final class ViewportCanvas implements Canvas {

    /** Target. */
    private final Supplier<FrameBuffer> target;
    /** Viewport. */
    private final Supplier<ViewportDto> viewport;

    /**
     * Creates a new {@code ViewportCanvas}.
     *
     * @param target destination of the data
     * @param viewport the viewport
     */
    public ViewportCanvas(Supplier<FrameBuffer> target, Supplier<ViewportDto> viewport) {
        this.target = Objects.requireNonNull(target);
        this.viewport = Objects.requireNonNull(viewport);
    }

    /** {@inheritDoc} */
    @Override
    public int width() {
        return viewport.get().width();
    }

    /** {@inheritDoc} */
    @Override
    public int height() {
        return viewport.get().height();
    }

    /** {@inheritDoc} */
    @Override
    public RectDto drawableBounds() {
        ViewportDto vp = viewport.get();
        FrameBuffer page = target.get();
        int left = -vp.left();
        int top = -vp.top();
        int right = page.width() - 1 - vp.left();
        int bottom = page.height() - 1 - vp.top();
        if (vp.clip()) {
            left = Math.max(left, 0);
            top = Math.max(top, 0);
            right = Math.min(right, vp.width() - 1);
            bottom = Math.min(bottom, vp.height() - 1);
        }
        return new RectDto(left, top, right, bottom);
    }

    /** {@inheritDoc} */
    @Override
    public boolean isDrawable(int x, int y) {
        ViewportDto vp = viewport.get();
        int ax = vp.left() + x;
        int ay = vp.top() + y;
        if (vp.clip() && !vp.containsAbsolute(ax, ay)) {
            return false;
        }
        return target.get().contains(ax, ay);
    }

    /** {@inheritDoc} */
    @Override
    public void plot(int x, int y, int argb, RasterOperation operation) {
        if (!isDrawable(x, y)) {
            return;
        }
        ViewportDto vp = viewport.get();
        FrameBuffer page = target.get();
        int ax = vp.left() + x;
        int ay = vp.top() + y;
        page.set(ax, ay, operation.apply(page.get(ax, ay), argb));
    }

    /** {@inheritDoc} */
    @Override
    public int read(int x, int y) {
        if (!isDrawable(x, y)) {
            return OUTSIDE;
        }
        ViewportDto vp = viewport.get();
        return target.get().get(vp.left() + x, vp.top() + y);
    }
}
