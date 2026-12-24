package com.juniverse.graphics.driver;

import com.juniverse.graphics.dto.FailedModeDto;
import com.juniverse.graphics.dto.GraphicsModeDto;
import com.juniverse.graphics.dto.ModeResolution;
import com.juniverse.graphics.dto.ResolvedModeDto;
import com.juniverse.graphics.enums.GraphicsDriver;
import com.juniverse.graphics.enums.ModeFailureReason;

/**
 * Translates the parameters of {@code initgraph(&gd, &gm, path)} to a specific
 * graphics mode, applying the same rules as Borland BGI.
 */
public final class ModeResolver {

    /** Mode returned by autodetection: VGA in VGAHI (640x480). */
    public static final GraphicsModeDto DETECTED = GraphicsDriver.VGA.highestMode().orElseThrow();

    /** Utility class: it is not instantiated. */
    private ModeResolver() {
    }

    /**
     * Resolves the requested mode.
     * <ul>
     *     <li>With {@code DETECT} the mode is ignored and VGAHI is chosen, just as in
     *     BGI (that is why {@code gd = DETECT, gm = VGA} works).</li>
     *     <li>An unknown driver produces {@link ModeFailureReason#INVALID_DRIVER}.</li>
     *     <li>A mode the driver does not have produces {@link ModeFailureReason#INVALID_MODE}.</li>
     * </ul>
     *
     * @param driverCode code of the driver
     * @param modeNumber number of the mode
     * @return the resolved mode, or the reason of the failure
     */
    public static ModeResolution resolve(int driverCode, int modeNumber) {
        if (driverCode == GraphicsDriver.DETECT.code()) {
            return new ResolvedModeDto(DETECTED);
        }
        return GraphicsDriver.fromCode(driverCode)
                .<ModeResolution>map(driver -> driver.mode(modeNumber)
                        .<ModeResolution>map(ResolvedModeDto::new)
                        .orElse(new FailedModeDto(ModeFailureReason.INVALID_MODE)))
                .orElse(new FailedModeDto(ModeFailureReason.INVALID_DRIVER));
    }
}
