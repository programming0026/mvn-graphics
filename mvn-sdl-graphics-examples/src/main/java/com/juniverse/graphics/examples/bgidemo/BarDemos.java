package com.juniverse.graphics.examples.bgidemo;

import com.juniverse.graphics.dto.ViewportDto;
import com.juniverse.graphics.enums.FillPattern;
import com.juniverse.graphics.enums.FontName;
import com.juniverse.graphics.enums.HorizontalAlignment;
import com.juniverse.graphics.enums.TextDirection;
import com.juniverse.graphics.enums.VerticalAlignment;
import com.juniverse.graphics.examples.util.Constants;

import static com.juniverse.graphics.api.Bgi.bar3d;
import static com.juniverse.graphics.api.Bgi.bar;
import static com.juniverse.graphics.api.Bgi.getMaxX;
import static com.juniverse.graphics.api.Bgi.getMaxY;
import static com.juniverse.graphics.api.Bgi.getViewSettings;
import static com.juniverse.graphics.api.Bgi.kbhit;
import static com.juniverse.graphics.api.Bgi.line;
import static com.juniverse.graphics.api.Bgi.outTextXY;
import static com.juniverse.graphics.api.Bgi.rectangle;
import static com.juniverse.graphics.api.Bgi.setColor;
import static com.juniverse.graphics.api.Bgi.setFillStyle;
import static com.juniverse.graphics.api.Bgi.setTextJustify;
import static com.juniverse.graphics.api.Bgi.setViewport;
import static com.juniverse.graphics.api.Bgi.textHeight;

/**
 * Bar demonstrations: {@code Bar3DDemo}, {@code BarDemo} and
 * {@code RandomBars}.
 */
public final class BarDemos {

    /** Bar 3 d heights. */
    private static final int[] BAR3D_HEIGHTS = {1, 3, 5, 4, 3, 2, 1, 5, 4, 2, 3};
    /** Bar heights. */
    private static final int[] BAR_HEIGHTS = {1, 3, 5, 2, 4};
    /** Bar styles. */
    private static final int[] BAR_STYLES = {1, 3, 10, 5, 9, 1};

    /** Frame. */
    private final DemoFrame frame;

    /**
     * Creates a new {@code BarDemos}.
     *
     * @param frame shared frame of the demonstration
     */
    public BarDemos(DemoFrame frame) {
        this.frame = frame;
    }

    /** Three-dimensional bar chart (Bar3DDemo). */
    public void bar3dDemo() {
        frame.mainWindow("Bar 3-D / Rectangle Demonstration");

        int h = 3 * textHeight("H");
        ViewportDto vp = getViewSettings();
        setTextJustify(HorizontalAlignment.CENTER, VerticalAlignment.TOP);
        frame.changeTextStyle(FontName.TRIPLEX, TextDirection.HORIZONTAL, 4);
        outTextXY(frame.maxX() / 2, 6, "These are 3-D Bars");
        frame.changeTextStyle(FontName.DEFAULT, TextDirection.HORIZONTAL, 1);
        setViewport(vp.left() + 50, vp.top() + 40, vp.right() - 50, vp.bottom() - 10, true);
        vp = getViewSettings();
        int areaHeight = vp.bottom() - vp.top();
        int areaWidth = vp.right() - vp.left();

        line(h, h, h, areaHeight - h);
        line(h, areaHeight - h, areaWidth - h, areaHeight - h);
        int xStep = (areaWidth - 2 * h) / 10;
        int yStep = (areaHeight - 2 * h) / 5;
        drawYAxisLabels(h, areaHeight, yStep);

        int j = h;
        setTextJustify(HorizontalAlignment.CENTER, VerticalAlignment.TOP);
        for (int i = 0; i < 11; i++) {
            int color = frame.random(frame.maxColors());
            setFillStyle(FillPattern.fromCode(i + 1), color);
            line(j, areaHeight - h, j, (areaHeight - 3) - (h / 2));
            outTextXY(j, areaHeight - (h / 2), String.valueOf(i));
            if (i != 10) {
                int barBottom = areaHeight - h - 1;
                bar3d(j, (areaHeight - h) - (BAR3D_HEIGHTS[i] * yStep), j + xStep, barBottom, 15, true);
            }
            j += xStep;
        }
        frame.pause();
    }

    /** Flat bar chart with bar and rectangle (BarDemo). */
    public void barDemo() {
        frame.mainWindow("Bar / Rectangle demonstration");

        int h = 3 * textHeight("H");
        ViewportDto vp = getViewSettings();
        setTextJustify(HorizontalAlignment.CENTER, VerticalAlignment.TOP);
        frame.changeTextStyle(FontName.TRIPLEX, TextDirection.HORIZONTAL, 4);
        outTextXY(frame.maxX() / 2, 6, "These are 2-D Bars");
        frame.changeTextStyle(FontName.DEFAULT, TextDirection.HORIZONTAL, 1);
        setViewport(vp.left() + 50, vp.top() + 30, vp.right() - 50, vp.bottom() - 10, true);

        vp = getViewSettings();
        int areaHeight = vp.bottom() - vp.top();
        int areaWidth = vp.right() - vp.left();

        line(h, h, h, areaHeight - h);
        line(h, areaHeight - h, areaHeight - h, areaHeight - h);
        int yStep = (areaHeight - 2 * h) / 5;
        int xStep = (areaWidth - 2 * h) / 5;
        drawYAxisLabels(h, areaHeight, yStep);

        int j = h;
        setTextJustify(HorizontalAlignment.CENTER, VerticalAlignment.TOP);
        for (int i = 0; i < 6; i++) {
            setFillStyle(FillPattern.fromCode(BAR_STYLES[i]), frame.random(frame.maxColors()));
            line(j, areaHeight - h, j, areaHeight - 3 - (h / 2));
            outTextXY(j, areaHeight - (h / 2), String.valueOf(i));
            if (i != 5) {
                bar(j, (areaHeight - h) - (BAR_HEIGHTS[i] * yStep), j + xStep, areaHeight - h - 1);
                rectangle(j, (areaHeight - h) - (BAR_HEIGHTS[i] * yStep), j + xStep, areaHeight - h);
            }
            j += xStep;
        }
        frame.pause();
    }

    /** Bars of random colors and sizes until a key is pressed (RandomBars). */
    public void randomBars() {
        frame.mainWindow("Random Bars");
        frame.statusLine(Constants.ESC_OR_KEY_HINT);
        while (!kbhit()) {
            int color = frame.random(frame.maxColors() - 1) + 1;
            setColor(color);
            setFillStyle(FillPattern.fromCode(frame.random(11) + 1), color);
            bar3d(frame.random(getMaxX()), frame.random(getMaxY()),
                    frame.random(getMaxX()), frame.random(getMaxY()), 0, false);
        }
        frame.pause();
    }

    /**
     * Ticks and numbers 0..5 of the vertical axis.
     *
     * @param h height of the axis
     * @param areaHeight height of the plot area
     * @param yStep vertical distance between marks
     */
    private static void drawYAxisLabels(int h, int areaHeight, int yStep) {
        int j = areaHeight - h;
        setTextJustify(HorizontalAlignment.CENTER, VerticalAlignment.CENTER);
        for (int i = 0; i < 6; i++) {
            line(h / 2, j, h, j);
            outTextXY(0, j, String.valueOf(i));
            j -= yStep;
        }
    }
}
