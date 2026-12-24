package com.juniverse.graphics.examples.bgidemo;

import com.juniverse.graphics.dto.PointDto;
import com.juniverse.graphics.dto.ViewportDto;
import com.juniverse.graphics.enums.FillPattern;
import com.juniverse.graphics.enums.HorizontalAlignment;
import com.juniverse.graphics.enums.VerticalAlignment;

import com.juniverse.graphics.examples.util.Constants;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;

import static com.juniverse.graphics.api.Bgi.bar;
import static com.juniverse.graphics.api.Bgi.fillPoly;
import static com.juniverse.graphics.api.Bgi.getViewSettings;
import static com.juniverse.graphics.api.Bgi.kbhit;
import static com.juniverse.graphics.api.Bgi.outTextXY;
import static com.juniverse.graphics.api.Bgi.rectangle;
import static com.juniverse.graphics.api.Bgi.setColor;
import static com.juniverse.graphics.api.Bgi.setFillPattern;
import static com.juniverse.graphics.api.Bgi.setFillStyle;
import static com.juniverse.graphics.api.Bgi.setTextJustify;

/**
 * Fill demonstrations: {@code FillStyleDemo}, {@code FillPatternDemo}
 * and {@code PolyDemo}.
 */
public final class FillDemos {

    /** User patterns of FillPatternDemo (8 rows of 8 bits). */
    private static final int[][] USER_PATTERNS = {
            {0xAA, 0x55, 0xAA, 0x55, 0xAA, 0x55, 0xAA, 0x55},
            {0x33, 0x33, 0xCC, 0xCC, 0x33, 0x33, 0xCC, 0xCC},
            {0xF0, 0xF0, 0xF0, 0xF0, 0x0F, 0x0F, 0x0F, 0x0F},
            {0x00, 0x10, 0x28, 0x44, 0x28, 0x10, 0x00, 0x00},
            {0x00, 0x70, 0x20, 0x27, 0x24, 0x24, 0x07, 0x00},
            {0x00, 0x00, 0x00, 0x18, 0x18, 0x00, 0x00, 0x00},
            {0x00, 0x00, 0x3C, 0x3C, 0x3C, 0x3C, 0x00, 0x00},
            {0x00, 0x7E, 0x7E, 0x7E, 0x7E, 0x7E, 0x7E, 0x00},
            {0x00, 0x00, 0x22, 0x08, 0x00, 0x22, 0x1C, 0x00},
            {0xFF, 0x7E, 0x3C, 0x18, 0x18, 0x3C, 0x7E, 0xFF},
            {0x00, 0x10, 0x10, 0x7C, 0x10, 0x10, 0x00, 0x00},
            {0x00, 0x42, 0x24, 0x18, 0x18, 0x24, 0x42, 0x00}
    };

    /** Polygon points. */
    private static final int POLYGON_POINTS = 6;

    /** Frame. */
    private final DemoFrame frame;

    /**
     * Creates a new {@code FillDemos}.
     *
     * @param frame shared frame of the demonstration
     */
    public FillDemos(DemoFrame frame) {
        this.frame = frame;
    }

    /** Shows the 12 predefined fill styles (FillStyleDemo). */
    public void fillStyleDemo() {
        frame.mainWindow("Pre-defined Fill Styles");
        drawBoxGrid(style -> setFillStyle(FillPattern.fromCode(style), frame.maxColors() - 1));
        frame.pause();
    }

    /** Shows 12 user-defined fill patterns (FillPatternDemo). */
    public void fillPatternDemo() {
        frame.mainWindow("User Defined Fill Styles");
        drawBoxGrid(style -> setFillPattern(USER_PATTERNS[style], frame.maxColors() - 1));
        frame.pause();
    }

    /**
     * Random filled polygons until a key is pressed (PolyDemo). As in the original, the last
     * point of each polygon takes the x of the first and the y of the second.
     */
    public  void polyDemo() {
        frame.mainWindow("DrawPoly / FillPoly Demonstration");
        frame.statusLine(Constants.STOP_ANIMATION_HINT);

        while (!kbhit()) {
            int color = 1 + frame.random(frame.maxColors() - 1);
            setFillStyle(FillPattern.fromCode(frame.random(10)), color);
            setColor(color);

            List<PointDto> polygon = new ArrayList<>();
            for (int i = 0; i < POLYGON_POINTS - 1; i++) {
                polygon.add(new PointDto(frame.random(frame.maxX()), frame.random(frame.maxY())));
            }
            polygon.add(new PointDto(polygon.get(0).x(), polygon.get(1).y()));
            fillPoly(polygon);
        }
        frame.pause();
    }

    /**
     * 3x4 grid of boxes filled with style number 0..11.
     *
     * @param applyStyle action that selects a fill style by number
     */
    private static void drawBoxGrid(IntConsumer applyStyle) {
        ViewportDto vp = getViewSettings();
        int w = 2 * ((vp.right() + 1) / 13);
        int h = 2 * ((vp.bottom() - 10) / 10);
        int x = w / 2;
        int y = h / 2;
        int style = 0;

        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 4; column++) {
                applyStyle.accept(style);
                bar(x, y, x + w, y + h);
                rectangle(x, y, x + w, y + h);
                outTextXY(x + w / 2, y + h + 4, String.valueOf(style));
                style++;
                x += (w / 2) * 3;
            }
            x = w / 2;
            y += (h / 2) * 3;
        }
        setTextJustify(HorizontalAlignment.LEFT, VerticalAlignment.TOP);
    }
}
