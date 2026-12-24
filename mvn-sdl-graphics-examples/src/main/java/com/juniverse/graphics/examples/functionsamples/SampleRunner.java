package com.juniverse.graphics.examples.functionsamples;

import com.juniverse.graphics.examples.exception.ExampleAbortedException;
import com.juniverse.graphics.examples.util.Constants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.function.Consumer;

import static com.juniverse.graphics.api.Bgi.closeGraph;

/**
 * Runs one sample: opens its window, executes it and always closes the graphics system, as the
 * {@code initgraph ... closegraph} pair of every original program.
 */
public final class SampleRunner {

    /** Logger of this class. */
    private static final Logger LOG = LoggerFactory.getLogger(SampleRunner.class);

    /** Utility class: it is not instantiated. */
    private SampleRunner() {
    }

    /**
     * Runs a sample that calls {@code initgraph} itself (to check its result) or that never opens
     * graphics: it only provides the early end with ESC and the final {@code closegraph}.
     *
     * @param name name
     * @param body code to run
     */
    public static void runRaw(String name, Runnable body) {
        try {
            body.run();
        } catch (ExampleAbortedException e) {
            LOG.atInfo()
                    .setMessage(Constants.SAMPLE_ENDED_EARLY_LOG)
                    .addArgument(name)
                    .addArgument(e::getMessage)
                    .log();
        } finally {
            closeGraph();
        }
    }

    /**
     * Runs a sample that only writes text (it opens the window in "text mode").
     *
     * @param name name
     * @param body code to run
     */
    public static void runConsole(String name, Consumer<TextConsole> body) {
        runRaw(name, () -> body.accept(TextConsole.open(name)));
    }

    /**
     * @param name sample name, used as the window title
     * @param body the sample, which receives the opened window
     */
    public static void run(String name, Consumer<SampleScreen> body) {
        try {
            body.accept(SampleScreen.open(name));
        } catch (ExampleAbortedException e) {
            LOG.atInfo()
                    .setMessage(Constants.SAMPLE_ENDED_EARLY_LOG)
                    .addArgument(name)
                    .addArgument(e::getMessage)
                    .log();
        } finally {
            closeGraph();
        }
    }
}
