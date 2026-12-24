package com.juniverse.graphics.examples.screenshot;

import com.juniverse.graphics.dto.DisplaySpecDto;
import com.juniverse.graphics.dto.InputEvent;
import com.juniverse.graphics.dto.KeyTypedDto;
import com.juniverse.graphics.dto.ScreenSizeDto;
import com.juniverse.graphics.dto.SizeDto;
import com.juniverse.graphics.examples.screenshot.dto.ScreenshotStepDto;
import com.juniverse.graphics.platform.Display;
import com.juniverse.graphics.platform.Platform;
import com.juniverse.graphics.raster.FrameBuffer;
import com.juniverse.graphics.window.WindowManager;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.LongSupplier;
import javax.imageio.ImageIO;

/**
 * Windowless platform that follows a screenshot script: saves as PNG the
 * last presented page and simulates the user keys.
 * <p>
 * It uses a simulated clock that only advances {@link #POLL_STEP_NANOS} on each
 * event poll. This way {@code delay} calls finish quickly, drawing is only
 * presented during polls and "the screen settled" is measured in
 * polls without presentations.
 */
public final class ScreenshotPlatform implements Platform {

    /** Simulated time that each poll advances (20 ms). */
    public static final long POLL_STEP_NANOS = 20_000_000L;

    /**
     * Polls without presenting anything to consider that the example is waiting for a
     * key. It must exceed the longest static {@code delay} of the examples
     * (1.5 s = 75 polls).
     */
    private static final int IDLE_POLLS = 100;

    /** Polls without pending steps after which ESC is sent so the test does not hang. */
    private static final int STALL_POLLS = 2_000;

    /** Key code of Escape. */
    private static final int ESC = 27;

    /** Output directory. */
    private final Path outputDirectory;
    /** Steps. */
    private final Deque<ScreenshotStepDto> steps = new ArrayDeque<>();
    /** Time in nanoseconds. */
    private long nanos;
    /** Polls since step. */
    private int pollsSinceStep;
    /** Polls since present. */
    private int pollsSincePresent;
    /** Last display identifier. */
    private int lastDisplayId;
    /** Display count. */
    private int displayCount;
    /** Last page. */
    private FrameBuffer lastPage;
    /** Last area. */
    private SizeDto lastArea;

    /**
     * Creates a new {@code ScreenshotPlatform}.
     *
     * @param outputDirectory the output directory
     * @param script the script
     */
    public ScreenshotPlatform(Path outputDirectory, List<ScreenshotStepDto> script) {
        this.outputDirectory = outputDirectory;
        this.steps.addAll(script);
    }

    /** Simulated clock that must be passed to the {@code WindowManager}. */
    public LongSupplier clock() {
        return () -> nanos;
    }

    /** Script steps that have not been executed yet. */
    public List<ScreenshotStepDto> pendingSteps() {
        return List.copyOf(steps);
    }

    /** {@inheritDoc} */
    @Override
    public Display openDisplay(DisplaySpecDto spec) {
        displayCount++;
        lastDisplayId = displayCount;
        return new CaptureDisplay(displayCount, new SizeDto(spec.width(), spec.height()), this::remember);
    }

    /** {@inheritDoc} */
    @Override
    public void pollEvents(Consumer<InputEvent> consumer) {
        nanos += POLL_STEP_NANOS;
        pollsSinceStep++;
        pollsSincePresent++;
        ScreenshotStepDto step = steps.peek();
        if (step == null) {
            if (pollsSinceStep >= STALL_POLLS) {
                pollsSinceStep = 0;
                consumer.accept(new KeyTypedDto(lastDisplayId, ESC));
            }
            return;
        }
        if (!isReady(step)) {
            return;
        }
        steps.poll();
        pollsSinceStep = 0;
        pollsSincePresent = 0;
        if (step.fileName() != null) {
            save(step.fileName());
        }
        for (int key : step.keys()) {
            consumer.accept(new KeyTypedDto(lastDisplayId, key));
        }
    }

    /**
     * Tells whether a step can be executed.
     *
     * @param step the step
     * @return {@code true} if it is ready
     */
    private boolean isReady(ScreenshotStepDto step) {
        boolean idle = pollsSincePresent >= IDLE_POLLS;
        boolean limitReached = step.pollLimit() > 0 && pollsSinceStep >= step.pollLimit();
        return lastPage != null && (idle || limitReached);
    }

    /**
     * Saves the last page as an image file.
     *
     * @param fileName name of the file
     */
    private void save(String fileName) {
        int width = lastArea.width();
        int height = lastArea.height();
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                image.setRGB(x, y, lastPage.get(x, y));
            }
        }
        try {
            Files.createDirectories(outputDirectory);
            ImageIO.write(image, "png", outputDirectory.resolve(fileName + ".png").toFile());
        } catch (IOException e) {
            throw new UncheckedIOException("Could not save screenshot " + fileName, e);
        }
    }

    /** {@inheritDoc} */
    @Override
    public ScreenSizeDto screenSize() {
        return new ScreenSizeDto(1920, 1080);
    }

    /** Does nothing: without windows, errors go to the example log. */
    @Override
    public void showErrorMessage(String title, String message) {
    }

    /** Does nothing: there are no native resources to release. */
    @Override
    public void close() {
    }

    /**
     * Keeps the page that was presented last.
     *
     * @param page page number
     * @param area the area
     */
    private void remember(FrameBuffer page, SizeDto area) {
        lastPage = page;
        lastArea = area;
        pollsSincePresent = 0;
    }
}
