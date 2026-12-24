package com.juniverse.graphics.drawing;

import com.juniverse.graphics.dto.ArcCoordinatesDto;
import com.juniverse.graphics.dto.PointDto;
import com.juniverse.graphics.raster.Canvas;
import com.juniverse.graphics.raster.EllipseRasterizer;

import java.util.List;

/**
 * Implementation of {@link ShapeOperations} on a {@link DrawingContext}.
 */
public final class ShapeDrawer implements ShapeOperations {

    /** Context. */
    private final DrawingContext context;
    /** Stroke. */
    private final StrokePainter stroke;

    /**
     * Creates a new {@code ShapeDrawer}.
     *
     * @param context the context
     */
    public ShapeDrawer(DrawingContext context) {
        this.context = context;
        this.stroke = new StrokePainter(context);
    }

    /** {@inheritDoc} */
    @Override
    public void putPixel(int x, int y, int colorCode) {
        DrawingState state = context.state();
        context.canvas().plot(x, y, state.palette().toArgb(colorCode), state.writeMode());
        context.changed();
    }

    /** {@inheritDoc} */
    @Override
    public int getPixel(int x, int y) {
        int argb = context.canvas().read(x, y);
        return argb == Canvas.OUTSIDE ? 0 : context.state().palette().toColorCode(argb);
    }

    /** {@inheritDoc} */
    @Override
    public void rectangle(int left, int top, int right, int bottom) {
        stroke.strokePolyline(List.of(
                new PointDto(left, top), new PointDto(right, top),
                new PointDto(right, bottom), new PointDto(left, bottom),
                new PointDto(left, top)));
        context.changed();
    }

    /** {@inheritDoc} */
    @Override
    public void circle(int x, int y, int radius) {
        stroke.strokeArc(x, y, 0, 360, radius, radius);
        context.changed();
    }

    /** {@inheritDoc} */
    @Override
    public void arc(int x, int y, int startAngle, int endAngle, int radius) {
        ellipse(x, y, startAngle, endAngle, radius, radius);
    }

    /** {@inheritDoc} */
    @Override
    public void ellipse(int x, int y, int startAngle, int endAngle, int radiusX, int radiusY) {
        stroke.strokeArc(x, y, startAngle, endAngle, radiusX, radiusY);
        rememberArc(context.state(), x, y, startAngle, endAngle, radiusX, radiusY);
        context.changed();
    }

    /** {@inheritDoc} */
    @Override
    public void drawPoly(List<PointDto> points) {
        if (points.isEmpty()) {
            return;
        }
        stroke.strokePolyline(points);
        context.changed();
    }

    /**
     * Stores the arc endpoints for {@code getarccoords}.
     *
     * @param state graphics state
     * @param x x coordinate, in pixels
     * @param y y coordinate, in pixels
     * @param radiusX horizontal radius
     * @param radiusY vertical radius
     * @param startAngle start angle in degrees
     * @param endAngle end angle in degrees
     */
    public static void rememberArc(DrawingState state, int x, int y, int startAngle, int endAngle,
                            int radiusX, int radiusY) {
        PointDto start = EllipseRasterizer.pointAt(x, y, radiusX, radiusY, startAngle);
        PointDto end = EllipseRasterizer.pointAt(x, y, radiusX, radiusY, endAngle);
        state.setLastArc(new ArcCoordinatesDto(x, y, start.x(), start.y(), end.x(), end.y()));
    }
}
