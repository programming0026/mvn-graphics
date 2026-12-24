package com.juniverse.graphics.examples.screenshot;

import com.juniverse.graphics.dto.DisplaySpec;
import com.juniverse.graphics.dto.InputEvent;
import com.juniverse.graphics.dto.ScreenSize;
import com.juniverse.graphics.dto.Size;
import com.juniverse.graphics.examples.screenshot.dto.ScreenshotStep;
import com.juniverse.graphics.platform.Display;
import com.juniverse.graphics.platform.Platform;
import com.juniverse.graphics.platform.ScalingMode;
import com.juniverse.graphics.raster.FrameBuffer;

import javax.imageio.ImageIO;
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

    private static final int ESC = 27;

    private final Path outputDirectory;
    private final Deque<ScreenshotStep> steps = new ArrayDeque<>();
    private long nanos;
    private int pollsSinceStep;
    private int pollsSincePresent;
    private int lastDisplayId;
    private int displayCount;
    private FrameBuffer lastPage;
    private Size lastArea;

    public ScreenshotPlatform(Path outputDirectory, List<ScreenshotStep> script) {
        this.outputDirectory = outputDirectory;
        this.steps.addAll(script);
    }

    /** Simulated clock that must be passed to the {@code WindowManager}. */
    public LongSupplier clock() {
        return () -> nanos;
    }

    /** Script steps that have not been executed yet. */
    public List<ScreenshotStep> pendingSteps() {
        return List.copyOf(steps);
    }

    @Override
    public Display openDisplay(DisplaySpec spec) {
        displayCount++;
        lastDisplayId = displayCount;
        return new CaptureDisplay(displayCount, new Size(spec.width(), spec.height()));
    }

    @Override
    public void pollEvents(Consumer<InputEvent> consumer) {
        nanos += POLL_STEP_NANOS;
        pollsSinceStep++;
        pollsSincePresent++;
        ScreenshotStep step = steps.peek();
        if (step == null) {
            if (pollsSinceStep >= STALL_POLLS) {
                pollsSinceStep = 0;
                consumer.accept(new InputEvent.KeyTyped(lastDisplayId, ESC));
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
            consumer.accept(new InputEvent.KeyTyped(lastDisplayId, key));
        }
    }

    private boolean isReady(ScreenshotStep step) {
        boolean idle = pollsSincePresent >= IDLE_POLLS;
        boolean limitReached = step.pollLimit() > 0 && pollsSinceStep >= step.pollLimit();
        return lastPage != null && (idle || limitReached);
    }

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

    @Override
    public ScreenSize screenSize() {
        return new ScreenSize(1920, 1080);
    }

    @Override
    public void showErrorMessage(String title, String message) {
        // Without windows: errors go to the example log.
    }

    @Override
    public void close() {
        // There are no native resources to release.
    }

    /** Fake window that remembers the last presented page. */
    private final class CaptureDisplay implements Display {
        private final int id;
        private final Size outputSize;

        private CaptureDisplay(int id, Size outputSize) {
            this.id = id;
            this.outputSize = outputSize;
        }

        @Override
        public int id() {
            return id;
        }

        @Override
        public void present(FrameBuffer page, Size area, int borderArgb) {
            lastPage = page;
            lastArea = area;
            pollsSincePresent = 0;
        }

        @Override
        public Size outputSize() {
            return outputSize;
        }

        @Override
        public void setScalingMode(ScalingMode mode) {
            // The capture size is always that of the logical page.
        }

        @Override
        public void setTitle(String title) {
            // Captures do not include the title.
        }

        @Override
        public void close() {
            // Nothing to release.
        }
    }
}
