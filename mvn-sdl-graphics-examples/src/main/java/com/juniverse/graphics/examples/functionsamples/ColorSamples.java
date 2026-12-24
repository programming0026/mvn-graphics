package com.juniverse.graphics.examples.functionsamples;

import com.juniverse.graphics.dto.FillSettingsDto;
import com.juniverse.graphics.enums.BgiColor;
import com.juniverse.graphics.enums.FillPattern;
import com.juniverse.graphics.examples.util.Constants;
import com.juniverse.graphics.examples.util.FunctionNames;

import static com.juniverse.graphics.api.Bgi.bar3d;
import static com.juniverse.graphics.api.Bgi.bar;
import static com.juniverse.graphics.api.Bgi.clearDevice;
import static com.juniverse.graphics.api.Bgi.getBkColor;
import static com.juniverse.graphics.api.Bgi.getColor;
import static com.juniverse.graphics.api.Bgi.getDefaultPalette;
import static com.juniverse.graphics.api.Bgi.getFillPattern;
import static com.juniverse.graphics.api.Bgi.getFillSettings;
import static com.juniverse.graphics.api.Bgi.getMaxColor;
import static com.juniverse.graphics.api.Bgi.getPalette;
import static com.juniverse.graphics.api.Bgi.getPaletteSize;
import static com.juniverse.graphics.api.Bgi.outTextXY;
import static com.juniverse.graphics.api.Bgi.setAllPalette;
import static com.juniverse.graphics.api.Bgi.setBkColor;
import static com.juniverse.graphics.api.Bgi.setColor;
import static com.juniverse.graphics.api.Bgi.setFillPattern;
import static com.juniverse.graphics.api.Bgi.setFillStyle;
import static com.juniverse.graphics.api.Bgi.setPalette;

/**
 * Ports of the SDL_bgi test programs about colors, palette and fill styles: {@code setcolor},
 * {@code getcolor}, {@code getmaxcolor}, {@code setbkcolor}, {@code getbkcolor},
 * {@code setfillstyle}, {@code getfillsettings}, {@code setfillpattern}, {@code getfillpattern},
 * {@code getdefaultpalette}, {@code getpalette}, {@code getpalettesize}, {@code setpalette}
 * and {@code setallpalette}.
 */
public final class ColorSamples {

    /** User pattern. */
    private static final int[] USER_PATTERN = {0x00, 0x70, 0x20, 0x27, 0x24, 0x24, 0x07, 0x00};
    /** Second pattern. */
    private static final int[] SECOND_PATTERN = {0x00, 0x70, 0x20, 0x27, 0x25, 0x27, 0x04, 0x04};

    /** Shows how to use {@code setcolor}. */
    public void setColorSample() {
        SampleRunner.run(FunctionNames.SETCOLOR, s -> {
            s.centerText();
            for (int color = 1; color <= s.maxColor(); color++) {
                clearDevice();
                setColor(color);
                s.print(s.midX(), s.midY(), Constants.COLOR_FORMAT, color);
                s.waitKey();
            }
        });
    }

    /** Shows how to use {@code getcolor}. */
    public void getColorSample() {
        SampleRunner.run(FunctionNames.GETCOLOR, s -> {
            setColor(s.maxColor());
            s.centerText();
            s.print(s.midX(), s.midY(), "%d is the current drawing color.", getColor());
            s.waitKey();
        });
    }

    /** Shows how to use {@code getmaxcolor}. */
    public void getMaxColorSample() {
        SampleRunner.run(FunctionNames.GETMAXCOLOR, s -> {
            s.centerText();
            s.print(s.midX(), s.midY(), "This mode supports colors 0..%d", getMaxColor());
            s.waitKey();
        });
    }

    /** Cycles the background color; on a white background the text switches to blue. */
    public void setBkColorSample() {
        SampleRunner.run(FunctionNames.SETBKCOLOR, s -> {
            s.centerText();
            for (int background = 0; background <= s.maxColor(); background++) {
                setBkColor(background);
                clearDevice();
                if (background == BgiColor.WHITE.code()) {
                    setColor(BgiColor.BLUE);
                }
                s.print(s.midX(), s.midY(), "Background color: %d", background);
                s.waitKey();
            }
        });
    }

    /** Shows how to use {@code getbkcolor}. */
    public void getBkColorSample() {
        SampleRunner.run(FunctionNames.GETBKCOLOR, s -> {
            setColor(s.maxColor());
            s.centerText();
            s.print(s.midX(), s.midY(), "%d is the current background color.", getBkColor());
            s.waitKey();
        });
    }

    /** Shows how to use {@code setfillstyle}. */
    public void setFillStyleSample() {
        SampleRunner.run(FunctionNames.SETFILLSTYLE, s -> {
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

    /** Shows how to use {@code getfillsettings}. */
    public void getFillSettingsSample() {
        SampleRunner.run(FunctionNames.GETFILLSETTINGS, s -> {
            FillSettingsDto info = getFillSettings();
            s.centerText();
            s.print(s.midX(), s.midY(), "%s is the fill style.",
                    SampleScreen.FILL_STYLE_NAMES.get(info.pattern().ordinal()));
            s.print(s.midX(), s.midY() + 2 * s.lineHeight(), "%d is the fill color.", info.color());
            s.waitKey();
        });
    }

    /** Shows how to use {@code setfillpattern}. */
    public void setFillPatternSample() {
        SampleRunner.run(FunctionNames.SETFILLPATTERN, s -> {
            setColor(s.maxColor());
            setFillPattern(USER_PATTERN, s.maxColor());
            bar(0, 0, s.maxX(), s.maxY());
            s.waitKey();
        });
    }

    /** Shows how to use {@code getfillpattern}. */
    public void getFillPatternSample() {
        SampleRunner.run(FunctionNames.GETFILLPATTERN, s -> {
            setColor(s.maxColor());
            setFillPattern(SECOND_PATTERN, s.maxColor());
            bar(0, 0, s.maxX(), s.maxY());
            s.waitKey();

            int[] pattern = getFillPattern();
            pattern[4] = (pattern[4] - 1) & 0xFF;
            pattern[5] = (pattern[5] - 3) & 0xFF;
            pattern[6] = (pattern[6] + 3) & 0xFF;
            pattern[7] = (pattern[7] - 4) & 0xFF;
            setFillPattern(pattern, s.maxColor());
            bar(0, 0, s.maxX(), s.maxY());
            s.waitKey();
        });
    }

    /** Shows how to use {@code getdefaultpalette}. */
    public void getDefaultPaletteSample() {
        SampleRunner.run(FunctionNames.GETDEFAULTPALETTE, s -> {
            int[] defaults = getDefaultPalette();
            int y = 0;
            for (int i = 0; i < defaults.length; i++, y += 8) {
                s.print(0, y, "colors[%d] = %d", i, defaults[i]);
                s.waitKey();
            }
            s.waitKey();
        });
    }

    /** Shows how to use {@code getpalette}. */
    public void getPaletteSample() {
        SampleRunner.run(FunctionNames.GETPALETTE, s -> {
            int[] palette = getPalette();
            int height = s.lineHeight();
            int y = 10;
            s.print(0, y, Constants.PALETTE_SIZE_FORMAT, palette.length);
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

    /** Shows how to use {@code getpalettesize}. */
    public void getPaletteSizeSample() {
        SampleRunner.run(FunctionNames.GETPALETTESIZE, s -> {
            s.centerText();
            s.print(s.midX(), s.midY(), Constants.PALETTE_SIZE_FORMAT, getPaletteSize());
            s.waitKey();
        });
    }

    /** Shows how to use {@code setpalette}. */
    public void setPaletteSample() {
        SampleRunner.run(FunctionNames.SETPALETTE, s -> {
            listColors(s, 10);
            s.waitKey();
            for (int color = 1; color <= s.maxColor(); color++) {
                setPalette(color, BgiColor.BLACK.code());
                s.waitKey();
            }
        });
    }

    /** Shows how to use {@code setallpalette}. */
    public void setAllPaletteSample() {
        SampleRunner.run(FunctionNames.SETALLPALETTE, s -> {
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

    /**
     * Writes "Color: n" for every color, each one in its own color.
     *
     * @param s screen of the sample
     * @param firstY y coordinate of the first line
     */
    private static void listColors(SampleScreen s, int firstY) {
        int y = firstY;
        int height = 2 * s.lineHeight();
        for (int color = 1; color <= s.maxColor(); color++) {
            setColor(color);
            s.print(1, y, Constants.COLOR_FORMAT, color);
            y += height;
        }
    }
}
