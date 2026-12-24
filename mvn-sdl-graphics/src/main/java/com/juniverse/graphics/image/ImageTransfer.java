package com.juniverse.graphics.image;

import com.juniverse.graphics.color.ColorCode;
import com.juniverse.graphics.drawing.DrawingContext;
import com.juniverse.graphics.dto.RectDto;
import com.juniverse.graphics.enums.RasterOperation;
import com.juniverse.graphics.raster.Canvas;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Objects;

/**
 * Implementation of {@link ImageOperations} on the active canvas.
 */
public final class ImageTransfer implements ImageOperations {

    /** Context. */
    private final DrawingContext context;
    /** File store. */
    private final ImageFileStore fileStore;

    /**
     * Creates a new {@code ImageTransfer}.
     *
     * @param context the context
     * @param fileStore the file store
     */
    public ImageTransfer(DrawingContext context, ImageFileStore fileStore) {
        this.context = Objects.requireNonNull(context);
        this.fileStore = Objects.requireNonNull(fileStore);
    }

    /** {@inheritDoc} */
    @Override
    public BgiImage getImage(int left, int top, int right, int bottom) {
        RectDto area = new RectDto(left, top, right, bottom).normalized();
        Canvas canvas = context.canvas();
        int[] pixels = new int[area.width() * area.height()];
        int index = 0;
        for (int y = area.top(); y <= area.bottom(); y++) {
            for (int x = area.left(); x <= area.right(); x++) {
                int argb = canvas.read(x, y);
                pixels[index++] = argb == Canvas.OUTSIDE ? ColorCode.OPAQUE : argb;
            }
        }
        return new BgiImage(area.width(), area.height(), pixels);
    }

    /** {@inheritDoc} */
    @Override
    public void putImage(int left, int top, BgiImage image, RasterOperation operation) {
        Objects.requireNonNull(image);
        Canvas canvas = context.canvas();
        for (int y = 0; y < image.height(); y++) {
            for (int x = 0; x < image.width(); x++) {
                canvas.plot(left + x, top + y, image.pixel(x, y), operation);
            }
        }
        context.changed();
    }

    /** {@inheritDoc} */
    @Override
    public void readImageFile(Path file, int left, int top, int right, int bottom) throws IOException {
        BgiImage image = fileStore.read(file);
        int width = right == TO_EDGE ? image.width() : Math.abs(right - left) + 1;
        int height = bottom == TO_EDGE ? image.height() : Math.abs(bottom - top) + 1;
        putImage(Math.min(left, right), Math.min(top, bottom), image.scaledTo(width, height), RasterOperation.COPY);
    }

    /** {@inheritDoc} */
    @Override
    public void writeImageFile(Path file, int left, int top, int right, int bottom) throws IOException {
        int effectiveRight = right == TO_EDGE ? context.canvas().width() - 1 : right;
        int effectiveBottom = bottom == TO_EDGE ? context.canvas().height() - 1 : bottom;
        fileStore.write(file, getImage(left, top, effectiveRight, effectiveBottom));
    }
}
