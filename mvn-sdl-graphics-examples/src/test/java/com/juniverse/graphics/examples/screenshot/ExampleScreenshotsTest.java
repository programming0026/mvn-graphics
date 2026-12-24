package com.juniverse.graphics.examples.screenshot;

import com.juniverse.graphics.api.Bgi;
import com.juniverse.graphics.examples.Main;
import com.juniverse.graphics.examples.bgidemo.BgiDemo;
import com.juniverse.graphics.examples.bgidemo.DemoGraphics;
import com.juniverse.graphics.examples.firedemo.FireEffect;
import com.juniverse.graphics.examples.mathdemo.FourierSeries;
import com.juniverse.graphics.examples.mathdemo.FunctionGrapher;
import com.juniverse.graphics.examples.mathdemo.SevenSegmentDisplay;
import com.juniverse.graphics.examples.screenshot.dto.ScreenshotStep;
import com.juniverse.graphics.image.ImageIoFileStore;
import com.juniverse.graphics.text.FontRoutingRasterizer;
import com.juniverse.graphics.window.WindowManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Generates the example screenshots shown in the
 * README. It opens no windows: it runs each example on
 * {@link ScreenshotPlatform}, which saves the screen as PNG and simulates the keys.
 * <p>
 * It is disabled in normal tests. To regenerate the images in
 * {@code docs/images}:
 * <pre>
 * mvn test -Dtest=ExampleScreenshotsTest -Dscreenshots=true
 * </pre>
 * With {@code -Dscreenshots.dir=...} they are saved to another folder.
 */
@EnabledIfSystemProperty(named = "screenshots", matches = "true")
public class ExampleScreenshotsTest {

    private static final int ESC = 27;
    private static final int ENTER = 13;
    private static final int SPACE = ' ';
    /** Polls the animations are left running before capturing them. */
    private static final int ANIMATION_POLLS = 300;

    private final Path outputDirectory = Path.of(System.getProperty("screenshots.dir", "docs/images"));

    @Test
    public void menu() {
        run(Main::chooseExample, List.of(
                capture("menu", ESC)));
    }

    @Test
    public void demoGraphics() {
        run(() -> DemoGraphics.main(new String[0]), List.of(
                capture("demo-graphics-showcase", SPACE),
                capture("demo-graphics-patterns", SPACE),
                capture("demo-graphics-plasma", SPACE),
                press(SPACE),
                press(ESC)));
    }

    @Test
    public void fireEffect() {
        run(() -> FireEffect.main(new String[0]), List.of(
                animation("fire-effect", SPACE)));
    }

    @Test
    public void fourierSeries() {
        run(() -> FourierSeries.main(new String[0]), List.of(
                press('1', '5', ENTER),
                capture("fourier-series", ESC)));
    }

    @Test
    public void functionGrapher() {
        run(() -> FunctionGrapher.main(new String[0]), List.of(
                capture("function-grapher-table", SPACE),
                capture("function-grapher-plot", SPACE)));
    }

    @Test
    public void sevenSegmentDisplay() {
        run(() -> SevenSegmentDisplay.main(new String[0]), List.of(
                capture("seven-segment-display", SPACE)));
    }

    @Test
    public void bgiDemo() {
        // Screens that are captured (in order); the others are only advanced.
        Map<Integer, String> wanted = Map.of(3, "bgidemo-palette", 9, "bgidemo-arcs", 13, "bgidemo-lineto");
        List<ScreenshotStep> script = new ArrayList<>();
        for (int screen = 1; screen <= 13; screen++) {
            script.add(new ScreenshotStep(wanted.get(screen), List.of(SPACE), ANIMATION_POLLS));
        }
        run(() -> BgiDemo.main(new String[0]), script);
    }

    private void run(Runnable example, List<ScreenshotStep> script) {
        ScreenshotPlatform platform = new ScreenshotPlatform(outputDirectory, script);
        Bgi.configure(new WindowManager(() -> platform, FontRoutingRasterizer.standard(),
                new ImageIoFileStore(), () -> { }, platform.clock()));

        example.run();

        assertTrue(platform.pendingSteps().isEmpty(), () -> "Steps not reached: " + platform.pendingSteps());
    }

    /** Captures when the screen settles (the example waits for a key). */
    private static ScreenshotStep capture(String fileName, int key) {
        return new ScreenshotStep(fileName, List.of(key), 0);
    }

    /** Captures an animation after letting it run for a while. */
    private static ScreenshotStep animation(String fileName, int key) {
        return new ScreenshotStep(fileName, List.of(key), ANIMATION_POLLS);
    }

    /** Sends keys without capturing the screen. */
    private static ScreenshotStep press(int... keys) {
        return new ScreenshotStep(null, Arrays.stream(keys).boxed().toList(), 0);
    }
}
