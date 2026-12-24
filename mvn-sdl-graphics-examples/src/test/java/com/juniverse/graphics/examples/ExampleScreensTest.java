package com.juniverse.graphics.examples;

import com.juniverse.graphics.api.Bgi;
import com.juniverse.graphics.dto.ExtendedKeyPressedDto;
import com.juniverse.graphics.dto.KeyTypedDto;
import com.juniverse.graphics.enums.ExtendedKey;
import com.juniverse.graphics.examples.bgidemo.DemoGraphics;
import com.juniverse.graphics.examples.columns.NameDialog;
import com.juniverse.graphics.examples.columns.OptionsDialog;
import com.juniverse.graphics.examples.dto.GameOptionsDto;
import com.juniverse.graphics.examples.firedemo.FireEffect;
import com.juniverse.graphics.examples.mathdemo.FourierSeries;
import com.juniverse.graphics.examples.mathdemo.SevenSegmentDisplay;
import com.juniverse.graphics.image.ImageIoFileStore;
import com.juniverse.graphics.testing.FakePlatform;
import com.juniverse.graphics.text.FontRoutingRasterizer;
import com.juniverse.graphics.window.WindowManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

/** Runs the screens of the examples on an in-memory platform, driving them with the keyboard. */
@Timeout(60)
public class ExampleScreensTest {

    /** Key code of Escape. */
    private static final int ESC = 27;
    /** Key code of Enter. */
    private static final int ENTER = 13;
    /** Key code of Backspace. */
    private static final int BACKSPACE = 8;
    /** Keys enough to go through every screen of an example. */
    private static final int MANY_KEYS = 30;

    /** Platform that receives the windows. */
    private FakePlatform platform;

    /** Installs a fresh in-memory platform. */
    @BeforeEach
    public void setUp() {
        platform = new FakePlatform();
        Bgi.configure(new WindowManager(() -> platform, FontRoutingRasterizer.standard(), new ImageIoFileStore(),
                () -> { }, System::nanoTime));
    }

    /** Closes any window a failed test left open. */
    @AfterEach
    public void tearDown() {
        Bgi.closeGraph();
    }

    /** The graphics demonstration goes through its screens and ends with ESC. */
    @Test
    public void demoGraphicsEndsWithEscape() {
        typeRepeated(1, ' ', MANY_KEYS);
        type(1, ESC);

        DemoGraphics.main(new String[0]);

        assertFalse(Bgi.windowManager().hasOpenWindows());
    }

    /** The fire effect stops when a key is pressed. */
    @Test
    public void fireEffectEndsWithAKey() {
        typeRepeated(1, ' ', MANY_KEYS);
        type(1, ESC);

        FireEffect.main(new String[0]);

        assertFalse(Bgi.windowManager().hasOpenWindows());
    }

    /** The seven segment display stops with ESC. */
    @Test
    public void sevenSegmentDisplayEndsWithEscape() {
        typeRepeated(1, ' ', MANY_KEYS);
        type(1, ESC);

        SevenSegmentDisplay.main(new String[0]);

        assertFalse(Bgi.windowManager().hasOpenWindows());
    }

    /** The series is drawn after editing the number of terms, and a wrong number ends the program. */
    @Test
    public void fourierSeriesAcceptsEditedNumbers() {
        type(1, '9', BACKSPACE, '3');
        press(1, ExtendedKey.UP);
        type(1, ENTER, ' ', 'x', ENTER, ' ');

        FourierSeries.main(new String[0]);

        assertFalse(Bgi.windowManager().hasOpenWindows());
    }

    /** ESC on the pause screen ends the Fourier series. */
    @Test
    public void fourierSeriesEndsWithEscape() {
        type(1, '1', ENTER, ESC);

        FourierSeries.main(new String[0]);

        assertFalse(Bgi.windowManager().hasOpenWindows());
    }

    /** Arrows change the options and wrap around at both ends. */
    @Test
    public void optionsDialogChangesLevelAndSpeed() {
        Bgi.initGraph(Bgi.DETECT, Bgi.VGA, "");
        press(1, ExtendedKey.DOWN, ExtendedKey.RIGHT, ExtendedKey.UP, ExtendedKey.LEFT, ExtendedKey.LEFT,
                ExtendedKey.RIGHT);
        type(1, ENTER);

        GameOptionsDto options = new OptionsDialog().show(new GameOptionsDto(1, 5, "Test"));

        assertEquals(new GameOptionsDto(5, 1, "Test"), options);
    }

    /** ESC keeps the previous options. */
    @Test
    public void optionsDialogKeepsOptionsOnEscape() {
        Bgi.initGraph(Bgi.DETECT, Bgi.VGA, "");
        press(1, ExtendedKey.RIGHT);
        type(1, ESC);
        GameOptionsDto current = new GameOptionsDto(2, 3, "Test");

        assertEquals(current, new OptionsDialog().show(current));
    }

    /** The name is edited with letters, digits and Backspace; symbols are ignored. */
    @Test
    public void nameDialogEditsTheName() {
        Bgi.initGraph(Bgi.DETECT, Bgi.VGA, "");
        type(1, BACKSPACE, 'e', '!', 'x', ENTER);

        assertEquals("Aex", new NameDialog().show("Al"));
    }

    /** A blank name or ESC keeps the current one. */
    @Test
    public void nameDialogKeepsTheCurrentName() {
        Bgi.initGraph(Bgi.DETECT, Bgi.VGA, "");
        type(1, BACKSPACE, BACKSPACE, ENTER, 'z', ESC);

        assertEquals("A", new NameDialog().show("A"));
        assertEquals("Bo", new NameDialog().show("Bo"));
    }

    /** The menu runs the chosen example and comes back until ESC is pressed. */
    @Test
    public void menuRunsTheChosenExampleAndReturns() {
        press(1, ExtendedKey.UP);
        type(1, 'z', '4');
        type(2, ' ', ' ');
        type(3, ESC);

        Main.main(new String[0]);

        assertEquals(3, platform.displays().size());
        assertFalse(Bgi.windowManager().hasOpenWindows());
    }

    /**
     * Queues typed characters for a window.
     *
     * @param display identifier of the window
     * @param codes   character codes
     */
    private void type(int display, int... codes) {
        for (int code : codes) {
            platform.enqueue(new KeyTypedDto(display, code));
        }
    }

    /**
     * Queues the same character several times.
     *
     * @param display identifier of the window
     * @param code    character code
     * @param times   number of repetitions
     */
    private void typeRepeated(int display, int code, int times) {
        for (int i = 0; i < times; i++) {
            type(display, code);
        }
    }

    /**
     * Queues extended keys for a window.
     *
     * @param display identifier of the window
     * @param keys    extended keys
     */
    private void press(int display, ExtendedKey... keys) {
        for (ExtendedKey key : keys) {
            platform.enqueue(new ExtendedKeyPressedDto(display, key));
        }
    }
}
