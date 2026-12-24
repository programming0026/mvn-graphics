package com.juniverse.graphics.examples.screenshot.dto;

import java.util.List;

/**
 * A step of the screenshot script: when the example reaches the given point the
 * screen is saved (if {@code fileName} is not {@code null}) and the
 * keys are sent.
 *
 * @param fileName  name of the PNG without extension, or {@code null} to not capture
 * @param keys      codes of the keys sent after the capture
 * @param pollLimit number of event polls after which the step is triggered
 *                  even if the screen keeps changing (for animations that
 *                  wait with {@code kbhit}); 0 waits for the screen to settle
 */
public record ScreenshotStepDto(String fileName, List<Integer> keys, int pollLimit) {
}
