package com.juniverse.graphics.enums;

import com.juniverse.graphics.dto.GraphicsModeDto;
import com.juniverse.graphics.util.Constants;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * BGI graphics drivers ({@code graphics_drivers}) with their modes.
 * <p>
 * There is no real CGA/EGA/VGA hardware: each driver only defines the
 * resolutions of its modes, which determine the size of the window that
 * {@code initGraph} opens.
 */
public enum GraphicsDriver {
    /** Autodetection: always selects VGA in its highest mode (VGAHI). */
    DETECT(0, "DETECT"),
    /** CGA driver. */
    CGA(1, "CGA"),
    /** MCGA driver. */
    MCGA(2, "CGA"),
    /** EGA driver. */
    EGA(3, Constants.EGAVGA_DRIVER_FILE),
    /** EGA64 driver. */
    EGA64(4, Constants.EGAVGA_DRIVER_FILE),
    /** EGAMONO driver. */
    EGAMONO(5, Constants.EGAVGA_DRIVER_FILE),
    /** IBM8514 driver. */
    IBM8514(6, "IBM8514"),
    /** HERCMONO driver. */
    HERCMONO(7, "HERC"),
    /** ATT400 driver. */
    ATT400(8, "ATT"),
    /** VGA driver. */
    VGA(9, Constants.EGAVGA_DRIVER_FILE),
    /** PC3270 driver. */
    PC3270(10, "PC3270");

    /** Code. */
    private final int code;
    /** File name. */
    private final String fileName;
    /** Modes. */
    private List<GraphicsModeDto> modes = List.of();

    static {
        CGA.define(0, "CGAC0", 320, 200).define(1, "CGAC1", 320, 200).define(2, "CGAC2", 320, 200)
                .define(3, "CGAC3", 320, 200).define(4, "CGAHI", 640, 200);
        MCGA.define(0, "MCGAC0", 320, 200).define(1, "MCGAC1", 320, 200).define(2, "MCGAC2", 320, 200)
                .define(3, "MCGAC3", 320, 200).define(4, "MCGAMED", 640, 200).define(5, "MCGAHI", 640, 480);
        EGA.define(0, "EGALO", 640, 200).define(1, "EGAHI", 640, 350);
        EGA64.define(0, "EGA64LO", 640, 200).define(1, "EGA64HI", 640, 350);
        EGAMONO.define(3, "EGAMONOHI", 640, 350);
        IBM8514.define(0, "IBM8514LO", 640, 480).define(1, "IBM8514HI", 1024, 768);
        HERCMONO.define(0, "HERCMONOHI", 720, 348);
        ATT400.define(0, "ATT400C0", 320, 200).define(1, "ATT400C1", 320, 200).define(2, "ATT400C2", 320, 200)
                .define(3, "ATT400C3", 320, 200).define(4, "ATT400MED", 640, 200).define(5, "ATT400HI", 640, 400);
        VGA.define(0, "VGALO", 640, 200).define(1, "VGAMED", 640, 350).define(2, "VGAHI", 640, 480);
        PC3270.define(0, "PC3270HI", 720, 350);
    }

    /**
     * Creates a new {@code GraphicsDriver}.
     *
     * @param code numeric code
     * @param fileName name of the file
     */
    GraphicsDriver(int code, String fileName) {
        this.code = code;
        this.fileName = fileName;
    }

    /**
     * Adds a mode to the driver.
     *
     * @param number mode number
     * @param label text of the label
     * @param width width in pixels
     * @param height height in pixels
     * @return this driver
     */
    private GraphicsDriver define(int number, String label, int width, int height) {
        List<GraphicsModeDto> extended = new ArrayList<>(modes);
        extended.add(new GraphicsModeDto(this, number, label, width, height));
        modes = Collections.unmodifiableList(extended);
        return this;
    }

    /**
     * BGI numeric code of the driver.
     *
     * @return the code
     */
    public int code() {
        return code;
    }

    /**
     * Name of the Borland driver file (equivalent to {@code getdrivername}).
     *
     * @return the file name
     */
    public String fileName() {
        return fileName;
    }

    /**
     * Modes of the driver, sorted by number.
     *
     * @return the modes
     */
    public List<GraphicsModeDto> modes() {
        return modes;
    }

    /**
     * Mode with the given number, if it exists.
     *
     * @param number mode number
     * @return the mode, or empty
     */
    public Optional<GraphicsModeDto> mode(int number) {
        return modes.stream().filter(mode -> mode.number() == number).findFirst();
    }

    /**
     * Highest-resolution mode (the one chosen by autodetection).
     *
     * @return the mode, or empty
     */
    public Optional<GraphicsModeDto> highestMode() {
        return modes.isEmpty() ? Optional.empty() : Optional.of(modes.get(modes.size() - 1));
    }

    /**
     * Lowest mode number (equivalent to the {@code lomode} of {@code getmoderange}).
     *
     * @return the number
     */
    public int lowestModeNumber() {
        return modes.isEmpty() ? -1 : modes.get(0).number();
    }

    /**
     * Highest mode number (equivalent to the {@code himode} of {@code getmoderange}).
     *
     * @return the number
     */
    public int highestModeNumber() {
        return modes.isEmpty() ? -1 : modes.get(modes.size() - 1).number();
    }

    /**
     * Driver that corresponds to a BGI numeric code.
     *
     * @param code numeric code
     * @return the value
     */
    public static Optional<GraphicsDriver> fromCode(int code) {
        for (GraphicsDriver driver : values()) {
            if (driver.code == code) {
                return Optional.of(driver);
            }
        }
        return Optional.empty();
    }
}
