package com.juniverse.graphics.examples.bgidemo;

import com.juniverse.graphics.dto.ViewportDto;
import com.juniverse.graphics.enums.BgiColor;
import com.juniverse.graphics.enums.FontName;
import com.juniverse.graphics.enums.HorizontalAlignment;
import com.juniverse.graphics.enums.TextDirection;
import com.juniverse.graphics.enums.VerticalAlignment;
import com.juniverse.graphics.examples.util.Constants;

import static com.juniverse.graphics.api.Bgi.clearDevice;
import static com.juniverse.graphics.api.Bgi.getGraphMode;
import static com.juniverse.graphics.api.Bgi.getViewSettings;
import static com.juniverse.graphics.api.Bgi.getch;
import static com.juniverse.graphics.api.Bgi.outTextXY;
import static com.juniverse.graphics.api.Bgi.restoreCrtMode;
import static com.juniverse.graphics.api.Bgi.setBkColor;
import static com.juniverse.graphics.api.Bgi.setColor;
import static com.juniverse.graphics.api.Bgi.setGraphMode;
import static com.juniverse.graphics.api.Bgi.setTextJustify;
import static com.juniverse.graphics.api.Bgi.setViewport;

/**
 * Mode change demonstration: {@code CRTModeDemo}.
 * <p>
 * In DOS, {@code restorecrtmode()} went back to text mode and the program
 * wrote with {@code printf}. Here there is no text mode: the text screen
 * is simulated inside the same window with the 8x8 font, in light
 * gray on black, like the DOS console.
 */
public final class ModeDemo {

    /** Text line height. */
    private static final int TEXT_LINE_HEIGHT = 16;

    /** Frame. */
    private final DemoFrame frame;

    /**
     * Creates a new {@code ModeDemo}.
     *
     * @param frame shared frame of the demonstration
     */
    public ModeDemo(DemoFrame frame) {
        this.frame = frame;
    }

    /** Shows how to switch between text and graphics mode. */
    public void crtModeDemo() {
        frame.mainWindow(Constants.MODE_DEMO_TITLE);
        ViewportDto vp = getViewSettings();
        int mode = getGraphMode();
        setTextJustify(HorizontalAlignment.CENTER, VerticalAlignment.CENTER);
        outTextXY((vp.right() - vp.left()) / 2, (vp.bottom() - vp.top()) / 2, "Now you are in graphics mode...");
        frame.statusLine("Press any key for text mode...");
        getch();

        restoreCrtMode();
        showTextModeScreen("Now you are in text mode.", "", "Press any key to go back to graphics...");
        getch();

        setGraphMode(mode);
        frame.mainWindow(Constants.MODE_DEMO_TITLE);
        setTextJustify(HorizontalAlignment.CENTER, VerticalAlignment.CENTER);
        outTextXY((vp.right() - vp.left()) / 2, (vp.bottom() - vp.top()) / 2, "Back in Graphics Mode...");
        frame.pause();
    }

    /**
     * Simulates the text console: black screen and gray text from the top corner.
     *
     * @param lines lines of text
     */
    private void showTextModeScreen(String... lines) {
        setViewport(0, 0, frame.maxX(), frame.maxY(), true);
        setBkColor(BgiColor.BLACK);
        clearDevice();
        setColor(BgiColor.LIGHT_GRAY);
        frame.changeTextStyle(FontName.DEFAULT, TextDirection.HORIZONTAL, 1);
        setTextJustify(HorizontalAlignment.LEFT, VerticalAlignment.TOP);
        int y = 0;
        for (String line : lines) {
            outTextXY(0, y, line);
            y += TEXT_LINE_HEIGHT;
        }
    }
}
