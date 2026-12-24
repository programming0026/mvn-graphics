package com.juniverse.graphics.examples.functionsamples;

import com.juniverse.graphics.dto.AspectRatioDto;
import com.juniverse.graphics.dto.ViewportDto;
import com.juniverse.graphics.enums.FillPattern;
import com.juniverse.graphics.enums.RasterOperation;
import com.juniverse.graphics.examples.util.Constants;
import com.juniverse.graphics.examples.util.FunctionNames;
import com.juniverse.graphics.image.BgiImage;

import static com.juniverse.graphics.api.Bgi.bar;
import static com.juniverse.graphics.api.Bgi.circle;
import static com.juniverse.graphics.api.Bgi.clearDevice;
import static com.juniverse.graphics.api.Bgi.clearViewport;
import static com.juniverse.graphics.api.Bgi.delay;
import static com.juniverse.graphics.api.Bgi.getActivePage;
import static com.juniverse.graphics.api.Bgi.getAspectRatio;
import static com.juniverse.graphics.api.Bgi.getImage;
import static com.juniverse.graphics.api.Bgi.getViewSettings;
import static com.juniverse.graphics.api.Bgi.getVisualPage;
import static com.juniverse.graphics.api.Bgi.imageSize;
import static com.juniverse.graphics.api.Bgi.kbhit;
import static com.juniverse.graphics.api.Bgi.line;
import static com.juniverse.graphics.api.Bgi.lineRel;
import static com.juniverse.graphics.api.Bgi.moveTo;
import static com.juniverse.graphics.api.Bgi.outTextXY;
import static com.juniverse.graphics.api.Bgi.putImage;
import static com.juniverse.graphics.api.Bgi.rectangle;
import static com.juniverse.graphics.api.Bgi.setActivePage;
import static com.juniverse.graphics.api.Bgi.setAspectRatio;
import static com.juniverse.graphics.api.Bgi.setColor;
import static com.juniverse.graphics.api.Bgi.setFillStyle;
import static com.juniverse.graphics.api.Bgi.setViewport;
import static com.juniverse.graphics.api.Bgi.setVisualPage;
import static com.juniverse.graphics.api.Bgi.textHeight;

/**
 * Ports of the SDL_bgi test programs about the screen, the viewport, the pages, the aspect
 * ratio, the keyboard and the images: {@code cleardevice}, {@code clearviewport},
 * {@code setviewport}, {@code getviewsettings}, {@code setactivepage}, {@code getactivepage},
 * {@code setvisualpage}, {@code getvisualpage}, {@code getaspectratio}, {@code setaspectratio},
 * {@code delay}, {@code kbhit}, {@code imagesize}, {@code getimage} and {@code putimage}.
 */
public final class ScreenSamples {

    /** Arrow size. */
    private static final int ARROW_SIZE = 10;
    /** Arrow delay. */
    private static final int ARROW_DELAY = 20;
    /** Pages to save. */
    private static final int PAGES_TO_SAVE = 4;

    /** Shows how to use {@code cleardevice}. */
    public void clearDeviceSample() {
        SampleRunner.run(FunctionNames.CLEARDEVICE, s -> {
            setColor(s.maxColor());
            s.centerText();
            outTextXY(s.midX(), s.midY(), "Press any key to clear the screen:");
            s.waitKey();
            clearDevice();
            outTextXY(s.midX(), s.midY(), Constants.PRESS_KEY_TO_QUIT);
            s.waitKey();
        });
    }

    /** Shows how to use {@code clearviewport}. */
    public void clearViewportSample() {
        SampleRunner.run(FunctionNames.CLEARVIEWPORT, s -> {
            setColor(s.maxColor());
            int height = textHeight("W");
            outTextXY(0, 0, Constants.DEFAULT_VIEWPORT_ORIGIN);
            setViewport(50, 50, s.maxX() - 50, s.maxY() - 50, true);
            outTextXY(0, 0, Constants.SMALLER_VIEWPORT_ORIGIN);
            outTextXY(0, 2 * height, "Press any key to clear viewport:");
            s.waitKey();
            clearViewport();
            outTextXY(0, 0, Constants.PRESS_KEY_TO_QUIT);
            s.waitKey();
        });
    }

    /** Shows how to use {@code setviewport}. */
    public void setViewportSample() {
        SampleRunner.run(FunctionNames.SETVIEWPORT, s -> {
            setColor(s.maxColor());
            outTextXY(0, 0, Constants.DEFAULT_VIEWPORT_ORIGIN);
            setViewport(50, 50, s.maxX() - 50, s.maxY() - 50, true);
            outTextXY(0, 0, Constants.SMALLER_VIEWPORT_ORIGIN);
            s.waitKey();
        });
    }

    /** Shows how to use {@code getviewsettings}. */
    public void getViewSettingsSample() {
        SampleRunner.run(FunctionNames.GETVIEWSETTINGS, s -> {
            ViewportDto view = getViewSettings();
            int height = s.lineHeight();
            s.centerText();
            s.print(s.midX(), s.midY(), "(%d, %d) is the upper left viewport corner.", view.left(), view.top());
            s.print(s.midX(), s.midY() + 2 * height, "(%d, %d) is the lower right viewport corner.",
                    view.right(), view.bottom());
            s.print(s.midX(), s.midY() + 4 * height, "Clipping is turned %s.", view.clip() ? "ON" : "OFF");
            s.waitKey();
        });
    }

    /** Shows how to use {@code setactivepage}. */
    public void setActivePageSample() {
        SampleRunner.run(FunctionNames.SETACTIVEPAGE, s -> twoPages(s, false));
    }

    /** Shows how to use {@code getactivepage}. */
    public void getActivePageSample() {
        SampleRunner.run(FunctionNames.GETACTIVEPAGE, s -> twoPages(s, true));
    }

    /** Shows how to use {@code setvisualpage}. */
    public void setVisualPageSample() {
        SampleRunner.run(FunctionNames.SETVISUALPAGE, s -> twoPages(s, false));
    }

    /** Reads the visual page and makes it the active one, to draw on the page being shown. */
    public void getVisualPageSample() {
        SampleRunner.run(FunctionNames.GETVISUALPAGE, s -> {
            int height = textHeight("W");
            setActivePage(1);
            line(0, 0, s.maxX(), s.maxY());
            s.centerText();
            outTextXY(s.midX(), s.midY(), Constants.PAGE_ONE_MESSAGE);
            outTextXY(s.midX(), s.midY() + height, Constants.PRESS_KEY_TO_HALT);
            int visual = getVisualPage();
            setActivePage(visual);
            s.print(s.midX(), s.midY(), "This is page #%d.", visual);
            outTextXY(s.midX(), s.midY() + height, Constants.PRESS_KEY_TO_VIEW_PAGE_ONE);
            s.waitKey();
            setVisualPage(1);
            s.waitKey();
        });
    }

    /**
     * Draws on page 1 while page 0 is shown, then shows page 1 (setactivepage, getactivepage).
     *
     * @param s screen of the sample
     * @param showPageNumber whether to print the active page number
     */
    private static void twoPages(SampleScreen s, boolean showPageNumber) {
        int height = textHeight("W");
        setActivePage(1);
        line(0, 0, s.maxX(), s.maxY());
        s.centerText();
        if (showPageNumber) {
            s.print(s.midX(), s.midY(), Constants.PAGE_NUMBER_FORMAT, getActivePage());
        } else {
            outTextXY(s.midX(), s.midY(), Constants.PAGE_ONE_MESSAGE);
        }
        outTextXY(s.midX(), s.midY() + height, Constants.PRESS_KEY_TO_HALT);
        setActivePage(0);
        if (showPageNumber) {
            s.print(s.midX(), s.midY(), Constants.PAGE_NUMBER_FORMAT, getActivePage());
        } else {
            outTextXY(s.midX(), s.midY(), "This is page #0.");
        }
        outTextXY(s.midX(), s.midY() + height, Constants.PRESS_KEY_TO_VIEW_PAGE_ONE);
        s.waitKey();
        setVisualPage(1);
        s.waitKey();
    }

    /** Shows how to use {@code getaspectratio}. */
    public void getAspectRatioSample() {
        SampleRunner.run(FunctionNames.GETASPECTRATIO, s -> {
            setColor(s.maxColor());
            AspectRatioDto ratio = getAspectRatio();
            circle(s.midX(), s.midY(), 100);
            s.waitKey();
            clearDevice();
            setAspectRatio(ratio.x() / 2, ratio.y());
            circle(s.midX(), s.midY(), 100);
            s.waitKey();
            clearDevice();
            setAspectRatio(ratio.x(), ratio.y() / 2);
            circle(s.midX(), s.midY(), 100);
            s.waitKey();
        });
    }

    /** Shows how to use {@code setaspectratio}. */
    public void setAspectRatioSample() {
        SampleRunner.run(FunctionNames.SETASPECTRATIO, s -> {
            setColor(s.maxColor());
            AspectRatioDto ratio = getAspectRatio();
            circle(s.midX(), s.midY(), 100);
            s.waitKey();
            clearDevice();
            setAspectRatio(ratio.x() / 2, ratio.y());
            circle(s.midX(), s.midY(), 100);
            s.waitKey();
            clearDevice();
            setAspectRatio(ratio.x(), ratio.y() / 2);
            circle(s.midX(), s.midY(), 100);
            s.waitKey();
        });
    }

    /** Shows how to use {@code delay}. */
    public void delaySample() {
        SampleRunner.run(FunctionNames.DELAY, s -> {
            for (FillPattern pattern : SampleScreen.fillPatterns(FillPattern.SOLID)) {
                setFillStyle(pattern, s.maxColor());
                bar(s.midX() - 50, s.midY() - 50, s.midX() + 50, s.midY() + 50);
                delay(500);
            }
        });
    }

    /** Writes a growing list of numbers once a second until a key is pressed. */
    public void kbhitSample() {
        SampleRunner.run(FunctionNames.KBHIT, s -> {
            outTextXY(20, 130, "Click in this graphics window,");
            outTextXY(20, 140, "and then press a key to stop.");
            outTextXY(10, 10, "Here are some numbers:");
            for (int i = 0; !kbhit(); i++) {
                outTextXY(20 + (i / 10) * 40, (i % 10) * 10, Integer.toString(i));
                delay(1000);
            }
            s.waitKey();
        });
    }

    /** Shows how to use {@code imagesize}. */
    public void imageSizeSample() {
        SampleRunner.run(FunctionNames.IMAGESIZE, s -> {
            int y = s.maxY() / 2;
            drawArrow(0, y);
            int size = imageSize(0, y - ARROW_SIZE, 4 * ARROW_SIZE, y + ARROW_SIZE);
            s.print(0, 10, "The arrow takes %d bytes.", size);
            animateArrow(s, y);
        });
    }

    /** Saves the screen in four horizontal blocks, clears it and puts them back. */
    public void getImageSample() {
        SampleRunner.run(FunctionNames.GETIMAGE, s -> {
            rectangle(0, 0, s.maxX(), s.maxY());
            line(0, 0, s.maxX(), s.maxY());
            line(0, s.maxY(), s.maxX(), 0);
            int step = (s.maxY() + 1) / PAGES_TO_SAVE;
            BgiImage[] blocks = new BgiImage[PAGES_TO_SAVE];
            int top = 0;
            int bottom = step;
            for (int block = 0; block < PAGES_TO_SAVE; block++) {
                blocks[block] = getImage(0, top, s.maxX(), bottom);
                top = bottom + 1;
                bottom += step + 1;
            }
            s.waitKey();
            clearDevice();
            top = 0;
            for (int block = 0; block < PAGES_TO_SAVE; block++) {
                putImage(0, top, blocks[block], RasterOperation.COPY);
                top += step + 1;
            }
            s.waitKey();
        });
    }

    /** Shows how to use {@code putimage}. */
    public void putImageSample() {
        SampleRunner.run(FunctionNames.PUTIMAGE, s -> {
            int y = s.maxY() / 2;
            drawArrow(0, y);
            animateArrow(s, y);
        });
    }

    /**
     * Grabs the arrow at (0, y) and moves it across the screen with XOR until a key is pressed.
     *
     * @param s screen of the sample
     * @param y y coordinate, in pixels
     */
    private static void animateArrow(SampleScreen s, int y) {
        int x = 0;
        BgiImage arrow = getImage(x, y - ARROW_SIZE, x + 4 * ARROW_SIZE, y + ARROW_SIZE);
        while (!kbhit()) {
            putImage(x, y - ARROW_SIZE, arrow, RasterOperation.XOR);
            x += ARROW_SIZE;
            if (x >= s.maxX()) {
                x = 0;
            }
            putImage(x, y - ARROW_SIZE, arrow, RasterOperation.XOR);
            delay(ARROW_DELAY);
        }
        s.waitKey();
    }

    /**
     * Draws the arrow.
     *
     * @param x x coordinate, in pixels
     * @param y y coordinate, in pixels
     */
    private static void drawArrow(int x, int y) {
        moveTo(x, y);
        lineRel(4 * ARROW_SIZE, 0);
        lineRel(-2 * ARROW_SIZE, -ARROW_SIZE);
        lineRel(0, 2 * ARROW_SIZE);
        lineRel(2 * ARROW_SIZE, -ARROW_SIZE);
    }
}
