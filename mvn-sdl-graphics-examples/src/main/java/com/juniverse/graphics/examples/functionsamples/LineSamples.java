package com.juniverse.graphics.examples.functionsamples;

import com.juniverse.graphics.dto.LineSettings;
import com.juniverse.graphics.style.LineStyle;
import com.juniverse.graphics.style.RasterOperation;

import java.util.Random;

import static com.juniverse.graphics.api.Bgi.*;

/**
 * Ports of the SDL_bgi test programs about lines, the current position and pixels:
 * {@code line}, {@code linerel}, {@code lineto}, {@code moveto}, {@code moverel}, {@code getx},
 * {@code gety}, {@code putpixel}, {@code getpixel}, {@code setlinestyle}, {@code getlinesettings}
 * and {@code setwritemode}.
 */
public final class LineSamples {

    private static final int PIXEL_COUNT = 1000;
    private static final int DELAY_TIME = 100;
    private static final int MAX_RANDOM_SEED = 32767;

    public void lineSample() {
        SampleRunner.run("line", s -> {
            setColor(s.maxColor());
            line(0, 0, s.maxX(), s.maxY());
            s.waitKey();
        });
    }

    public void lineRelSample() {
        SampleRunner.run("linerel", s -> {
            moveTo(20, 30);
            s.print(20, 30, " (%d, %d)", getX(), getY());
            lineRel(100, 100);
            outText(String.format(" (%d, %d)", getX(), getY()));
            s.waitKey();
        });
    }

    public void lineToSample() {
        SampleRunner.run("lineto", s -> {
            moveTo(20, 30);
            s.print(20, 30, " (%d, %d)", getX(), getY());
            lineTo(100, 100);
            outText(String.format(" (%d, %d)", getX(), getY()));
            s.waitKey();
        });
    }

    public void moveToSample() {
        SampleRunner.run("moveto", s -> {
            moveTo(20, 30);
            putPixel(getX(), getY(), s.maxColor());
            s.print(20, 30, " (%d, %d)", getX(), getY());
            moveTo(100, 100);
            putPixel(getX(), getY(), s.maxColor());
            outText(String.format(" (%d, %d)", getX(), getY()));
            s.waitKey();
        });
    }

    public void moveRelSample() {
        SampleRunner.run("moverel", s -> {
            moveTo(20, 30);
            putPixel(getX(), getY(), s.maxColor());
            s.print(20, 30, " (%d, %d)", getX(), getY());
            moveRel(100, 100);
            putPixel(getX(), getY(), s.maxColor());
            outText(String.format(" (%d, %d)", getX(), getY()));
            s.waitKey();
        });
    }

    public void getXSample() {
        SampleRunner.run("getx", LineSamples::showPosition);
    }

    public void getYSample() {
        SampleRunner.run("gety", LineSamples::showPosition);
    }

    private static void showPosition(SampleScreen s) {
        moveTo(s.midX(), s.midY());
        outText(String.format("<-(%d, %d) is the here.", getX(), getY()));
        s.waitKey();
    }

    public void putPixelSample() {
        SampleRunner.run("putpixel", LineSamples::randomPixels);
    }

    /** Same program as {@code putpixel}: the second pass erases the pixels it reads back. */
    public void getPixelSample() {
        SampleRunner.run("getpixel", LineSamples::randomPixels);
    }

    private static void randomPixels(SampleScreen s) {
        int maxX = s.maxX() + 1;
        int maxY = s.maxY() + 1;
        int maxColor = s.maxColor() + 1;
        Random seeds = new Random();
        while (!kbhit()) {
            long seed = seeds.nextInt(MAX_RANDOM_SEED);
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

    public void setLineStyleSample() {
        SampleRunner.run("setlinestyle", s -> {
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

    public void getLineSettingsSample() {
        SampleRunner.run("getlinesettings", s -> {
            LineSettings info = getLineSettings();
            s.centerText();
            int height = s.lineHeight();
            s.print(s.midX(), s.midY(), "%s is the line style.", SampleScreen.LINE_STYLE_NAMES.get(info.style().ordinal()));
            s.print(s.midX(), s.midY() + 2 * height, "0x%X is the user-defined line pattern.", info.userPattern());
            s.print(s.midX(), s.midY() + 4 * height, "%d is the line thickness.", info.thickness());
            s.waitKey();
        });
    }

    public void setWriteModeSample() {
        SampleRunner.run("setwritemode", s -> {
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
