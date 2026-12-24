package com.juniverse.graphics.api;

import com.juniverse.graphics.drawing.DrawingState;
import com.juniverse.graphics.dto.LineSettingsDto;
import com.juniverse.graphics.dto.TextSettingsDto;
import com.juniverse.graphics.enums.GraphicsDriver;
import com.juniverse.graphics.enums.GraphicsError;
import com.juniverse.graphics.image.ImageIoFileStore;
import com.juniverse.graphics.image.ImageOperations;
import com.juniverse.graphics.platform.sdl.SdlPlatform;
import com.juniverse.graphics.text.FontRoutingRasterizer;
import com.juniverse.graphics.window.GraphicsWindow;
import com.juniverse.graphics.window.WindowManager;

import java.util.Objects;

/**
 * Root of the {@link Bgi} facade: the {@code graphics.h} constants and the
 * window manager that every operation delegates to.
 * <p>
 * Use these members through {@link Bgi}.
 */
public class BgiContext {

    /** For {@code closeGraph(int)}: closes the current window. */
    public static final int CURRENT_WINDOW = -1;
    /** For {@code closeGraph(int)}: closes all windows. */
    public static final int ALL_WINDOWS = -2;
    /** Value of {@code getCurrentWindow()} when there is no current window. */
    public static final int NO_CURRENT_WINDOW = WindowManager.NO_CURRENT_WINDOW;
    /** Value meaning "up to the edge" in the image file functions. */
    public static final int TO_EDGE = ImageOperations.TO_EDGE;
    /** Normal line thickness. */
    public static final int NORM_WIDTH = LineSettingsDto.NORMAL_WIDTH;
    /** Thick line thickness. */
    public static final int THICK_WIDTH = LineSettingsDto.THICK_WIDTH;
    /** User-defined character size. */
    public static final int USER_CHAR_SIZE = TextSettingsDto.USER_CHAR_SIZE;

    /** BGI constant {@code DETECT}. */
    public static final int DETECT = GraphicsDriver.DETECT.code();
    /** BGI constant {@code CGA}. */
    public static final int CGA = GraphicsDriver.CGA.code();
    /** BGI constant {@code MCGA}. */
    public static final int MCGA = GraphicsDriver.MCGA.code();
    /** BGI constant {@code EGA}. */
    public static final int EGA = GraphicsDriver.EGA.code();
    /** BGI constant {@code EGA64}. */
    public static final int EGA64 = GraphicsDriver.EGA64.code();
    /** BGI constant {@code EGAMONO}. */
    public static final int EGAMONO = GraphicsDriver.EGAMONO.code();
    /** BGI constant {@code IBM8514}. */
    public static final int IBM8514 = GraphicsDriver.IBM8514.code();
    /** BGI constant {@code HERCMONO}. */
    public static final int HERCMONO = GraphicsDriver.HERCMONO.code();
    /** BGI constant {@code ATT400}. */
    public static final int ATT400 = GraphicsDriver.ATT400.code();
    /** BGI constant {@code VGA}. */
    public static final int VGA = GraphicsDriver.VGA.code();
    /** BGI constant {@code PC3270}. */
    public static final int PC3270 = GraphicsDriver.PC3270.code();

    /** BGI constant {@code CGAC0}. */
    public static final int CGAC0 = 0;
    /** BGI constant {@code CGAC1}. */
    public static final int CGAC1 = 1;
    /** BGI constant {@code CGAC2}. */
    public static final int CGAC2 = 2;
    /** BGI constant {@code CGAC3}. */
    public static final int CGAC3 = 3;
    /** BGI constant {@code CGAHI}. */
    public static final int CGAHI = 4;
    /** BGI constant {@code MCGAC0}. */
    public static final int MCGAC0 = 0;
    /** BGI constant {@code MCGAC1}. */
    public static final int MCGAC1 = 1;
    /** BGI constant {@code MCGAC2}. */
    public static final int MCGAC2 = 2;
    /** BGI constant {@code MCGAC3}. */
    public static final int MCGAC3 = 3;
    /** BGI constant {@code MCGAMED}. */
    public static final int MCGAMED = 4;
    /** BGI constant {@code MCGAHI}. */
    public static final int MCGAHI = 5;
    /** BGI constant {@code EGALO}. */
    public static final int EGALO = 0;
    /** BGI constant {@code EGAHI}. */
    public static final int EGAHI = 1;
    /** BGI constant {@code EGA64LO}. */
    public static final int EGA64LO = 0;
    /** BGI constant {@code EGA64HI}. */
    public static final int EGA64HI = 1;
    /** BGI constant {@code EGAMONOHI}. */
    public static final int EGAMONOHI = 3;
    /** BGI constant {@code HERCMONOHI}. */
    public static final int HERCMONOHI = 0;
    /** BGI constant {@code ATT400C0}. */
    public static final int ATT400C0 = 0;
    /** BGI constant {@code ATT400C1}. */
    public static final int ATT400C1 = 1;
    /** BGI constant {@code ATT400C2}. */
    public static final int ATT400C2 = 2;
    /** BGI constant {@code ATT400C3}. */
    public static final int ATT400C3 = 3;
    /** BGI constant {@code ATT400MED}. */
    public static final int ATT400MED = 4;
    /** BGI constant {@code ATT400HI}. */
    public static final int ATT400HI = 5;
    /** BGI constant {@code VGALO}. */
    public static final int VGALO = 0;
    /** BGI constant {@code VGAMED}. */
    public static final int VGAMED = 1;
    /** BGI constant {@code VGAHI}. */
    public static final int VGAHI = 2;
    /** BGI constant {@code PC3270HI}. */
    public static final int PC3270HI = 0;
    /** BGI constant {@code IBM8514LO}. */
    public static final int IBM8514LO = 0;
    /** BGI constant {@code IBM8514HI}. */
    public static final int IBM8514HI = 1;

    /** Success code of {@code graphResult()} (grOk). */
    public static final int GR_OK = GraphicsError.OK.code();

    /** Manager. */
    private static WindowManager manager = createDefaultManager();

    /** Only the facade classes extend this one. */
    protected BgiContext() {
    }

    /**
     * Replaces the window manager (for example, to use another platform
     * or for tests). Must be called before opening windows.
     *
     * @param windowManager window manager to use
     */
    public static void configure(WindowManager windowManager) {
        if (manager.hasOpenWindows()) {
            throw new IllegalStateException("Cannot reconfigure while windows are open");
        }
        manager = Objects.requireNonNull(windowManager);
    }

    /**
     * Window manager in use, for those who prefer the object-oriented API.
     *
     * @return the manager
     */
    public static WindowManager windowManager() {
        return manager;
    }

    /**
     * Current window.
     *
     * @return the window
     */
    protected static GraphicsWindow window() {
        return manager.current();
    }

    /**
     * Graphics state of the current window.
     *
     * @return the state
     */
    protected static DrawingState state() {
        return window().drawingState();
    }

    /**
     * Creates the window manager on top of SDL.
     *
     * @return the manager
     */
    private static WindowManager createDefaultManager() {
        return new WindowManager(SdlPlatform::new, FontRoutingRasterizer.standard(), new ImageIoFileStore(),
                () -> System.exit(0), System::nanoTime);
    }
}
