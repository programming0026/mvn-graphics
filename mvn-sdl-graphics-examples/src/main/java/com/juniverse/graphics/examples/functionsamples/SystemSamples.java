package com.juniverse.graphics.examples.functionsamples;

import com.juniverse.graphics.dto.GraphicsMode;
import com.juniverse.graphics.style.LineStyle;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

import static com.juniverse.graphics.api.Bgi.*;

/**
 * Ports of the SDL_bgi test programs about the graphics system: {@code initgraph},
 * {@code closegraph}, {@code detectgraph}, {@code getdrivername}, {@code getgraphmode},
 * {@code getmodename}, {@code getmaxmode}, {@code getmoderange}, {@code getmaxx},
 * {@code getmaxy}, {@code graphresult}, {@code grapherrormsg}, {@code graphdefaults},
 * {@code restorecrtmode}, {@code setgraphmode} and {@code setgraphbufsize}.
 * <p>
 * What the originals write with {@code printf} outside the graphics screen is shown by
 * {@link TextConsole}, which emulates the DOS text mode.
 */
public final class SystemSamples {

    private static final Logger LOG = LoggerFactory.getLogger(SystemSamples.class);

    /** A driver number that does not exist, to force an error. */
    private static final int NONSENSE_DRIVER = -50;
    /** Internal graphics buffer size requested by the {@code setgraphbufsize} sample. */
    private static final int BUFFER_SIZE = 1000;

    private static final List<String> CARD_NAMES = List.of("requests detection", "a CGA", "an MCGA", "an EGA",
            "a 64K EGA", "a monochrome EGA", "an IBM 8514", "a Hercules monochrome", "an AT&T 6300 PC",
            "a VGA", "an IBM 3270 PC");

    public void initGraphSample() {
        SampleRunner.run("initgraph", s -> {
            line(0, 0, s.maxX(), s.maxY());
            s.waitKey();
        });
    }

    public void closeGraphSample() {
        SampleRunner.run("closegraph", s -> {
            s.centerText();
            outTextXY(s.midX(), s.midY(), "Press a key to close the graphics system:");
            s.waitKey();
            closeGraph();
            TextConsole console = TextConsole.open("closegraph");
            console.print("We're now back in text mode.\n");
            console.print("Press any key to halt:");
            console.waitKey();
        });
    }

    /** The original runs before {@code initgraph}: it only uses the text screen. */
    public void detectGraphSample() {
        SampleRunner.runConsole("detectgraph", console -> {
            GraphicsMode mode = detectGraph();
            console.clear();
            console.print("You have '%s' video display card.\n", CARD_NAMES.get(mode.driver().code()));
            console.print("Press any key to halt:");
            console.waitKey();
        });
    }

    public void getDriverNameSample() {
        SampleRunner.run("getdrivername", s -> {
            setColor(s.maxColor());
            s.centerText();
            outTextXY(s.midX(), s.midY(), getDriverName());
            s.waitKey();
        });
    }

    public void getGraphModeSample() {
        SampleRunner.run("getgraphmode", SystemSamples::showMode);
    }

    public void getModeNameSample() {
        SampleRunner.run("getmodename", SystemSamples::showMode);
    }

    private static void showMode(SampleScreen s) {
        int mode = getGraphMode();
        s.centerText();
        s.print(s.midX(), s.midY(), "%d is the current mode number.", mode);
        s.print(s.midX(), s.midY() + 2 * s.lineHeight(), "%s is the current graphics mode.", getModeName(mode));
        s.waitKey();
    }

    public void getMaxModeSample() {
        SampleRunner.run("getmaxmode", s -> {
            s.centerText();
            s.print(s.midX(), s.midY(), "This driver supports modes 0..%d", getMaxMode());
            s.waitKey();
        });
    }

    public void getModeRangeSample() {
        SampleRunner.run("getmoderange", s -> {
            int[] range = getModeRange(detectGraph().driver().code());
            s.centerText();
            s.print(s.midX(), s.midY(), "This driver supports modes %d..%d", range[0], range[1]);
            s.waitKey();
        });
    }

    public void getMaxXSample() {
        SampleRunner.run("getmaxx", SystemSamples::showRanges);
    }

    public void getMaxYSample() {
        SampleRunner.run("getmaxy", SystemSamples::showRanges);
    }

    private static void showRanges(SampleScreen s) {
        s.centerText();
        s.print(s.midX(), s.midY(), "X values range from 0..%d", getMaxX());
        s.print(s.midX(), s.midY() + s.lineHeight(), "Y values range from 0..%d", getMaxY());
        s.waitKey();
    }

    public void graphResultSample() {
        SampleRunner.runRaw("graphresult", () -> {
            initGraph(DETECT, 0, "");
            int errorCode = graphResult();   // read the result of the initialization
            if (errorCode != GR_OK) {
                haltWithError(errorCode);
                return;
            }
            SampleScreen s = SampleScreen.attach("graphresult");
            line(0, 0, s.maxX(), s.maxY());
            s.waitKey();
        });
    }

    /** Forces an error with a driver that does not exist, as the original does. */
    public void graphErrorMsgSample() {
        SampleRunner.runRaw("grapherrormsg", () -> {
            initGraph(NONSENSE_DRIVER, 0, "");
            int errorCode = graphResult();
            if (errorCode != GR_OK) {
                LOG.atInfo()
                        .setMessage("initgraph with driver {} failed with code {}")
                        .addArgument(NONSENSE_DRIVER)
                        .addArgument(errorCode)
                        .log();
                haltWithError(errorCode);
                return;
            }
            SampleScreen s = SampleScreen.attach("grapherrormsg");
            line(0, 0, s.maxX(), s.maxY());
            s.waitKey();
        });
    }

    /**
     * What the originals do on an initialization error: print the message in text mode and
     * {@code exit(1)} (here, the sample ends).
     */
    private static void haltWithError(int errorCode) {
        TextConsole console = TextConsole.open("graphics error");
        console.print("Graphics error: %s\n", graphErrorMsg(errorCode));
        console.print("Press any key to halt:");
        console.waitKey();
    }

    public void graphDefaultsSample() {
        SampleRunner.run("graphdefaults", s -> {
            setLineStyle(LineStyle.DOTTED, 0, 3);
            line(0, 0, s.maxX(), s.maxY());
            outTextXY(s.maxX() / 2, s.maxY() / 3, "Before default values are restored.");
            s.waitKey();
            graphDefaults();   // restore the default values for everything
            clearDevice();
            line(0, 0, s.maxX(), s.maxY());
            outTextXY(s.maxX() / 2, s.maxY() / 3, "After restoring default values.");
            s.waitKey();
        });
    }

    public void restoreCrtModeSample() {
        SampleRunner.run("restorecrtmode", SystemSamples::leaveAndReturn);
    }

    public void setGraphModeSample() {
        SampleRunner.run("setgraphmode", SystemSamples::leaveAndReturn);
    }

    /** Leaves graphics for the text screen and goes back with {@code setgraphmode}. */
    private static void leaveAndReturn(SampleScreen s) {
        s.centerText();
        outTextXY(s.midX(), s.midY(), "Press any key to exit graphics:");
        s.waitKey();
        restoreCrtMode();   // restore the system to text mode
        TextConsole console = TextConsole.attach();
        console.print("We're now in text mode.\n");
        console.print("Press any key to return to graphics mode:");
        console.waitKey();
        setGraphMode(getGraphMode());   // return to graphics mode
        s.centerText();
        outTextXY(s.midX(), s.midY(), "We're back in graphics mode.");
        outTextXY(s.midX(), s.midY() + s.lineHeight(), "Press any key to halt:");
        s.waitKey();
    }

    /** The original calls {@code setgraphbufsize} before {@code initgraph}. */
    public void setGraphBufSizeSample() {
        int oldSize = setGraphBufSize(BUFFER_SIZE);
        SampleRunner.run("setgraphbufsize", s -> {
            s.centerText();
            s.print(s.midX(), s.midY(), "Graphics buffer size: %d", BUFFER_SIZE);
            s.print(s.midX(), s.midY() + s.lineHeight(), "Old graphics buffer size: %d", oldSize);
            s.waitKey();
        });
    }
}
