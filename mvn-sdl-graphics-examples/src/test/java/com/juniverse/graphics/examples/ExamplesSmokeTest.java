package com.juniverse.graphics.examples;

import com.juniverse.graphics.api.Bgi;
import com.juniverse.graphics.examples.bgidemo.BgiDemo;
import com.juniverse.graphics.examples.columns.Columns;
import com.juniverse.graphics.examples.columns.GameScreen;
import com.juniverse.graphics.examples.columns.InMemoryColumnsStore;
import com.juniverse.graphics.examples.columns.TopTen;
import com.juniverse.graphics.examples.dto.GameOptions;
import com.juniverse.graphics.input.ExtendedKey;
import com.juniverse.graphics.examples.dto.Example;
import com.juniverse.graphics.examples.mathdemo.FunctionGrapher;
import com.juniverse.graphics.image.ImageIoFileStore;
import com.juniverse.graphics.dto.InputEvent;
import com.juniverse.graphics.testing.FakePlatform;
import com.juniverse.graphics.text.FontRoutingRasterizer;
import com.juniverse.graphics.window.WindowManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Random;
import java.util.List;
import java.util.Optional;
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
    private static final int ESC = 27;

    private FakePlatform platform;

    @BeforeEach
    public void setUp() {
        platform = new FakePlatform();
        WindowManager manager = new WindowManager(() -> platform, FontRoutingRasterizer.standard(),
                new ImageIoFileStore(), () -> { }, System::nanoTime);
        Bgi.configure(manager);
    }

    @Test
    public void bgiDemoRunsEveryScreen() {
        pressKeys(400);

        assertDoesNotThrow(() -> BgiDemo.main(new String[0]));
        assertFalse(Bgi.windowManager().hasOpenWindows());
        // CRTModeDemo uses setGraphMode with the same resolution: the window is reused.
        assertEquals(1, platform.displays().size());
    }

    @Test
    public void functionGrapherShowsTableAndPlot() {
        pressKeys(2);

        assertDoesNotThrow(() -> FunctionGrapher.main(new String[0]));
        assertFalse(Bgi.windowManager().hasOpenWindows());
        assertTrue(platform.displays().get(0).isClosed());
    }

    @Test
    public void bgiDemoEscapeEndsCleanlyWithoutExiting() {
        // ESC on the first pause: it used to be exit(); now the demo ends and closes its window.
        platform.enqueue(new InputEvent.KeyTyped(FIRST_DISPLAY_ID, ESC));

        assertDoesNotThrow(() -> BgiDemo.main(new String[0]));
        assertFalse(Bgi.windowManager().hasOpenWindows());
    }

    @Test
    public void menuListsAllMainExamplesInOrder() {
        assertEquals(List.of("DemoGraphics", "FireEffect", "FourierSeries", "FunctionGrapher",
                        "SevenSegmentDisplay", "BgiDemo", "Columns", "FunctionSamples"),
                Main.EXAMPLES.stream().map(Example::title).toList());
    }

    @Test
    public void menuReturnsChosenExampleAndClosesItsWindow() {
        platform.enqueue(new InputEvent.KeyTyped(FIRST_DISPLAY_ID, 'x')); // invalid key: ignored
        platform.enqueue(new InputEvent.KeyTyped(FIRST_DISPLAY_ID, '2'));

        Optional<Example> choice = Main.chooseExample();

        assertEquals("FireEffect", choice.orElseThrow().title());
        assertFalse(Bgi.windowManager().hasOpenWindows());
    }

    @Test
    public void menuEscapeExits() {
        platform.enqueue(new InputEvent.KeyTyped(FIRST_DISPLAY_ID, ESC));

        assertTrue(Main.chooseExample().isEmpty());
        assertFalse(Bgi.windowManager().hasOpenWindows());
    }

    @Test
    public void columnsPlaysAGameAndQuitsWithoutExiting() {
        useFastClock();
        platform.enqueue(new InputEvent.KeyTyped(FIRST_DISPLAY_ID, ' '));   // intro: any key
        platform.enqueue(new InputEvent.KeyTyped(FIRST_DISPLAY_ID, 13));        // menu: new game
        for (ExtendedKey key : new ExtendedKey[]{ExtendedKey.LEFT, ExtendedKey.RIGHT, ExtendedKey.UP, ExtendedKey.DOWN}) {
            platform.enqueue(new InputEvent.ExtendedKeyPressed(FIRST_DISPLAY_ID, key));
        }
        platform.enqueue(new InputEvent.KeyTyped(FIRST_DISPLAY_ID, ESC));       // game: quit...
        platform.enqueue(new InputEvent.KeyTyped(FIRST_DISPLAY_ID, 13));        // ...confirmed with Yes
        platform.enqueue(new InputEvent.KeyTyped(FIRST_DISPLAY_ID, ESC));       // menu: exit

        assertDoesNotThrow(() -> Columns.run(new InMemoryColumnsStore(), new Random(1)));
        assertFalse(Bgi.windowManager().hasOpenWindows());
    }

    @Test
    public void columnsGameEndsByItselfWhenTheBoardFillsUp() {
        useFastClock();
        Bgi.initGraph(Bgi.DETECT, Bgi.VGA, "");
        try {
            int points = new GameScreen(new GameOptions(1, 5, "Test"), TopTen.defaults(), new Random(3)).play();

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

    private void pressKeys(int count) {
        for (int i = 0; i < count; i++) {
            platform.enqueue(new InputEvent.KeyTyped(FIRST_DISPLAY_ID, ' '));
        }
    }
}
