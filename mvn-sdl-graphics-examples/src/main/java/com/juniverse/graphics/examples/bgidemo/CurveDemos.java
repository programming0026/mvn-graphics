package com.juniverse.graphics.examples.bgidemo;

import com.juniverse.graphics.dto.ArcCoordinatesDto;
import com.juniverse.graphics.dto.ViewportDto;
import com.juniverse.graphics.enums.BgiColor;
import com.juniverse.graphics.enums.FillPattern;
import com.juniverse.graphics.enums.FontName;
import com.juniverse.graphics.enums.HorizontalAlignment;
import com.juniverse.graphics.enums.TextDirection;
import com.juniverse.graphics.enums.VerticalAlignment;
import com.juniverse.graphics.examples.util.Constants;

import static com.juniverse.graphics.api.Bgi.arc;
import static com.juniverse.graphics.api.Bgi.circle;
import static com.juniverse.graphics.api.Bgi.getArcCoords;
import static com.juniverse.graphics.api.Bgi.getViewSettings;
import static com.juniverse.graphics.api.Bgi.kbhit;
import static com.juniverse.graphics.api.Bgi.line;
import static com.juniverse.graphics.api.Bgi.outTextXY;
import static com.juniverse.graphics.api.Bgi.pieSlice;
import static com.juniverse.graphics.api.Bgi.setColor;
import static com.juniverse.graphics.api.Bgi.setFillStyle;
import static com.juniverse.graphics.api.Bgi.setTextJustify;

/**
 * Curve demonstrations: {@code ArcDemo}, {@code CircleDemo} and
 * {@code PieDemo}.
 */
public final class CurveDemos {

    /** Frame. */
    private final DemoFrame frame;

    /**
     * Creates a new {@code CurveDemos}.
     *
     * @param frame shared frame of the demonstration
     */
    public CurveDemos(DemoFrame frame) {
        this.frame = frame;
    }

    /** Random arcs joined to their center until a key is pressed (ArcDemo). */
    public void arcDemo() {
        frame.mainWindow("Arc Demonstration");
        frame.statusLine(Constants.STOP_ANIMATION_HINT);

        int maxRadius = frame.maxY() / 10;
        while (!kbhit()) {
            setColor(frame.random(frame.maxColors() - 1) + 1);
            int endAngle = frame.random(358) + 1;
            arc(frame.random(frame.maxX()), frame.random(frame.maxY()), frame.random(endAngle), endAngle, maxRadius);
            ArcCoordinatesDto arc = getArcCoords();
            line(arc.x(), arc.y(), arc.xStart(), arc.yStart());
            line(arc.x(), arc.y(), arc.xEnd(), arc.yEnd());
        }
        frame.pause();
    }

    /** Random circles until a key is pressed (CircleDemo). */
    public void circleDemo() {
        frame.mainWindow("Circle Demonstration");
        frame.statusLine(Constants.STOP_ANIMATION_HINT);

        int maxRadius = frame.maxY() / 10;
        while (!kbhit()) {
            setColor(frame.random(frame.maxColors() - 1) + 1);
            circle(frame.random(frame.maxX()), frame.random(frame.maxY()), frame.random(maxRadius));
        }
        frame.pause();
    }

    /** Pie chart with four slices and their percentages (PieDemo). */
    public void pieDemo() {
        frame.mainWindow("Pie Chart Demonstration");

        ViewportDto vp = getViewSettings();
        int centerX = (vp.right() - vp.left()) / 2;
        int centerY = (vp.bottom() - vp.top()) / 2 + 20;
        int radius = (vp.bottom() - vp.top()) / 3;
        double pieSize = (vp.bottom() - vp.top()) / 4.0;
        while (frame.aspectRatio() * radius < pieSize) {
            radius++;
        }
        int labelRadius = radius + radius / 5;

        frame.changeTextStyle(FontName.TRIPLEX, TextDirection.HORIZONTAL, 4);
        setTextJustify(HorizontalAlignment.CENTER, VerticalAlignment.TOP);
        outTextXY(frame.maxX() / 2, 6, "This is a Pie Chart");
        frame.changeTextStyle(FontName.TRIPLEX, TextDirection.HORIZONTAL, 1);

        setFillStyle(FillPattern.SOLID, BgiColor.RED);
        pieSlice(centerX + 10, centerY - adjustAspect(10), 0, 90, radius);
        label(centerX, centerY, labelRadius, 45, HorizontalAlignment.LEFT, VerticalAlignment.BOTTOM,
                Constants.QUARTER_LABEL);

        setFillStyle(FillPattern.WIDE_DOT, BgiColor.GREEN);
        pieSlice(centerX, centerY, 90, 135, radius);
        label(centerX, centerY, labelRadius, 113, HorizontalAlignment.RIGHT, VerticalAlignment.BOTTOM, "12.5 %");

        setFillStyle(FillPattern.INTERLEAVE, BgiColor.YELLOW);
        pieSlice(centerX - 10, centerY, 135, 225, radius);
        label(centerX, centerY, labelRadius, 180, HorizontalAlignment.RIGHT, VerticalAlignment.CENTER,
                Constants.QUARTER_LABEL);

        setFillStyle(FillPattern.HATCH, BgiColor.BLUE);
        pieSlice(centerX, centerY, 225, 360, radius);
        label(centerX, centerY, labelRadius, 293, HorizontalAlignment.LEFT, VerticalAlignment.TOP, "37.5 %");

        frame.pause();
    }

    /**
     * Writes a label at {@code labelRadius} from the center, at the given angle.
     *
     * @param centerX x coordinate of the center
     * @param centerY y coordinate of the center
     * @param labelRadius distance from the center to the label
     * @param degrees angle in degrees
     * @param horizontal horizontal justification
     * @param vertical vertical justification
     * @param text text to draw
     */
    private void label(int centerX, int centerY, int labelRadius, double degrees,
                       HorizontalAlignment horizontal, VerticalAlignment vertical, String text) {
        double radians = Math.toRadians(degrees);
        int x = centerX + (int) (Math.cos(radians) * labelRadius);
        int y = centerY - (int) (Math.sin(radians) * labelRadius * frame.aspectRatio());
        setTextJustify(horizontal, vertical);
        outTextXY(x, y, text);
    }

    /**
     * Corrects a vertical distance according to the aspect ratio (adjasp macro).
     *
     * @param y y coordinate, in pixels
     * @return the corrected distance
     */
    private int adjustAspect(int y) {
        return (int) (frame.aspectRatio() * y);
    }
}
