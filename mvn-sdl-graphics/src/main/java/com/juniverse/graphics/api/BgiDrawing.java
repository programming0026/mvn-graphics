package com.juniverse.graphics.api;

import com.juniverse.graphics.dto.ArcCoordinatesDto;
import com.juniverse.graphics.dto.PointDto;
import com.juniverse.graphics.enums.BgiColor;
import com.juniverse.graphics.enums.GraphicsError;
import com.juniverse.graphics.enums.RasterOperation;
import com.juniverse.graphics.image.BgiImage;
import com.juniverse.graphics.window.PageSet;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Shapes, images, pages and screen refresh of the {@link Bgi} facade. */
public class BgiDrawing extends BgiWindows {

    /** Only the facade classes extend this one. */
    protected BgiDrawing() {
    }

    /**
     * Same as the BGI function {@code arc}.
     *
     * @param x x coordinate, in pixels
     * @param y y coordinate, in pixels
     * @param startAngle start angle in degrees
     * @param endAngle end angle in degrees
     * @param radius radius in pixels
     */
    public static void arc(int x, int y, int startAngle, int endAngle, int radius) {
        window().shapes().arc(x, y, startAngle, endAngle, radius);
    }

    /**
     * Same as the BGI function {@code bar}.
     *
     * @param left left edge, inclusive
     * @param top top edge, inclusive
     * @param right right edge, inclusive
     * @param bottom bottom edge, inclusive
     */
    public static void bar(int left, int top, int right, int bottom) {
        window().fills().bar(left, top, right, bottom);
    }

    /**
     * Same as the BGI function {@code bar3d}.
     *
     * @param left left edge, inclusive
     * @param top top edge, inclusive
     * @param right right edge, inclusive
     * @param bottom bottom edge, inclusive
     * @param depth depth of the bar
     * @param topFlag whether to draw the top face
     */
    public static void bar3d(int left, int top, int right, int bottom, int depth, boolean topFlag) {
        window().fills().bar3d(left, top, right, bottom, depth, topFlag);
    }

    /**
     * Same as the BGI function {@code circle}.
     *
     * @param x x coordinate, in pixels
     * @param y y coordinate, in pixels
     * @param radius radius in pixels
     */
    public static void circle(int x, int y, int radius) {
        window().shapes().circle(x, y, radius);
    }

    /** Same as the BGI function {@code cleardevice}. */
    public static void clearDevice() {
        window().screen().clearDevice();
    }

    /** Same as the BGI function {@code clearviewport}. */
    public static void clearViewport() {
        window().screen().clearViewport();
    }

    /**
     * Draws a polyline; coordinates are interleaved: x1, y1, x2, y2, ...
     *
     * @param coordinates coordinates as x1, y1, x2, y2, and so on
     */
    public static void drawPoly(int... coordinates) {
        window().shapes().drawPoly(toPoints(coordinates));
    }

    /**
     * Same as the BGI function {@code drawpoly}.
     *
     * @param points points to use
     */
    public static void drawPoly(List<PointDto> points) {
        window().shapes().drawPoly(points);
    }

    /**
     * Same as the BGI function {@code ellipse}.
     *
     * @param x x coordinate, in pixels
     * @param y y coordinate, in pixels
     * @param startAngle start angle in degrees
     * @param endAngle end angle in degrees
     * @param radiusX horizontal radius
     * @param radiusY vertical radius
     */
    public static void ellipse(int x, int y, int startAngle, int endAngle, int radiusX, int radiusY) {
        window().shapes().ellipse(x, y, startAngle, endAngle, radiusX, radiusY);
    }

    /**
     * Same as the BGI function {@code fillellipse}.
     *
     * @param x x coordinate, in pixels
     * @param y y coordinate, in pixels
     * @param radiusX horizontal radius
     * @param radiusY vertical radius
     */
    public static void fillEllipse(int x, int y, int radiusX, int radiusY) {
        window().fills().fillEllipse(x, y, radiusX, radiusY);
    }

    /**
     * Fills a polygon; coordinates are interleaved: x1, y1, x2, y2, ...
     *
     * @param coordinates coordinates as x1, y1, x2, y2, and so on
     */
    public static void fillPoly(int... coordinates) {
        window().fills().fillPoly(toPoints(coordinates));
    }

    /**
     * Same as the BGI function {@code fillpoly}.
     *
     * @param points points to use
     */
    public static void fillPoly(List<PointDto> points) {
        window().fills().fillPoly(points);
    }

    /**
     * Same as the BGI function {@code floodfill}.
     *
     * @param x x coordinate, in pixels
     * @param y y coordinate, in pixels
     * @param borderColor color of the border that limits the region
     */
    public static void floodFill(int x, int y, int borderColor) {
        window().fills().floodFill(x, y, borderColor);
    }

    /**
     * Same as the BGI function {@code floodfill}.
     *
     * @param x x coordinate, in pixels
     * @param y y coordinate, in pixels
     * @param borderColor color of the border that limits the region
     */
    public static void floodFill(int x, int y, BgiColor borderColor) {
        floodFill(x, y, borderColor.code());
    }

    /**
     * Same as the BGI function {@code line}.
     *
     * @param x1 x coordinate of the first point
     * @param y1 y coordinate of the first point
     * @param x2 x coordinate of the second point
     * @param y2 y coordinate of the second point
     */
    public static void line(int x1, int y1, int x2, int y2) {
        window().lines().line(x1, y1, x2, y2);
    }

    /**
     * Same as the BGI function {@code linerel}.
     *
     * @param dx horizontal displacement
     * @param dy vertical displacement
     */
    public static void lineRel(int dx, int dy) {
        window().lines().lineRel(dx, dy);
    }

    /**
     * Same as the BGI function {@code lineto}.
     *
     * @param x x coordinate, in pixels
     * @param y y coordinate, in pixels
     */
    public static void lineTo(int x, int y) {
        window().lines().lineTo(x, y);
    }

    /**
     * Same as the BGI function {@code moverel}.
     *
     * @param dx horizontal displacement
     * @param dy vertical displacement
     */
    public static void moveRel(int dx, int dy) {
        window().lines().moveRel(dx, dy);
    }

    /**
     * Same as the BGI function {@code moveto}.
     *
     * @param x x coordinate, in pixels
     * @param y y coordinate, in pixels
     */
    public static void moveTo(int x, int y) {
        window().lines().moveTo(x, y);
    }

    /**
     * Same as the BGI function {@code getx}.
     *
     * @return the x
     */
    public static int getX() {
        return window().lines().getX();
    }

    /**
     * Same as the BGI function {@code gety}.
     *
     * @return the y
     */
    public static int getY() {
        return window().lines().getY();
    }

    /**
     * Same as the BGI function {@code pieslice}.
     *
     * @param x x coordinate, in pixels
     * @param y y coordinate, in pixels
     * @param startAngle start angle in degrees
     * @param endAngle end angle in degrees
     * @param radius radius in pixels
     */
    public static void pieSlice(int x, int y, int startAngle, int endAngle, int radius) {
        window().fills().pieSlice(x, y, startAngle, endAngle, radius);
    }

    /**
     * Same as the BGI function {@code putpixel}.
     *
     * @param x x coordinate, in pixels
     * @param y y coordinate, in pixels
     * @param color color to use
     */
    public static void putPixel(int x, int y, int color) {
        window().shapes().putPixel(x, y, color);
    }

    /**
     * Same as the BGI function {@code putpixel}.
     *
     * @param x x coordinate, in pixels
     * @param y y coordinate, in pixels
     * @param color color to use
     */
    public static void putPixel(int x, int y, BgiColor color) {
        putPixel(x, y, color.code());
    }

    /**
     * Reads the color code of a pixel.
     *
     * @param x x coordinate, in pixels
     * @param y y coordinate, in pixels
     * @return the color code, 0 outside the area
     */
    public static int getPixel(int x, int y) {
        return window().shapes().getPixel(x, y);
    }

    /**
     * Same as the BGI function {@code rectangle}.
     *
     * @param left left edge, inclusive
     * @param top top edge, inclusive
     * @param right right edge, inclusive
     * @param bottom bottom edge, inclusive
     */
    public static void rectangle(int left, int top, int right, int bottom) {
        window().shapes().rectangle(left, top, right, bottom);
    }

    /**
     * Same as the BGI function {@code sector}.
     *
     * @param x x coordinate, in pixels
     * @param y y coordinate, in pixels
     * @param startAngle start angle in degrees
     * @param endAngle end angle in degrees
     * @param radiusX horizontal radius
     * @param radiusY vertical radius
     */
    public static void sector(int x, int y, int startAngle, int endAngle, int radiusX, int radiusY) {
        window().fills().sector(x, y, startAngle, endAngle, radiusX, radiusY);
    }

    /**
     * Same as the BGI function {@code getarccoords}.
     *
     * @return the arc coords
     */
    public static ArcCoordinatesDto getArcCoords() {
        return state().lastArc();
    }

    /**
     * Same as the BGI function {@code imagesize}.
     *
     * @param left left edge, inclusive
     * @param top top edge, inclusive
     * @param right right edge, inclusive
     * @param bottom bottom edge, inclusive
     * @return the image size
     */
    public static int imageSize(int left, int top, int right, int bottom) {
        return BgiImage.byteSize(right - left + 1, bottom - top + 1);
    }

    /**
     * Same as the BGI function {@code getimage}.
     *
     * @param left left edge, inclusive
     * @param top top edge, inclusive
     * @param right right edge, inclusive
     * @param bottom bottom edge, inclusive
     * @return the image
     */
    public static BgiImage getImage(int left, int top, int right, int bottom) {
        return window().images().getImage(left, top, right, bottom);
    }

    /**
     * Same as the BGI function {@code putimage}.
     *
     * @param left left edge, inclusive
     * @param top top edge, inclusive
     * @param image image to draw
     * @param operation way of combining the pixels
     */
    public static void putImage(int left, int top, BgiImage image, RasterOperation operation) {
        window().images().putImage(left, top, image, operation);
    }

    /**
     * Draws an image file at its natural size at (0, 0).
     *
     * @param fileName name of the file
     */
    public static void readImageFile(String fileName) {
        readImageFile(fileName, 0, 0, TO_EDGE, TO_EDGE);
    }

    /**
     * Same as the BGI function {@code readimagefile}.
     *
     * @param fileName name of the file
     * @param left left edge, inclusive
     * @param top top edge, inclusive
     * @param right right edge, inclusive
     * @param bottom bottom edge, inclusive
     */
    public static void readImageFile(String fileName, int left, int top, int right, int bottom) {
        try {
            window().images().readImageFile(Path.of(fileName), left, top, right, bottom);
        } catch (IOException e) {
            window().reportError(GraphicsError.IO_ERROR);
            throw new UncheckedIOException(e);
        }
    }

    /**
     * Saves the whole viewport to a file (BMP, PNG, JPG or GIF depending on the extension).
     *
     * @param fileName name of the file
     */
    public static void writeImageFile(String fileName) {
        writeImageFile(fileName, 0, 0, TO_EDGE, TO_EDGE);
    }

    /**
     * Same as the BGI function {@code writeimagefile}.
     *
     * @param fileName name of the file
     * @param left left edge, inclusive
     * @param top top edge, inclusive
     * @param right right edge, inclusive
     * @param bottom bottom edge, inclusive
     */
    public static void writeImageFile(String fileName, int left, int top, int right, int bottom) {
        try {
            window().images().writeImageFile(Path.of(fileName), left, top, right, bottom);
        } catch (IOException e) {
            window().reportError(GraphicsError.IO_ERROR);
            throw new UncheckedIOException(e);
        }
    }

    /**
     * Same as the BGI function {@code getrefreshingbgi}.
     *
     * @return whether the screen refreshes by itself
     */
    public static boolean getRefreshingBgi() {
        return window().isRefreshing();
    }

    /**
     * Same as the BGI function {@code setrefreshingbgi}.
     *
     * @param value value to use
     */
    public static void setRefreshingBgi(boolean value) {
        window().setRefreshing(value);
    }

    /**
     * Same as the BGI function {@code refreshbgi}.
     *
     * @param left left edge, inclusive
     * @param top top edge, inclusive
     * @param right right edge, inclusive
     * @param bottom bottom edge, inclusive
     */
    public static void refreshBgi(int left, int top, int right, int bottom) {
        refreshAllBgi();
    }

    /** Same as the BGI function {@code refreshallbgi}. */
    public static void refreshAllBgi() {
        window().refreshNow();
    }

    /**
     * Same as the BGI function {@code getactivepage}.
     *
     * @return the active page
     */
    public static int getActivePage() {
        return window().pages().activeIndex();
    }

    /**
     * Same as the BGI function {@code getvisualpage}.
     *
     * @return the visual page
     */
    public static int getVisualPage() {
        return window().pages().visualIndex();
    }

    /**
     * Same as the BGI function {@code setactivepage}.
     *
     * @param page page number
     */
    public static void setActivePage(int page) {
        window().setActivePage(page);
    }

    /**
     * Same as the BGI function {@code setvisualpage}.
     *
     * @param page page number
     */
    public static void setVisualPage(int page) {
        window().setVisualPage(page);
    }

    /** Same as the BGI function {@code swapbuffers}. */
    public static void swapBuffers() {
        window().swapBuffers();
    }

    /**
     * Same as the BGI function {@code getmaxpages}.
     *
     * @return the max pages
     */
    public static int getMaxPages() {
        return PageSet.MAX_PAGES;
    }

    /**
     * Groups interleaved coordinates into points.
     *
     * @param coordinates coordinates as x1, y1, x2, y2, and so on
     * @return the points
     */
    private static List<PointDto> toPoints(int[] coordinates) {
        if (coordinates.length % 2 != 0) {
            throw new IllegalArgumentException("Coordinates must come in (x, y) pairs");
        }
        List<PointDto> points = new ArrayList<>(coordinates.length / 2);
        for (int i = 0; i < coordinates.length; i += 2) {
            points.add(new PointDto(coordinates[i], coordinates[i + 1]));
        }
        return points;
    }
}
