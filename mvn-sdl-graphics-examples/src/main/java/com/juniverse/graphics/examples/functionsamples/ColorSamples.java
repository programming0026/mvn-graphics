package com.juniverse.graphics.examples.functionsamples;

import com.juniverse.graphics.color.BgiColor;
import com.juniverse.graphics.dto.FillSettings;
import com.juniverse.graphics.style.FillPattern;

import static com.juniverse.graphics.api.Bgi.*;

/**
 * Ports of the SDL_bgi test programs about colors, palette and fill styles: {@code setcolor},
 * {@code getcolor}, {@code getmaxcolor}, {@code setbkcolor}, {@code getbkcolor},
 * {@code setfillstyle}, {@code getfillsettings}, {@code setfillpattern}, {@code getfillpattern},
 * {@code getdefaultpalette}, {@code getpalette}, {@code getpalettesize}, {@code setpalette}
 * and {@code setallpalette}.
 */
public final class ColorSamples {

    private static final int[] USER_PATTERN = {0x00, 0x70, 0x20, 0x27, 0x24, 0x24, 0x07, 0x00};
    private static final int[] SECOND_PATTERN = {0x00, 0x70, 0x20, 0x27, 0x25, 0x27, 0x04, 0x04};

    public void setColorSample() {
        SampleRunner.run("setcolor", s -> {
            s.centerText();
            for (int color = 1; color <= s.maxColor(); color++) {
                clearDevice();
                setColor(color);
                s.print(s.midX(), s.midY(), "Color: %d", color);
                s.waitKey();
            }
        });
    }

    public void getColorSample() {
        SampleRunner.run("getcolor", s -> {
            setColor(s.maxColor());
            s.centerText();
            s.print(s.midX(), s.midY(), "%d is the current drawing color.", getColor());
            s.waitKey();
        });
    }

    public void getMaxColorSample() {
        SampleRunner.run("getmaxcolor", s -> {
            s.centerText();
            s.print(s.midX(), s.midY(), "This mode supports colors 0..%d", getMaxColor());
            s.waitKey();
        });
    }

    public void setBkColorSample() {
        SampleRunner.run("setbkcolor", s -> {
            s.centerText();
            for (int background = 0; background <= s.maxColor(); background++) {
                setBkColor(background);
                clearDevice();
                if (background == BgiColor.WHITE.code()) {
                    setColor(BgiColor.BLUE);   // white text on white would not be seen
                }
                s.print(s.midX(), s.midY(), "Background color: %d", background);
                s.waitKey();
            }
        });
    }

    public void getBkColorSample() {
        SampleRunner.run("getbkcolor", s -> {
            setColor(s.maxColor());
            s.centerText();
            s.print(s.midX(), s.midY(), "%d is the current background color.", getBkColor());
            s.waitKey();
        });
    }

    public void setFillStyleSample() {
        SampleRunner.run("setfillstyle", s -> {
            for (FillPattern style : SampleScreen.fillPatterns(FillPattern.EMPTY)) {
                setFillStyle(style, s.maxColor());
                bar3d(0, 0, s.midX() - 10, s.midY(), 0, false);
                outTextXY(s.midX(), s.midY(), SampleScreen.FILL_STYLE_NAMES.get(style.ordinal()));
                s.waitKey();
                clearDevice();
            }
            s.waitKey();
        });
    }

    public void getFillSettingsSample() {
        SampleRunner.run("getfillsettings", s -> {
            FillSettings info = getFillSettings();
            s.centerText();
            s.print(s.midX(), s.midY(), "%s is the fill style.",
                    SampleScreen.FILL_STYLE_NAMES.get(info.pattern().ordinal()));
            s.print(s.midX(), s.midY() + 2 * s.lineHeight(), "%d is the fill color.", info.color());
            s.waitKey();
        });
    }

    public void setFillPatternSample() {
        SampleRunner.run("setfillpattern", s -> {
            setColor(s.maxColor());
            setFillPattern(USER_PATTERN, s.maxColor());
            bar(0, 0, s.maxX(), s.maxY());
            s.waitKey();
        });
    }

    public void getFillPatternSample() {
        SampleRunner.run("getfillpattern", s -> {
            setColor(s.maxColor());
            setFillPattern(SECOND_PATTERN, s.maxColor());
            bar(0, 0, s.maxX(), s.maxY());
            s.waitKey();

            int[] pattern = getFillPattern();   // the current user-defined pattern
            pattern[4] = (pattern[4] - 1) & 0xFF;
            pattern[5] = (pattern[5] - 3) & 0xFF;
            pattern[6] = (pattern[6] + 3) & 0xFF;
            pattern[7] = (pattern[7] - 4) & 0xFF;
            setFillPattern(pattern, s.maxColor());
            bar(0, 0, s.maxX(), s.maxY());
            s.waitKey();
        });
    }

    public void getDefaultPaletteSample() {
        SampleRunner.run("getdefaultpalette", s -> {
            int[] defaults = getDefaultPalette();
            int y = 0;
            for (int i = 0; i < defaults.length; i++, y += 8) {
                s.print(0, y, "colors[%d] = %d", i, defaults[i]);
                s.waitKey();
            }
            s.waitKey();
        });
    }

    public void getPaletteSample() {
        SampleRunner.run("getpalette", s -> {
            int[] palette = getPalette();
            int height = s.lineHeight();
            int y = 10;
            s.print(0, y, "The palette has %d modifiable entries.", palette.length);
            if (palette.length != 0) {
                y += 2 * height;
                outTextXY(0, y, "Here are the current values:");
                y += 2 * height;
                for (int i = 0; i < palette.length; i++, y += height) {
                    s.print(0, y, "palette[%02d]: 0x%06X", i, palette[i]);
                }
            }
            s.waitKey();
        });
    }

    public void getPaletteSizeSample() {
        SampleRunner.run("getpalettesize", s -> {
            s.centerText();
            s.print(s.midX(), s.midY(), "The palette has %d modifiable entries.", getPaletteSize());
            s.waitKey();
        });
    }

    public void setPaletteSample() {
        SampleRunner.run("setpalette", s -> {
            listColors(s, 10);
            s.waitKey();
            for (int color = 1; color <= s.maxColor(); color++) {
                setPalette(color, BgiColor.BLACK.code());
                s.waitKey();
            }
        });
    }

    public void setAllPaletteSample() {
        SampleRunner.run("setallpalette", s -> {
            int[] saved = getPalette();
            listColors(s, 10);
            s.waitKey();
            for (int color = 1; color <= s.maxColor(); color++) {
                setPalette(color, BgiColor.BLACK.code());
                s.waitKey();
            }
            setAllPalette(saved);
            listColors(s, 0);
            s.waitKey();
        });
    }

    /** Writes "Color: n" for every color, each one in its own color. */
    private static void listColors(SampleScreen s, int firstY) {
        int y = firstY;
        int height = 2 * s.lineHeight();
        for (int color = 1; color <= s.maxColor(); color++) {
            setColor(color);
            s.print(1, y, "Color: %d", color);
            y += height;
        }
    }
}
