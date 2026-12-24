package com.juniverse.graphics.platform.sdl;

import com.juniverse.graphics.dto.DisplaySpecDto;
import com.juniverse.graphics.dto.SizeDto;
import com.juniverse.graphics.enums.ScalingMode;
import com.juniverse.graphics.exception.PlatformException;
import com.juniverse.graphics.platform.Display;
import com.juniverse.graphics.raster.FrameBuffer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.lwjgl.sdl.SDL_Event;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.lwjgl.sdl.SDLEvents.SDL_EVENT_MOUSE_BUTTON_DOWN;
import static org.lwjgl.sdl.SDLEvents.SDL_EVENT_MOUSE_MOTION;
import static org.lwjgl.sdl.SDLEvents.SDL_PushEvent;
import static org.lwjgl.sdl.SDLHints.SDL_HINT_RENDER_DRIVER;
import static org.lwjgl.sdl.SDLHints.SDL_HINT_VIDEO_DRIVER;
import static org.lwjgl.sdl.SDLHints.SDL_ResetHint;
import static org.lwjgl.sdl.SDLHints.SDL_SetHint;

/** Tests of the SDL platform using the dummy video driver, which opens no real windows. */
public class SdlPlatformTest {

    /** Platform under test. */
    private SdlPlatform platform;

    /** Selects the headless drivers and starts the platform. */
    @BeforeEach
    public void setUp() {
        SDL_SetHint(SDL_HINT_VIDEO_DRIVER, "dummy");
        SDL_SetHint(SDL_HINT_RENDER_DRIVER, "software");
        platform = new SdlPlatform();
    }

    /** Stops the platform and restores the hints. */
    @AfterEach
    public void tearDown() {
        platform.close();
        SDL_ResetHint(SDL_HINT_VIDEO_DRIVER);
        SDL_ResetHint(SDL_HINT_RENDER_DRIVER);
    }

    /** A display presents pages of any size and accepts every scaling mode. */
    @Test
    public void displayPresentsPagesAndAcceptsScalingModes() {
        Display display = platform.openDisplay(DisplaySpecDto.centeredOnScreen(64, 48, "test"));
        display.present(new FrameBuffer(64, 48), new SizeDto(64, 48), 0);
        display.present(new FrameBuffer(96, 80), new SizeDto(96, 80), 0xFF102030);
        for (ScalingMode mode : ScalingMode.values()) {
            display.setScalingMode(mode);
        }
        display.setTitle("renamed");

        assertTrue(display.id() > 0);
        assertTrue(display.outputSize().width() > 0);
        display.close();
    }

    /** A closed display ignores further calls and reports its last page size. */
    @Test
    public void closedDisplayIgnoresCalls() {
        Display display = platform.openDisplay(new DisplaySpecDto(32, 24, "test", 0, 0));
        display.close();
        display.close();
        display.present(new FrameBuffer(32, 24), new SizeDto(32, 24), 0);
        display.setTitle("closed");
        display.setScalingMode(ScalingMode.STRETCH);

        assertEquals(new SizeDto(32, 24), display.outputSize());
    }

    /** Queued mouse events are converted and delivered. */
    @Test
    public void queuedMouseEventsAreDelivered() {
        Display display = platform.openDisplay(DisplaySpecDto.centeredOnScreen(64, 48, "test"));
        int[] delivered = {0};
        SDL_Event event = SDL_Event.calloc();
        try {
            platform.pollEvents(ignored -> { });
            event.motion().type(SDL_EVENT_MOUSE_MOTION).windowID(display.id()).x(1).y(1);
            SDL_PushEvent(event);
            event.button().type(SDL_EVENT_MOUSE_BUTTON_DOWN).windowID(display.id()).button((byte) 1).down(true);
            SDL_PushEvent(event);
            platform.pollEvents(ignored -> delivered[0]++);
        } finally {
            event.free();
        }

        assertEquals(2, delivered[0]);
        assertTrue(platform.screenSize().width() > 0);
    }

    /** After closing, the platform refuses to work. */
    @Test
    public void closedPlatformRejectsCalls() {
        platform.close();

        assertThrows(PlatformException.class, () -> platform.screenSize());
    }
}
