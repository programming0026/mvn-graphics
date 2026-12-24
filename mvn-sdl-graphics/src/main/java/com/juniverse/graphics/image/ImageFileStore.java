package com.juniverse.graphics.image;

import java.io.IOException;
import java.nio.file.Path;

/**
 * Abstraction to read and write images on disk.
 * <p>
 * Decouples the image operations from the concrete encoding
 * library (ImageIO, SDL_image, etc.).
 */
public interface ImageFileStore {

    /**
     * Reads an image from a file.
     *
     * @param file file to use
     * @return the value read
     */
    BgiImage read(Path file) throws IOException;

    /**
     * Writes an image to a file; the format is deduced from the extension.
     *
     * @param file file to use
     * @param image image to draw
     */
    void write(Path file, BgiImage image) throws IOException;
}
