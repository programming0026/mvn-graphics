package com.juniverse.graphics.examples.functionsamples;

import com.juniverse.graphics.dto.LineSettingsDto;
import com.juniverse.graphics.enums.LineStyle;
import com.juniverse.graphics.enums.RasterOperation;

import com.juniverse.graphics.examples.util.Constants;
import com.juniverse.graphics.examples.util.FunctionNames;
import java.util.Random;

import static com.juniverse.graphics.api.Bgi.clearDevice;
import static com.juniverse.graphics.api.Bgi.delay;
import static com.juniverse.graphics.api.Bgi.getLineSettings;
import static com.juniverse.graphics.api.Bgi.getPixel;
import static com.juniverse.graphics.api.Bgi.getX;
import static com.juniverse.graphics.api.Bgi.getY;
import static com.juniverse.graphics.api.Bgi.kbhit;
import static com.juniverse.graphics.api.Bgi.line;
import static com.juniverse.graphics.api.Bgi.lineRel;
import static com.juniverse.graphics.api.Bgi.lineTo;
import static com.juniverse.graphics.api.Bgi.moveRel;
import static com.juniverse.graphics.api.Bgi.moveTo;
import static com.juniverse.graphics.api.Bgi.outText;
import static com.juniverse.graphics.api.Bgi.outTextXY;
import static com.juniverse.graphics.api.Bgi.putPixel;
import static com.juniverse.graphics.api.Bgi.rectangle;
import static com.juniverse.graphics.api.Bgi.setColor;
import static com.juniverse.graphics.api.Bgi.setLineStyle;
import static com.juniverse.graphics.api.Bgi.setWriteMode;

/**
 * Ports of the SDL_bgi test programs about lines, the current position and pixels:
 * {@code line}, {@code linerel}, {@code lineto}, {@code moveto}, {@code moverel}, {@code getx},
 * {@code gety}, {@code putpixel}, {@code getpixel}, {@code setlinestyle}, {@code getlinesettings}
 * and {@code setwritemode}.
 */
public final class LineSamples {

    /** Pixel count. */
    private static final int PIXEL_COUNT = 1000;
    /** Delay time. */
    private static final int DELAY_TIME = 100;
    /** Max random seed. */
    private static final int MAX_RANDOM_SEED = 32767;
    /** Source of the seeds that let the random sample replay its pixels. */
    private static final Random SEEDS = new Random();

    /** Shows how to use {@code line}. */
    public void lineSample() {
        SampleRunner.run(FunctionNames.LINE, s -> {
            setColor(s.maxColor());
            line(0, 0, s.maxX(), s.maxY());
            s.waitKey();
        });
    }

    /** Shows how to use {@code linerel}. */
    public void lineRelSample() {
        SampleRunner.run(FunctionNames.LINEREL, s -> {
            moveTo(20, 30);
            s.print(20, 30, Constants.COORDINATES_FORMAT, getX(), getY());
            lineRel(100, 100);
            outText(String.format(Constants.COORDINATES_FORMAT, getX(), getY()));
            s.waitKey();
        });
    }

    /** Shows how to use {@code lineto}. */
    public void lineToSample() {
        SampleRunner.run(FunctionNames.LINETO, s -> {
            moveTo(20, 30);
            s.print(20, 30, Constants.COORDINATES_FORMAT, getX(), getY());
            lineTo(100, 100);
            outText(String.format(Constants.COORDINATES_FORMAT, getX(), getY()));
            s.waitKey();
        });
    }

    /** Shows how to use {@code moveto}. */
    public void moveToSample() {
        SampleRunner.run(FunctionNames.MOVETO, s -> {
            moveTo(20, 30);
            putPixel(getX(), getY(), s.maxColor());
            s.print(20, 30, Constants.COORDINATES_FORMAT, getX(), getY());
            moveTo(100, 100);
            putPixel(getX(), getY(), s.maxColor());
            outText(String.format(Constants.COORDINATES_FORMAT, getX(), getY()));
            s.waitKey();
        });
    }

    /** Shows how to use {@code moverel}. */
    public void moveRelSample() {
        SampleRunner.run(FunctionNames.MOVEREL, s -> {
            moveTo(20, 30);
            putPixel(getX(), getY(), s.maxColor());
            s.print(20, 30, Constants.COORDINATES_FORMAT, getX(), getY());
            moveRel(100, 100);
            putPixel(getX(), getY(), s.maxColor());
            outText(String.format(Constants.COORDINATES_FORMAT, getX(), getY()));
            s.waitKey();
        });
    }

    /** Shows how to use {@code getx}. */
    public void getXSample() {
        SampleRunner.run(FunctionNames.GETX, LineSamples::showPosition);
    }

    /** Shows how to use {@code gety}. */
    public void getYSample() {
        SampleRunner.run(FunctionNames.GETY, LineSamples::showPosition);
    }

    /**
     * Shows the position.
     *
     * @param s screen of the sample
     */
    private static void showPosition(SampleScreen s) {
        moveTo(s.midX(), s.midY());
        outText(String.format("<-(%d, %d) is the here.", getX(), getY()));
        s.waitKey();
    }

    /** Shows how to use {@code putpixel}. */
    public void putPixelSample() {
        SampleRunner.run(FunctionNames.PUTPIXEL, LineSamples::randomPixels);
    }

    /** Same program as {@code putpixel}: the second pass erases the pixels it reads back. */
    public void getPixelSample() {
        SampleRunner.run(FunctionNames.GETPIXEL, LineSamples::randomPixels);
    }

    /**
     * Draws random pixels and then erases them until a key is pressed.
     *
     * @param s screen of the sample
     */
    private static void randomPixels(SampleScreen s) {
        int maxX = s.maxX() + 1;
        int maxY = s.maxY() + 1;
        int maxColor = s.maxColor() + 1;
        while (!kbhit()) {
            long seed = SEEDS.nextInt(MAX_RANDOM_SEED);
            Random random = new Random(seed);
            for (int i = 0; i < PIXEL_COUNT; i++) {
                putPixel(random.nextInt(maxX), random.nextInt(maxY), random.nextInt(maxColor));
            }
            delay(DELAY_TIME);
            random = new Random(seed);
            for (int i = 0; i < PIXEL_COUNT; i++) {
                int x = random.nextInt(maxX);
                int y = random.nextInt(maxY);
                int color = random.nextInt(maxColor);
                if (color == getPixel(x, y)) {
                    putPixel(x, y, 0);
                }
            }
        }
        s.waitKey();
    }

    /** Shows how to use {@code setlinestyle}. */
    public void setLineStyleSample() {
        SampleRunner.run(FunctionNames.SETLINESTYLE, s -> {
            int userPattern = 1;
            for (LineStyle style : LineStyle.values()) {
                setLineStyle(style, userPattern, 1);
                line(0, 0, s.midX() - 10, s.midY());
                rectangle(0, 0, s.maxX(), s.maxY());
                outTextXY(s.midX(), s.midY(), SampleScreen.LINE_STYLE_NAMES.get(style.ordinal()));
                s.waitKey();
                clearDevice();
            }
        });
    }

    /** Shows how to use {@code getlinesettings}. */
    public void getLineSettingsSample() {
        SampleRunner.run(FunctionNames.GETLINESETTINGS, s -> {
            LineSettingsDto info = getLineSettings();
            s.centerText();
            int height = s.lineHeight();
            s.print(s.midX(), s.midY(), "%s is the line style.",
                    SampleScreen.LINE_STYLE_NAMES.get(info.style().ordinal()));
            s.print(s.midX(), s.midY() + 2 * height, "0x%X is the user-defined line pattern.", info.userPattern());
            s.print(s.midX(), s.midY() + 4 * height, "%d is the line thickness.", info.thickness());
            s.waitKey();
        });
    }

    /** Shows how to use {@code setwritemode}. */
    public void setWriteModeSample() {
        SampleRunner.run(FunctionNames.SETWRITEMODE, s -> {
            setWriteMode(RasterOperation.XOR);
            line(0, 0, s.maxX(), s.maxY());
            s.waitKey();
            line(0, 0, s.maxX(), s.maxY());
            s.waitKey();
            setWriteMode(RasterOperation.COPY);
            line(0, 0, s.maxX(), s.maxY());
            s.waitKey();
        });
    }
}
