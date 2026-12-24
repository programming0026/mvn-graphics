package com.juniverse.graphics.drawing;

import com.juniverse.graphics.dto.PointDto;
import com.juniverse.graphics.dto.ViewportDto;
import com.juniverse.graphics.raster.FrameBuffer;

import java.util.Objects;
import java.util.function.Supplier;

/**
 * Implementation of {@link ScreenOperations}.
 * <p>
 * Unlike the other painters, it needs direct access to the active
 * page because {@code cleardevice} ignores the viewport.
 */
public final class ScreenClearer implements ScreenOperations {

    /** Context. */
    private final DrawingContext context;
    /** Active page. */
    private final Supplier<FrameBuffer> activePage;

    /**
     * Creates a new {@code ScreenClearer}.
     *
     * @param context the context
     * @param activePage the active page
     */
    public ScreenClearer(DrawingContext context, Supplier<FrameBuffer> activePage) {
        this.context = Objects.requireNonNull(context);
        this.activePage = Objects.requireNonNull(activePage);
    }

    /** {@inheritDoc} */
    @Override
    public void clearDevice() {
        DrawingState state = context.state();
        activePage.get().fill(state.backgroundArgb());
        state.setPosition(new PointDto(0, 0));
        context.changed();
    }

    /** {@inheritDoc} */
    @Override
    public void clearViewport() {
        DrawingState state = context.state();
        ViewportDto vp = state.viewport();
        FrameBuffer page = activePage.get();
        int background = state.backgroundArgb();
        for (int y = Math.max(0, vp.top()); y <= Math.min(page.height() - 1, vp.bottom()); y++) {
            for (int x = Math.max(0, vp.left()); x <= Math.min(page.width() - 1, vp.right()); x++) {
                page.set(x, y, background);
            }
        }
        state.setPosition(new PointDto(0, 0));
        context.changed();
    }
}
