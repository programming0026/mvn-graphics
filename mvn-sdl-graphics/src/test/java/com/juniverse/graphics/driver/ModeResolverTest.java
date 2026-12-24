package com.juniverse.graphics.driver;

import com.juniverse.graphics.dto.FailedModeDto;
import com.juniverse.graphics.dto.GraphicsModeDto;
import com.juniverse.graphics.dto.ModeResolution;
import com.juniverse.graphics.dto.ResolvedModeDto;
import com.juniverse.graphics.enums.GraphicsDriver;
import com.juniverse.graphics.enums.ModeFailureReason;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

/** Tests of {@code ModeResolver}. */
public class ModeResolverTest {

    /** Equivalent to {@code int gd = DETECT, gm = VGA; initgraph(&gd, &gm, "");}. */
    @Test
    public void detectIgnoresModeAndSelectsVgaHigh() {
        ModeResolution result = ModeResolver.resolve(GraphicsDriver.DETECT.code(), GraphicsDriver.VGA.code());

        GraphicsModeDto mode = assertInstanceOf(ResolvedModeDto.class, result).mode();
        assertEquals(GraphicsDriver.VGA, mode.driver());
        assertEquals(2, mode.number());
        assertEquals(640, mode.width());
        assertEquals(480, mode.height());
    }

    /** Verifies that explicit driver uses mode resolution. */
    @Test
    public void explicitDriverUsesModeResolution() {
        ModeResolution result = ModeResolver.resolve(GraphicsDriver.EGA.code(), 1);

        GraphicsModeDto mode = assertInstanceOf(ResolvedModeDto.class, result).mode();
        assertEquals("640 x 350 EGAHI", mode.description());
    }

    /** Verifies that invalid driver or mode fails. */
    @Test
    public void invalidDriverOrModeFails() {
        assertEquals(ModeFailureReason.INVALID_DRIVER,
                assertInstanceOf(FailedModeDto.class, ModeResolver.resolve(99, 0)).reason());
        assertEquals(ModeFailureReason.INVALID_MODE,
                assertInstanceOf(FailedModeDto.class,
                        ModeResolver.resolve(GraphicsDriver.VGA.code(), 7)).reason());
    }

    /** Verifies that mode ranges match borland. */
    @Test
    public void modeRangesMatchBorland() {
        assertArrayEquals(new int[]{0, 2},
                new int[]{GraphicsDriver.VGA.lowestModeNumber(), GraphicsDriver.VGA.highestModeNumber()});
        assertArrayEquals(new int[]{3, 3},
                new int[]{GraphicsDriver.EGAMONO.lowestModeNumber(), GraphicsDriver.EGAMONO.highestModeNumber()});
        assertEquals("EGAVGA", GraphicsDriver.VGA.fileName());
    }
}
