package com.juniverse.graphics.examples.dto;

/**
 * A program of the function samples (the port of one {@code test/*.c} program of SDL_bgi).
 *
 * @param name     name of the BGI function it demonstrates (for example {@code arc})
 * @param category group of the menu it belongs to
 * @param body     action that runs the whole sample (opens its own window and closes it)
 */
public record FunctionSampleDto(String name, String category, Runnable body) {
}
