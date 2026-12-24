package com.juniverse.graphics.examples.columns;

import com.juniverse.graphics.enums.ScalingMode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Random;

import static com.juniverse.graphics.api.Bgi.DETECT;
import static com.juniverse.graphics.api.Bgi.GR_OK;
import static com.juniverse.graphics.api.Bgi.VGA;
import static com.juniverse.graphics.api.Bgi.closeGraph;
import static com.juniverse.graphics.api.Bgi.graphErrorMsg;
import static com.juniverse.graphics.api.Bgi.graphResult;
import static com.juniverse.graphics.api.Bgi.initGraph;
import static com.juniverse.graphics.api.Bgi.setWindowScaling;
import static com.juniverse.graphics.api.Bgi.setWindowTitle;

/**
 * Columns, a falling-jewels puzzle: ports {@code COLUMS.CPP}.
 * <p>
 * Pieces of three jewels fall; lining up three or more equal ones
 * horizontally or vertically removes them, and the ones above fall and can chain more runs.
 * <p>
 * How the original is mapped:
 * <ul>
 *     <li>the {@code tablero} matrix and its rules are {@link ColumnsBoard};</li>
 *     <li>score, level and speed are {@link GameSession};</li>
 *     <li>the {@code opc.dat} and {@code top.dat} files are a {@link ColumnsStore};</li>
 *     <li>the screens are {@link IntroScreen}, {@link MainMenu}, {@link OptionsDialog},
 *     {@link NameDialog} and {@link GameScreen}.</li>
 * </ul>
 * The PC speaker {@code sound()} calls of the original are left out: the library has no sound.
 */
public final class Columns {

    /** Logger of this class. */
    private static final Logger LOG = LoggerFactory.getLogger(Columns.class);

    /** Utility class: it is not instantiated. */
    private Columns() {
    }

    /**
     * Entry point of the program.
     *
     * @param args the args
     */
    public static void main(String[] args) {
        run(FileColumnsStore.inUserHome(), new Random());
    }

    /**
     * Runs the whole program.
     *
     * @param store  where the options and the top ten are kept
     * @param random source of the jewels
     */
    public static void run(ColumnsStore store, Random random) {
        initGraph(DETECT, VGA, "");
        int errorCode = graphResult();
        if (errorCode != GR_OK) {
            LOG.atError()
                    .setMessage("Graphics initialization failed: {}")
                    .addArgument(() -> graphErrorMsg(errorCode))
                    .log();
            return;
        }
        try {
            setWindowTitle("SDL Graphics - Columns");
            setWindowScaling(ScalingMode.KEEP_ASPECT);
            new IntroScreen().play();
            new MainMenu(store, random).run();
        } finally {
            closeGraph();
        }
    }
}
