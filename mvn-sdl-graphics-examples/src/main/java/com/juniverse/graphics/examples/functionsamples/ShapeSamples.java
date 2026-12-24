package com.juniverse.graphics.examples.functionsamples;

import com.juniverse.graphics.dto.ArcCoordinates;
import com.juniverse.graphics.style.FillPattern;

import static com.juniverse.graphics.api.Bgi.*;

/**
 * Ports of the SDL_bgi test programs that draw shapes: {@code arc}, {@code bar}, {@code bar3d},
 * {@code circle}, {@code drawpoly}, {@code ellipse}, {@code fillellipse}, {@code fillpoly},
 * {@code floodfill}, {@code getarccoords}, {@code pieslice}, {@code rectangle} and {@code sector}.
 */
public final class ShapeSamples {

    public void arcSample() {
        SampleRunner.run("arc", s -> {
            setColor(s.maxColor());
            arc(s.midX(), s.midY(), 45, 135, 100);
            s.waitKey();
        });
    }

    public void barSample() {
        SampleRunner.run("bar", s -> {
            for (FillPattern pattern : SampleScreen.fillPatterns(FillPattern.SOLID)) {
                setFillStyle(pattern, s.maxColor());
                bar(s.midX() - 50, s.midY() - 50, s.midX() + 50, s.midY() + 50);
                s.waitKey();
            }
        });
    }

    public void bar3dSample() {
        SampleRunner.run("bar3d", s -> {
            for (FillPattern pattern : SampleScreen.fillPatterns(FillPattern.EMPTY)) {
                setFillStyle(pattern, s.maxColor());
                bar3d(s.midX() - 50, s.midY() - 50, s.midX() + 50, s.midY() + 50, 10, true);
                s.waitKey();
            }
        });
    }

    public void circleSample() {
        SampleRunner.run("circle", s -> {
            setColor(s.maxColor());
            circle(s.midX(), s.midY(), 100);
            s.waitKey();
        });
    }

    public void drawPolySample() {
        SampleRunner.run("drawpoly", s -> {
            int[] poly = {
                20, s.maxY() / 2,
                s.maxX() - 20, 20,
                s.maxX() - 50, s.maxY() - 20,
                s.maxX() / 2, s.maxY() / 2,
                20, s.maxY() / 2};
            drawPoly(poly);
            s.waitKey();
        });
    }

    public void ellipseSample() {
        SampleRunner.run("ellipse", s -> {
            setColor(s.maxColor());
            ellipse(s.midX(), s.midY(), 0, 360, 100, 50);
            s.waitKey();
        });
    }

    public void fillEllipseSample() {
        SampleRunner.run("fillellipse", s -> {
            for (FillPattern pattern : SampleScreen.fillPatterns(FillPattern.EMPTY)) {
                setFillStyle(pattern, s.maxColor());
                fillEllipse(s.midX(), s.midY(), 100, 50);
                s.waitKey();
            }
        });
    }

    public void fillPolySample() {
        SampleRunner.run("fillpoly", s -> {
            int[] poly = {
                20, s.maxY() / 2,
                s.maxX() - 20, 20,
                s.maxX() - 50, s.maxY() - 20,
                s.maxX() / 2, s.maxY() / 2};
            for (FillPattern pattern : SampleScreen.fillPatterns(FillPattern.EMPTY)) {
                setFillStyle(pattern, s.maxColor());
                fillPoly(poly);
                s.waitKey();
            }
        });
    }

    public void floodFillSample() {
        SampleRunner.run("floodfill", s -> {
            setColor(s.maxColor());
            setFillStyle(FillPattern.SOLID, s.maxColor());
            rectangle(0, 0, s.maxX(), s.maxY());
            circle(s.maxX() / 3, s.maxY() / 2, 50);
            circle(s.maxX() / 2, 20, 100);
            circle(s.maxX() - 20, s.maxY() - 50, 75);
            circle(20, s.maxY() - 20, 25);
            s.waitKey();
            floodFill(2, 2, s.maxColor());
            s.waitKey();
        });
    }

    public void getArcCoordsSample() {
        SampleRunner.run("getarccoords", s -> {
            setColor(s.maxColor());
            arc(s.midX(), s.midY(), 45, 270, 100);
            ArcCoordinates info = getArcCoords();
            s.print(info.xStart(), info.yStart(), "*- (%d, %d)", info.xStart(), info.yStart());
            s.print(info.xEnd(), info.yEnd(), "*- (%d, %d)", info.xEnd(), info.yEnd());
            s.waitKey();
        });
    }

    public void pieSliceSample() {
        SampleRunner.run("pieslice", s -> {
            setFillStyle(FillPattern.EMPTY, s.maxColor());
            pieSlice(s.midX(), s.midY(), 45, 135, 100);
            s.waitKey();
        });
    }

    public void rectangleSample() {
        SampleRunner.run("rectangle", s -> {
            rectangle(s.midX() - 50, s.midY() - 50, s.midX() + 50, s.midY() + 50);
            s.waitKey();
        });
    }

    public void sectorSample() {
        SampleRunner.run("sector", s -> {
            for (FillPattern pattern : SampleScreen.fillPatterns(FillPattern.EMPTY)) {
                setFillStyle(pattern, s.maxColor());
                sector(s.midX(), s.midY(), 45, 135, 100, 50);
                s.waitKey();
            }
        });
    }
}
