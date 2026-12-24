package com.juniverse.graphics.examples;

import com.juniverse.graphics.api.Bgi;
import com.juniverse.graphics.dto.ExtendedKeyPressedDto;
import com.juniverse.graphics.dto.KeyTypedDto;
import com.juniverse.graphics.enums.ExtendedKey;
import com.juniverse.graphics.examples.bgidemo.BgiDemo;
import com.juniverse.graphics.examples.columns.Columns;
import com.juniverse.graphics.examples.columns.GameScreen;
import com.juniverse.graphics.examples.columns.InMemoryColumnsStore;
import com.juniverse.graphics.examples.columns.TopTen;
import com.juniverse.graphics.examples.dto.ExampleDto;
import com.juniverse.graphics.examples.dto.GameOptionsDto;
import com.juniverse.graphics.examples.mathdemo.FunctionGrapher;
import com.juniverse.graphics.image.ImageIoFileStore;
import com.juniverse.graphics.testing.FakePlatform;
import com.juniverse.graphics.text.FontRoutingRasterizer;
import com.juniverse.graphics.window.WindowManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Runs the complete examples on a fake platform (without windows),
 * simulating the user pressing keys, to check that no
 * screen fails.
 */
public class ExamplesSmokeTest {

    /** Identifier that FakePlatform assigns to the first window. */
    private static final int FIRST_DISPLAY_ID = 1;
    /** Key code of Escape. */
    private static final int ESC = 27;

    /** Platform. */
    private FakePlatform platform;

    /** Prepares the objects that each test uses. */
    @BeforeEach
    public void setUp() {
        platform = new FakePlatform();
        WindowManager manager = new WindowManager(() -> platform, FontRoutingRasterizer.standard(),
                new ImageIoFileStore(), () -> { }, System::nanoTime);
        Bgi.configure(manager);
    }

    /** CRTModeDemo uses setGraphMode with the same resolution, so the window is reused. */
    @Test
    public void bgiDemoRunsEveryScreen() {
        pressKeys(400);

        assertDoesNotThrow(() -> BgiDemo.main(new String[0]));
        assertFalse(Bgi.windowManager().hasOpenWindows());
        assertEquals(1, platform.displays().size());
    }

    /** Verifies that function grapher shows table and plot. */
    @Test
    public void functionGrapherShowsTableAndPlot() {
        pressKeys(2);

        assertDoesNotThrow(() -> FunctionGrapher.main(new String[0]));
        assertFalse(Bgi.windowManager().hasOpenWindows());
        assertTrue(platform.displays().get(0).isClosed());
    }

    /** ESC on the first pause used to be exit(); now the demo ends and closes its window. */
    @Test
    public void bgiDemoEscapeEndsCleanlyWithoutExiting() {
        platform.enqueue(new KeyTypedDto(FIRST_DISPLAY_ID, ESC));

        assertDoesNotThrow(() -> BgiDemo.main(new String[0]));
        assertFalse(Bgi.windowManager().hasOpenWindows());
    }

    /** Verifies that menu lists all main examples in order. */
    @Test
    public void menuListsAllMainExamplesInOrder() {
        assertEquals(List.of("DemoGraphics", "FireEffect", "FourierSeries", "FunctionGrapher",
                        "SevenSegmentDisplay", "BgiDemo", "Columns", "FunctionSamples"),
                Main.EXAMPLES.stream().map(ExampleDto::title).toList());
    }

    /** The first key, {@code x}, is invalid and is ignored. */
    @Test
    public void menuReturnsChosenExampleAndClosesItsWindow() {
        platform.enqueue(new KeyTypedDto(FIRST_DISPLAY_ID, 'x'));
        platform.enqueue(new KeyTypedDto(FIRST_DISPLAY_ID, '2'));

        Optional<ExampleDto> choice = Main.chooseExample();

        assertEquals("FireEffect", choice.orElseThrow().title());
        assertFalse(Bgi.windowManager().hasOpenWindows());
    }

    /** Verifies that menu escape exits. */
    @Test
    public void menuEscapeExits() {
        platform.enqueue(new KeyTypedDto(FIRST_DISPLAY_ID, ESC));

        assertTrue(Main.chooseExample().isEmpty());
        assertFalse(Bgi.windowManager().hasOpenWindows());
    }

    /**
     * Script of keys: any key in the intro, Enter for a new game, the arrows, ESC to quit the
     * game confirmed with Yes, and ESC to leave the menu.
     */
    @Test
    public void columnsPlaysAGameAndQuitsWithoutExiting() {
        useFastClock();
        platform.enqueue(new KeyTypedDto(FIRST_DISPLAY_ID, ' '));
        platform.enqueue(new KeyTypedDto(FIRST_DISPLAY_ID, 13));
        for (ExtendedKey key : List.of(ExtendedKey.LEFT, ExtendedKey.RIGHT, ExtendedKey.UP, ExtendedKey.DOWN)) {
            platform.enqueue(new ExtendedKeyPressedDto(FIRST_DISPLAY_ID, key));
        }
        platform.enqueue(new KeyTypedDto(FIRST_DISPLAY_ID, ESC));
        platform.enqueue(new KeyTypedDto(FIRST_DISPLAY_ID, 13));
        platform.enqueue(new KeyTypedDto(FIRST_DISPLAY_ID, ESC));

        assertDoesNotThrow(() -> Columns.run(new InMemoryColumnsStore(), new Random(1)));
        assertFalse(Bgi.windowManager().hasOpenWindows());
    }

    /** Verifies that columns game ends by itself when the board fills up. */
    @Test
    public void columnsGameEndsByItselfWhenTheBoardFillsUp() {
        useFastClock();
        Bgi.initGraph(Bgi.DETECT, Bgi.VGA, "");
        try {
            int points = new GameScreen(new GameOptionsDto(1, 5, "Test"), TopTen.defaults(), new Random(3)).play();

            assertTrue(points >= 0);
        } finally {
            Bgi.closeGraph();
        }
        assertFalse(Bgi.windowManager().hasOpenWindows());
    }

    /** Replaces the clock with one that advances 1 ms per reading, so the delays do not take real time. */
    private void useFastClock() {
        AtomicLong nanos = new AtomicLong();
        Bgi.configure(new WindowManager(() -> platform, FontRoutingRasterizer.standard(),
                new ImageIoFileStore(), () -> { }, () -> nanos.addAndGet(1_000_000L)));
    }

    /**
     * Queues several key presses.
     *
     * @param count the count
     */
    private void pressKeys(int count) {
        for (int i = 0; i < count; i++) {
            platform.enqueue(new KeyTypedDto(FIRST_DISPLAY_ID, ' '));
        }
    }
}
