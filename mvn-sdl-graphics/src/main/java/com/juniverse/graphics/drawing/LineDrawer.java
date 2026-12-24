package com.juniverse.graphics.drawing;

import com.juniverse.graphics.dto.PointDto;

import java.util.List;

/**
 * Implementation of {@link LineOperations} on a {@link DrawingContext}.
 */
public final class LineDrawer implements LineOperations {

    /** Context. */
    private final DrawingContext context;
    /** Stroke. */
    private final StrokePainter stroke;

    /**
     * Creates a new {@code LineDrawer}.
     *
     * @param context the context
     */
    public LineDrawer(DrawingContext context) {
        this.context = context;
        this.stroke = new StrokePainter(context);
    }

    /** {@inheritDoc} */
    @Override
    public void line(int x1, int y1, int x2, int y2) {
        stroke.strokePolyline(List.of(new PointDto(x1, y1), new PointDto(x2, y2)));
        context.changed();
    }

    /** {@inheritDoc} */
    @Override
    public void lineTo(int x, int y) {
        PointDto from = context.state().position();
        line(from.x(), from.y(), x, y);
        moveTo(x, y);
    }

    /** {@inheritDoc} */
    @Override
    public void lineRel(int dx, int dy) {
        PointDto from = context.state().position();
        lineTo(from.x() + dx, from.y() + dy);
    }

    /** {@inheritDoc} */
    @Override
    public void moveTo(int x, int y) {
        context.state().setPosition(new PointDto(x, y));
    }

    /** {@inheritDoc} */
    @Override
    public void moveRel(int dx, int dy) {
        context.state().setPosition(context.state().position().translate(dx, dy));
    }

    /** {@inheritDoc} */
    @Override
    public int getX() {
        return context.state().position().x();
    }

    /** {@inheritDoc} */
    @Override
    public int getY() {
        return context.state().position().y();
    }
}
