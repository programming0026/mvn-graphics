package com.juniverse.graphics.examples.firedemo;

import com.juniverse.graphics.image.BgiImage;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Tests of {@code FireSimulation}. */
public class FireSimulationTest {

    /** Black. */
    private static final int BLACK = 0xFF000000;

    /** Verifies that fire rises from bottom and top rows stay black. */
    @Test
    public void fireRisesFromBottomAndTopRowsStayBlack() {
        FireSimulation fire = new FireSimulation(new Random(42));
        for (int frame = 0; frame < 100; frame++) {
            fire.step();
        }
        int[] palette = new int[256];
        Arrays.fill(palette, 0xFFFFFFFF);
        palette[0] = BLACK;
        BgiImage image = fire.render(palette);

        assertEquals(FireSimulation.WIDTH, image.width());
        assertEquals(FireSimulation.HEIGHT, image.height());
        for (int x = 0; x < image.width(); x++) {
            assertEquals(BLACK, image.pixel(x, 0));
        }
        boolean burning = false;
        for (int x = 0; x < image.width(); x++) {
            burning |= image.pixel(x, image.height() - 1) != BLACK;
        }
        assertTrue(burning);
    }
}
