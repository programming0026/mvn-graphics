package com.juniverse.graphics.examples.functionsamples;

import com.juniverse.graphics.dto.ArcCoordinatesDto;
import com.juniverse.graphics.enums.FillPattern;
import com.juniverse.graphics.examples.util.Constants;
import com.juniverse.graphics.examples.util.FunctionNames;

import static com.juniverse.graphics.api.Bgi.arc;
import static com.juniverse.graphics.api.Bgi.bar3d;
import static com.juniverse.graphics.api.Bgi.bar;
import static com.juniverse.graphics.api.Bgi.circle;
import static com.juniverse.graphics.api.Bgi.drawPoly;
import static com.juniverse.graphics.api.Bgi.ellipse;
import static com.juniverse.graphics.api.Bgi.fillEllipse;
import static com.juniverse.graphics.api.Bgi.fillPoly;
import static com.juniverse.graphics.api.Bgi.floodFill;
import static com.juniverse.graphics.api.Bgi.getArcCoords;
import static com.juniverse.graphics.api.Bgi.pieSlice;
import static com.juniverse.graphics.api.Bgi.rectangle;
import static com.juniverse.graphics.api.Bgi.sector;
import static com.juniverse.graphics.api.Bgi.setColor;
import static com.juniverse.graphics.api.Bgi.setFillStyle;

/**
 * Ports of the SDL_bgi test programs that draw shapes: {@code arc}, {@code bar}, {@code bar3d},
 * {@code circle}, {@code drawpoly}, {@code ellipse}, {@code fillellipse}, {@code fillpoly},
 * {@code floodfill}, {@code getarccoords}, {@code pieslice}, {@code rectangle} and {@code sector}.
 */
public final class ShapeSamples {

    /** Shows how to use {@code arc}. */
    public void arcSample() {
        SampleRunner.run(FunctionNames.ARC, s -> {
            setColor(s.maxColor());
            arc(s.midX(), s.midY(), 45, 135, 100);
            s.waitKey();
        });
    }

    /** Shows how to use {@code bar}. */
    public void barSample() {
        SampleRunner.run(FunctionNames.BAR, s -> {
            for (FillPattern pattern : SampleScreen.fillPatterns(FillPattern.SOLID)) {
                setFillStyle(pattern, s.maxColor());
                bar(s.midX() - 50, s.midY() - 50, s.midX() + 50, s.midY() + 50);
                s.waitKey();
            }
        });
    }

    /** Shows how to use {@code bar3d}. */
    public void bar3dSample() {
        SampleRunner.run(FunctionNames.BAR3D, s -> {
            for (FillPattern pattern : SampleScreen.fillPatterns(FillPattern.EMPTY)) {
                setFillStyle(pattern, s.maxColor());
                bar3d(s.midX() - 50, s.midY() - 50, s.midX() + 50, s.midY() + 50, 10, true);
                s.waitKey();
            }
        });
    }

    /** Shows how to use {@code circle}. */
    public void circleSample() {
        SampleRunner.run(FunctionNames.CIRCLE, s -> {
            setColor(s.maxColor());
            circle(s.midX(), s.midY(), 100);
            s.waitKey();
        });
    }

    /** Shows how to use {@code drawpoly}. */
    public void drawPolySample() {
        SampleRunner.run(FunctionNames.DRAWPOLY, s -> {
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

    /** Shows how to use {@code ellipse}. */
    public void ellipseSample() {
        SampleRunner.run(FunctionNames.ELLIPSE, s -> {
            setColor(s.maxColor());
            ellipse(s.midX(), s.midY(), 0, 360, 100, 50);
            s.waitKey();
        });
    }

    /** Shows how to use {@code fillellipse}. */
    public void fillEllipseSample() {
        SampleRunner.run(FunctionNames.FILLELLIPSE, s -> {
            for (FillPattern pattern : SampleScreen.fillPatterns(FillPattern.EMPTY)) {
                setFillStyle(pattern, s.maxColor());
                fillEllipse(s.midX(), s.midY(), 100, 50);
                s.waitKey();
            }
        });
    }

    /** Shows how to use {@code fillpoly}. */
    public void fillPolySample() {
        SampleRunner.run(FunctionNames.FILLPOLY, s -> {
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

    /** Shows how to use {@code floodfill}. */
    public void floodFillSample() {
        SampleRunner.run(FunctionNames.FLOODFILL, s -> {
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

    /** Shows how to use {@code getarccoords}. */
    public void getArcCoordsSample() {
        SampleRunner.run(FunctionNames.GETARCCOORDS, s -> {
            setColor(s.maxColor());
            arc(s.midX(), s.midY(), 45, 270, 100);
            ArcCoordinatesDto info = getArcCoords();
            s.print(info.xStart(), info.yStart(), Constants.MARKED_POINT_FORMAT, info.xStart(), info.yStart());
            s.print(info.xEnd(), info.yEnd(), Constants.MARKED_POINT_FORMAT, info.xEnd(), info.yEnd());
            s.waitKey();
        });
    }

    /** Shows how to use {@code pieslice}. */
    public void pieSliceSample() {
        SampleRunner.run(FunctionNames.PIESLICE, s -> {
            setFillStyle(FillPattern.EMPTY, s.maxColor());
            pieSlice(s.midX(), s.midY(), 45, 135, 100);
            s.waitKey();
        });
    }

    /** Shows how to use {@code rectangle}. */
    public void rectangleSample() {
        SampleRunner.run(FunctionNames.RECTANGLE, s -> {
            rectangle(s.midX() - 50, s.midY() - 50, s.midX() + 50, s.midY() + 50);
            s.waitKey();
        });
    }

    /** Shows how to use {@code sector}. */
    public void sectorSample() {
        SampleRunner.run(FunctionNames.SECTOR, s -> {
            for (FillPattern pattern : SampleScreen.fillPatterns(FillPattern.EMPTY)) {
                setFillStyle(pattern, s.maxColor());
                sector(s.midX(), s.midY(), 45, 135, 100, 50);
                s.waitKey();
            }
        });
    }
}
