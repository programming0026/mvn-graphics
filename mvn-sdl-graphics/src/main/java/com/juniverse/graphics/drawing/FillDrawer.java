package com.juniverse.graphics.drawing;

import com.juniverse.graphics.dto.PointDto;
import com.juniverse.graphics.dto.RectDto;
import com.juniverse.graphics.raster.EllipseRasterizer;
import com.juniverse.graphics.raster.FloodFillRasterizer;
import com.juniverse.graphics.raster.PixelSet;
import com.juniverse.graphics.raster.PolygonRasterizer;

import java.util.ArrayList;
import java.util.List;

/**
 * Implementation of {@link FillOperations} on a {@link DrawingContext}.
 */
public final class FillDrawer implements FillOperations {

    /** Depth angle of {@code bar3d} (30°, same as BGI). */
    private static final double BAR3D_ANGLE = Math.toRadians(30.0);

    /** Context. */
    private final DrawingContext context;
    /** Stroke. */
    private final StrokePainter stroke;
    /** Pattern. */
    private final PatternPainter pattern;

    /**
     * Creates a new {@code FillDrawer}.
     *
     * @param context the context
     */
    public FillDrawer(DrawingContext context) {
        this.context = context;
        this.stroke = new StrokePainter(context);
        this.pattern = new PatternPainter(context);
    }

    /** {@inheritDoc} */
    @Override
    public void bar(int left, int top, int right, int bottom) {
        fillRect(new RectDto(left, top, right, bottom).normalized());
        context.changed();
    }

    /** {@inheritDoc} */
    @Override
    public void bar3d(int left, int top, int right, int bottom, int depth, boolean drawTop) {
        RectDto box = new RectDto(left, top, right, bottom).normalized();
        fillRect(box);
        int dy = (int) (depth * Math.tan(BAR3D_ANGLE));
        List<PointDto> outline = new ArrayList<>(List.of(
                new PointDto(box.left(), box.top()), new PointDto(box.right(), box.top()),
                new PointDto(box.right(), box.bottom()), new PointDto(box.left(), box.bottom()),
                new PointDto(box.left(), box.top())));
        stroke.strokePolyline(outline);
        if (depth != 0) {
            stroke.strokePolyline(List.of(
                    new PointDto(box.right(), box.bottom()),
                    new PointDto(box.right() + depth, box.bottom() - dy),
                    new PointDto(box.right() + depth, box.top() - dy),
                    new PointDto(box.right(), box.top())));
            if (drawTop) {
                stroke.strokePolyline(List.of(
                        new PointDto(box.right() + depth, box.top() - dy),
                        new PointDto(box.left() + depth, box.top() - dy),
                        new PointDto(box.left(), box.top())));
            }
        }
        context.changed();
    }

    /** {@inheritDoc} */
    @Override
    public void fillEllipse(int x, int y, int radiusX, int radiusY) {
        EllipseRasterizer.fillEllipse(x, y, radiusX, radiusY, pattern);
        stroke.strokeArc(x, y, 0, 360, radiusX, radiusY);
        context.changed();
    }

    /** {@inheritDoc} */
    @Override
    public void fillPoly(List<PointDto> points) {
        if (points.isEmpty()) {
            return;
        }
        PolygonRasterizer.fill(points, pattern);
        List<PointDto> closed = new ArrayList<>(points);
        closed.add(points.get(0));
        stroke.strokePolyline(closed);
        context.changed();
    }

    /** {@inheritDoc} */
    @Override
    public void pieSlice(int x, int y, int startAngle, int endAngle, int radius) {
        sector(x, y, startAngle, endAngle, radius, radius);
    }

    /** {@inheritDoc} */
    @Override
    public void sector(int x, int y, int startAngle, int endAngle, int radiusX, int radiusY) {
        List<PointDto> polygon = new ArrayList<>();
        polygon.add(new PointDto(x, y));
        polygon.addAll(EllipseRasterizer.arcVertices(x, y, radiusX, radiusY, startAngle, endAngle));
        PolygonRasterizer.fill(polygon, pattern);

        PointDto start = EllipseRasterizer.pointAt(x, y, radiusX, radiusY, startAngle);
        PointDto end = EllipseRasterizer.pointAt(x, y, radiusX, radiusY, endAngle);
        PixelSet outline = new PixelSet();
        stroke.addArc(outline, x, y, startAngle, endAngle, radiusX, radiusY);
        stroke.addSolidLine(outline, x, y, start.x(), start.y());
        stroke.addSolidLine(outline, x, y, end.x(), end.y());
        stroke.paint(outline);

        ShapeDrawer.rememberArc(context.state(), x, y, startAngle, endAngle, radiusX, radiusY);
        context.changed();
    }

    /** {@inheritDoc} */
    @Override
    public void floodFill(int x, int y, int borderColorCode) {
        int border = context.state().palette().toArgb(borderColorCode);
        FloodFillRasterizer.fill(context.canvas(), x, y, border, pattern);
        context.changed();
    }

    /**
     * Fills a rectangle with the current pattern.
     *
     * @param box box to paint
     */
    private void fillRect(RectDto box) {
        for (int row = box.top(); row <= box.bottom(); row++) {
            pattern.accept(row, box.left(), box.right());
        }
    }
}
