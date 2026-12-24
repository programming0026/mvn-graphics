package com.juniverse.graphics.examples.functionsamples;

import com.juniverse.graphics.dto.AspectRatio;
import com.juniverse.graphics.dto.Viewport;
import com.juniverse.graphics.image.BgiImage;
import com.juniverse.graphics.style.FillPattern;
import com.juniverse.graphics.style.RasterOperation;

import static com.juniverse.graphics.api.Bgi.*;

/**
 * Ports of the SDL_bgi test programs about the screen, the viewport, the pages, the aspect
 * ratio, the keyboard and the images: {@code cleardevice}, {@code clearviewport},
 * {@code setviewport}, {@code getviewsettings}, {@code setactivepage}, {@code getactivepage},
 * {@code setvisualpage}, {@code getvisualpage}, {@code getaspectratio}, {@code setaspectratio},
 * {@code delay}, {@code kbhit}, {@code imagesize}, {@code getimage} and {@code putimage}.
 */
public final class ScreenSamples {

    private static final int ARROW_SIZE = 10;
    private static final int ARROW_DELAY = 20;
    private static final int PAGES_TO_SAVE = 4;

    public void clearDeviceSample() {
        SampleRunner.run("cleardevice", s -> {
            setColor(s.maxColor());
            s.centerText();
            outTextXY(s.midX(), s.midY(), "Press any key to clear the screen:");
            s.waitKey();
            clearDevice();
            outTextXY(s.midX(), s.midY(), "Press any key to quit:");
            s.waitKey();
        });
    }

    public void clearViewportSample() {
        SampleRunner.run("clearviewport", s -> {
            setColor(s.maxColor());
            int height = textHeight("W");
            outTextXY(0, 0, "* <-- (0, 0) in default viewport");
            setViewport(50, 50, s.maxX() - 50, s.maxY() - 50, true);
            outTextXY(0, 0, "* <-- (0, 0) in smaller viewport");
            outTextXY(0, 2 * height, "Press any key to clear viewport:");
            s.waitKey();
            clearViewport();
            outTextXY(0, 0, "Press any key to quit:");
            s.waitKey();
        });
    }

    public void setViewportSample() {
        SampleRunner.run("setviewport", s -> {
            setColor(s.maxColor());
            outTextXY(0, 0, "* <-- (0, 0) in default viewport");
            setViewport(50, 50, s.maxX() - 50, s.maxY() - 50, true);
            outTextXY(0, 0, "* <-- (0, 0) in smaller viewport");
            s.waitKey();
        });
    }

    public void getViewSettingsSample() {
        SampleRunner.run("getviewsettings", s -> {
            Viewport view = getViewSettings();
            int height = s.lineHeight();
            s.centerText();
            s.print(s.midX(), s.midY(), "(%d, %d) is the upper left viewport corner.", view.left(), view.top());
            s.print(s.midX(), s.midY() + 2 * height, "(%d, %d) is the lower right viewport corner.",
                    view.right(), view.bottom());
            s.print(s.midX(), s.midY() + 4 * height, "Clipping is turned %s.", view.clip() ? "ON" : "OFF");
            s.waitKey();
        });
    }

    public void setActivePageSample() {
        SampleRunner.run("setactivepage", s -> twoPages(s, false));
    }

    public void getActivePageSample() {
        SampleRunner.run("getactivepage", s -> twoPages(s, true));
    }

    public void setVisualPageSample() {
        SampleRunner.run("setvisualpage", s -> twoPages(s, false));
    }

    public void getVisualPageSample() {
        SampleRunner.run("getvisualpage", s -> {
            int height = textHeight("W");
            setActivePage(1);
            line(0, 0, s.maxX(), s.maxY());
            s.centerText();
            outTextXY(s.midX(), s.midY(), "This is page #1:");
            outTextXY(s.midX(), s.midY() + height, "Press any key to halt:");
            int visual = getVisualPage();
            setActivePage(visual);   // draw on the page that is being shown
            s.print(s.midX(), s.midY(), "This is page #%d.", visual);
            outTextXY(s.midX(), s.midY() + height, "Press any key to view page #1:");
            s.waitKey();
            setVisualPage(1);
            s.waitKey();
        });
    }

    /** Draws on page 1 while page 0 is shown, then shows page 1 (setactivepage, getactivepage). */
    private static void twoPages(SampleScreen s, boolean showPageNumber) {
        int height = textHeight("W");
        setActivePage(1);
        line(0, 0, s.maxX(), s.maxY());
        s.centerText();
        if (showPageNumber) {
            s.print(s.midX(), s.midY(), "This is page #%d:", getActivePage());
        } else {
            outTextXY(s.midX(), s.midY(), "This is page #1:");
        }
        outTextXY(s.midX(), s.midY() + height, "Press any key to halt:");
        setActivePage(0);
        if (showPageNumber) {
            s.print(s.midX(), s.midY(), "This is page #%d:", getActivePage());
        } else {
            outTextXY(s.midX(), s.midY(), "This is page #0.");
        }
        outTextXY(s.midX(), s.midY() + height, "Press any key to view page #1:");
        s.waitKey();
        setVisualPage(1);
        s.waitKey();
    }

    public void getAspectRatioSample() {
        SampleRunner.run("getaspectratio", s -> {
            setColor(s.maxColor());
            AspectRatio ratio = getAspectRatio();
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

    public void setAspectRatioSample() {
        SampleRunner.run("setaspectratio", s -> {
            setColor(s.maxColor());
            AspectRatio ratio = getAspectRatio();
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

    public void delaySample() {
        SampleRunner.run("delay", s -> {
            for (FillPattern pattern : SampleScreen.fillPatterns(FillPattern.SOLID)) {
                setFillStyle(pattern, s.maxColor());
                bar(s.midX() - 50, s.midY() - 50, s.midX() + 50, s.midY() + 50);
                delay(500);
            }
        });
    }

    /** Writes a growing list of numbers once a second until a key is pressed. */
    public void kbhitSample() {
        SampleRunner.run("kbhit", s -> {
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

    public void imageSizeSample() {
        SampleRunner.run("imagesize", s -> {
            int y = s.maxY() / 2;
            drawArrow(0, y);
            int size = imageSize(0, y - ARROW_SIZE, 4 * ARROW_SIZE, y + ARROW_SIZE);
            s.print(0, 10, "The arrow takes %d bytes.", size);
            animateArrow(s, y);
        });
    }

    public void getImageSample() {
        SampleRunner.run("getimage", s -> {
            rectangle(0, 0, s.maxX(), s.maxY());
            line(0, 0, s.maxX(), s.maxY());
            line(0, s.maxY(), s.maxX(), 0);
            // save the screen in four horizontal blocks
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

    public void putImageSample() {
        SampleRunner.run("putimage", s -> {
            int y = s.maxY() / 2;
            drawArrow(0, y);
            animateArrow(s, y);
        });
    }

    /** Grabs the arrow at (0, y) and moves it across the screen with XOR until a key is pressed. */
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

    private static void drawArrow(int x, int y) {
        moveTo(x, y);
        lineRel(4 * ARROW_SIZE, 0);
        lineRel(-2 * ARROW_SIZE, -ARROW_SIZE);
        lineRel(0, 2 * ARROW_SIZE);
        lineRel(2 * ARROW_SIZE, -ARROW_SIZE);
    }
}
