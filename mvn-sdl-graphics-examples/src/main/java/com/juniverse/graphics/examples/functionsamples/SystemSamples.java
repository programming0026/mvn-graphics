package com.juniverse.graphics.examples.functionsamples;

import com.juniverse.graphics.dto.GraphicsModeDto;
import com.juniverse.graphics.enums.LineStyle;
import com.juniverse.graphics.examples.util.Constants;
import com.juniverse.graphics.examples.util.FunctionNames;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

import static com.juniverse.graphics.api.Bgi.DETECT;
import static com.juniverse.graphics.api.Bgi.GR_OK;
import static com.juniverse.graphics.api.Bgi.clearDevice;
import static com.juniverse.graphics.api.Bgi.closeGraph;
import static com.juniverse.graphics.api.Bgi.detectGraph;
import static com.juniverse.graphics.api.Bgi.getDriverName;
import static com.juniverse.graphics.api.Bgi.getGraphMode;
import static com.juniverse.graphics.api.Bgi.getMaxMode;
import static com.juniverse.graphics.api.Bgi.getMaxX;
import static com.juniverse.graphics.api.Bgi.getMaxY;
import static com.juniverse.graphics.api.Bgi.getModeName;
import static com.juniverse.graphics.api.Bgi.getModeRange;
import static com.juniverse.graphics.api.Bgi.graphDefaults;
import static com.juniverse.graphics.api.Bgi.graphErrorMsg;
import static com.juniverse.graphics.api.Bgi.graphResult;
import static com.juniverse.graphics.api.Bgi.initGraph;
import static com.juniverse.graphics.api.Bgi.line;
import static com.juniverse.graphics.api.Bgi.outTextXY;
import static com.juniverse.graphics.api.Bgi.restoreCrtMode;
import static com.juniverse.graphics.api.Bgi.setColor;
import static com.juniverse.graphics.api.Bgi.setGraphBufSize;
import static com.juniverse.graphics.api.Bgi.setGraphMode;
import static com.juniverse.graphics.api.Bgi.setLineStyle;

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

    /** Logger of this class. */
    private static final Logger LOG = LoggerFactory.getLogger(SystemSamples.class);

    /** A driver number that does not exist, to force an error. */
    private static final int NONSENSE_DRIVER = -50;
    /** Internal graphics buffer size requested by the {@code setgraphbufsize} sample. */
    private static final int BUFFER_SIZE = 1000;

    /** Card names. */
    private static final List<String> CARD_NAMES = List.of("requests detection", "a CGA", "an MCGA", "an EGA",
            "a 64K EGA", "a monochrome EGA", "an IBM 8514", "a Hercules monochrome", "an AT&T 6300 PC",
            "a VGA", "an IBM 3270 PC");

    /** Shows how to use {@code initgraph}. */
    public void initGraphSample() {
        SampleRunner.run(FunctionNames.INITGRAPH, s -> {
            line(0, 0, s.maxX(), s.maxY());
            s.waitKey();
        });
    }

    /** Shows how to use {@code closegraph}. */
    public void closeGraphSample() {
        SampleRunner.run(FunctionNames.CLOSEGRAPH, s -> {
            s.centerText();
            outTextXY(s.midX(), s.midY(), "Press a key to close the graphics system:");
            s.waitKey();
            closeGraph();
            TextConsole console = TextConsole.open(FunctionNames.CLOSEGRAPH);
            console.print("We're now back in text mode.\n");
            console.print(Constants.PRESS_KEY_TO_HALT);
            console.waitKey();
        });
    }

    /** The original runs before {@code initgraph}: it only uses the text screen. */
    public void detectGraphSample() {
        SampleRunner.runConsole(FunctionNames.DETECTGRAPH, console -> {
            GraphicsModeDto mode = detectGraph();
            console.clear();
            console.print("You have '%s' video display card.\n", CARD_NAMES.get(mode.driver().code()));
            console.print(Constants.PRESS_KEY_TO_HALT);
            console.waitKey();
        });
    }

    /** Shows how to use {@code getdrivername}. */
    public void getDriverNameSample() {
        SampleRunner.run(FunctionNames.GETDRIVERNAME, s -> {
            setColor(s.maxColor());
            s.centerText();
            outTextXY(s.midX(), s.midY(), getDriverName());
            s.waitKey();
        });
    }

    /** Shows how to use {@code getgraphmode}. */
    public void getGraphModeSample() {
        SampleRunner.run(FunctionNames.GETGRAPHMODE, SystemSamples::showMode);
    }

    /** Shows how to use {@code getmodename}. */
    public void getModeNameSample() {
        SampleRunner.run(FunctionNames.GETMODENAME, SystemSamples::showMode);
    }

    /**
     * Shows the mode.
     *
     * @param s screen of the sample
     */
    private static void showMode(SampleScreen s) {
        int mode = getGraphMode();
        s.centerText();
        s.print(s.midX(), s.midY(), "%d is the current mode number.", mode);
        s.print(s.midX(), s.midY() + 2 * s.lineHeight(), "%s is the current graphics mode.", getModeName(mode));
        s.waitKey();
    }

    /** Shows how to use {@code getmaxmode}. */
    public void getMaxModeSample() {
        SampleRunner.run(FunctionNames.GETMAXMODE, s -> {
            s.centerText();
            s.print(s.midX(), s.midY(), "This driver supports modes 0..%d", getMaxMode());
            s.waitKey();
        });
    }

    /** Shows how to use {@code getmoderange}. */
    public void getModeRangeSample() {
        SampleRunner.run(FunctionNames.GETMODERANGE, s -> {
            int[] range = getModeRange(detectGraph().driver().code());
            s.centerText();
            s.print(s.midX(), s.midY(), "This driver supports modes %d..%d", range[0], range[1]);
            s.waitKey();
        });
    }

    /** Shows how to use {@code getmaxx}. */
    public void getMaxXSample() {
        SampleRunner.run(FunctionNames.GETMAXX, SystemSamples::showRanges);
    }

    /** Shows how to use {@code getmaxy}. */
    public void getMaxYSample() {
        SampleRunner.run(FunctionNames.GETMAXY, SystemSamples::showRanges);
    }

    /**
     * Shows the ranges.
     *
     * @param s screen of the sample
     */
    private static void showRanges(SampleScreen s) {
        s.centerText();
        s.print(s.midX(), s.midY(), "X values range from 0..%d", getMaxX());
        s.print(s.midX(), s.midY() + s.lineHeight(), "Y values range from 0..%d", getMaxY());
        s.waitKey();
    }

    /** Shows how to use {@code graphresult}. */
    public void graphResultSample() {
        SampleRunner.runRaw(FunctionNames.GRAPHRESULT, () -> {
            initGraph(DETECT, 0, "");
            int errorCode = graphResult();
            if (errorCode != GR_OK) {
                haltWithError(errorCode);
                return;
            }
            SampleScreen s = SampleScreen.attach(FunctionNames.GRAPHRESULT);
            line(0, 0, s.maxX(), s.maxY());
            s.waitKey();
        });
    }

    /** Forces an error with a driver that does not exist, as the original does. */
    public void graphErrorMsgSample() {
        SampleRunner.runRaw(FunctionNames.GRAPHERRORMSG, () -> {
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
            SampleScreen s = SampleScreen.attach(FunctionNames.GRAPHERRORMSG);
            line(0, 0, s.maxX(), s.maxY());
            s.waitKey();
        });
    }

    /**
     * What the originals do on an initialization error: print the message in text mode and
     * {@code exit(1)} (here, the sample ends).
     *
     * @param errorCode BGI error code
     */
    private static void haltWithError(int errorCode) {
        TextConsole console = TextConsole.open("graphics error");
        console.print("Graphics error: %s\n", graphErrorMsg(errorCode));
        console.print(Constants.PRESS_KEY_TO_HALT);
        console.waitKey();
    }

    /** Shows how to use {@code graphdefaults}. */
    public void graphDefaultsSample() {
        SampleRunner.run(FunctionNames.GRAPHDEFAULTS, s -> {
            setLineStyle(LineStyle.DOTTED, 0, 3);
            line(0, 0, s.maxX(), s.maxY());
            outTextXY(s.maxX() / 2, s.maxY() / 3, "Before default values are restored.");
            s.waitKey();
            graphDefaults();
            clearDevice();
            line(0, 0, s.maxX(), s.maxY());
            outTextXY(s.maxX() / 2, s.maxY() / 3, "After restoring default values.");
            s.waitKey();
        });
    }

    /** Shows how to use {@code restorecrtmode}. */
    public void restoreCrtModeSample() {
        SampleRunner.run(FunctionNames.RESTORECRTMODE, SystemSamples::leaveAndReturn);
    }

    /** Shows how to use {@code setgraphmode}. */
    public void setGraphModeSample() {
        SampleRunner.run(FunctionNames.SETGRAPHMODE, SystemSamples::leaveAndReturn);
    }

    /**
     * Leaves graphics for the text screen and goes back with {@code setgraphmode}.
     *
     * @param s screen of the sample
     */
    private static void leaveAndReturn(SampleScreen s) {
        s.centerText();
        outTextXY(s.midX(), s.midY(), "Press any key to exit graphics:");
        s.waitKey();
        restoreCrtMode();
        TextConsole console = TextConsole.attach();
        console.print("We're now in text mode.\n");
        console.print("Press any key to return to graphics mode:");
        console.waitKey();
        setGraphMode(getGraphMode());
        s.centerText();
        outTextXY(s.midX(), s.midY(), "We're back in graphics mode.");
        outTextXY(s.midX(), s.midY() + s.lineHeight(), Constants.PRESS_KEY_TO_HALT);
        s.waitKey();
    }

    /** The original calls {@code setgraphbufsize} before {@code initgraph}. */
    public void setGraphBufSizeSample() {
        int oldSize = setGraphBufSize(BUFFER_SIZE);
        SampleRunner.run(FunctionNames.SETGRAPHBUFSIZE, s -> {
            s.centerText();
            s.print(s.midX(), s.midY(), "Graphics buffer size: %d", BUFFER_SIZE);
            s.print(s.midX(), s.midY() + s.lineHeight(), "Old graphics buffer size: %d", oldSize);
            s.waitKey();
        });
    }
}
