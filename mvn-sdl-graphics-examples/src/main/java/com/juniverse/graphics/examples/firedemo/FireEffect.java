package com.juniverse.graphics.examples.firedemo;

import com.juniverse.graphics.enums.RasterOperation;
import com.juniverse.graphics.enums.ScalingMode;
import com.juniverse.graphics.image.BgiImage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Arrays;
import java.util.Random;

import static com.juniverse.graphics.api.Bgi.DETECT;
import static com.juniverse.graphics.api.Bgi.GR_OK;
import static com.juniverse.graphics.api.Bgi.closeGraph;
import static com.juniverse.graphics.api.Bgi.delay;
import static com.juniverse.graphics.api.Bgi.getMaxX;
import static com.juniverse.graphics.api.Bgi.getMaxY;
import static com.juniverse.graphics.api.Bgi.getch;
import static com.juniverse.graphics.api.Bgi.graphResult;
import static com.juniverse.graphics.api.Bgi.initGraph;
import static com.juniverse.graphics.api.Bgi.kbhit;
import static com.juniverse.graphics.api.Bgi.putImage;
import static com.juniverse.graphics.api.Bgi.setWindowScaling;
import static com.juniverse.graphics.api.Bgi.setWindowTitle;

/**
 * Fire simulation.
 * <p>
 * Here:
 * <ul>
 *     <li>the video memory is the "heat" array of {@link FireSimulation};</li>
 *     <li>the 256-color VGA palette is {@link #buildPalette()}, in RGB;</li>
 *     <li>each frame is converted into a {@link BgiImage} and drawn with
 *     {@code putImage}.</li>
 * </ul>
 * <p>
 */
public final class FireEffect {

    /** Logger of this class. */
    private static final Logger LOG = LoggerFactory.getLogger(FireEffect.class);

    /** Frame delay milliseconds. */
    private static final int FRAME_DELAY_MILLIS = 20;

    /** Utility class: it is not instantiated. */
    private FireEffect() {
    }

    /**
     * Entry point of the program.
     *
     * @param args the args
     */
    public static void main(String[] args) {
        initGraph(DETECT, 0, "");
        if (graphResult() != GR_OK) {
            LOG.error("Graphics initialization failed: no graphics card detected");
            return;
        }
        try {
            setWindowTitle("SDL Graphics - Fire effect");
            setWindowScaling(ScalingMode.KEEP_ASPECT);

            int[] palette = buildPalette();
            FireSimulation fire = new FireSimulation(new Random());
            while (!kbhit()) {
                fire.step();
                BgiImage frame = fire.render(palette).scaledTo(getMaxX() + 1, getMaxY() + 1);
                putImage(0, 0, frame, RasterOperation.COPY);
                delay(FRAME_DELAY_MILLIS);
            }
            getch();
        } finally {
            closeGraph();
        }
    }

    /**
     * Builds the 256-color palette of the original: black → red →
     * yellow → white. VGA palette values have 6 bits (0..63)
     * and are converted to 8 bits. The entries the original did not program
     * (129..255) are left white.
     *
     * @return the 256 ARGB colors
     */
    private static int[] buildPalette() {
        int[] palette = new int[256];
        Arrays.fill(palette, vgaColor(63, 63, 63));
        palette[0] = vgaColor(0, 0, 0);
        for (int x = 1; x <= 32; x++) {
            palette[x] = vgaColor(x * 2 - 1, 0, 0);
            palette[x + 32] = vgaColor(63, x * 2 - 1, 0);
            palette[x + 64] = vgaColor(63, 63, x * 2 - 1);
            palette[x + 96] = vgaColor(63, 63, 63);
        }
        return palette;
    }

    /**
     * Converts a VGA color of 6 bits per channel to an opaque ARGB pixel.
     *
     * @param red red component
     * @param green green component
     * @param blue blue component
     * @return the opaque ARGB pixel
     */
    private static int vgaColor(int red, int green, int blue) {
        return 0xFF000000 | (red * 255 / 63) << 16 | (green * 255 / 63) << 8 | (blue * 255 / 63);
    }

}
