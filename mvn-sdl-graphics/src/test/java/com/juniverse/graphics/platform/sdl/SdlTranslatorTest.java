package com.juniverse.graphics.platform.sdl;

import com.juniverse.graphics.dto.CloseRequestedDto;
import com.juniverse.graphics.dto.ExposedDto;
import com.juniverse.graphics.dto.ExtendedKeyPressedDto;
import com.juniverse.graphics.dto.InputEvent;
import com.juniverse.graphics.dto.KeyTypedDto;
import com.juniverse.graphics.dto.MouseButtonChangedDto;
import com.juniverse.graphics.dto.MouseMovedDto;
import com.juniverse.graphics.dto.QuitRequestedDto;
import com.juniverse.graphics.dto.ResizedDto;
import com.juniverse.graphics.enums.ExtendedKey;
import com.juniverse.graphics.enums.MouseButton;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.lwjgl.sdl.SDL_Event;
import org.lwjgl.system.MemoryUtil;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.lwjgl.sdl.SDLEvents.SDL_EVENT_KEY_DOWN;
import static org.lwjgl.sdl.SDLEvents.SDL_EVENT_MOUSE_BUTTON_DOWN;
import static org.lwjgl.sdl.SDLEvents.SDL_EVENT_MOUSE_MOTION;
import static org.lwjgl.sdl.SDLEvents.SDL_EVENT_QUIT;
import static org.lwjgl.sdl.SDLEvents.SDL_EVENT_TEXT_INPUT;
import static org.lwjgl.sdl.SDLEvents.SDL_EVENT_USER;
import static org.lwjgl.sdl.SDLEvents.SDL_EVENT_WINDOW_CLOSE_REQUESTED;
import static org.lwjgl.sdl.SDLEvents.SDL_EVENT_WINDOW_EXPOSED;
import static org.lwjgl.sdl.SDLEvents.SDL_EVENT_WINDOW_RESIZED;
import static org.lwjgl.sdl.SDLKeycode.SDLK_DELETE;
import static org.lwjgl.sdl.SDLKeycode.SDLK_F1;
import static org.lwjgl.sdl.SDLKeycode.SDLK_RETURN;
import static org.lwjgl.sdl.SDLKeycode.SDL_KMOD_CTRL;
import static org.lwjgl.sdl.SDLMouse.SDL_BUTTON_LEFT;
import static org.lwjgl.sdl.SDLMouse.SDL_BUTTON_MIDDLE;
import static org.lwjgl.sdl.SDLMouse.SDL_BUTTON_RIGHT;

/** Tests of the translation of SDL events into library events. */
public class SdlTranslatorTest {

    /** Window identifier used by the events. */
    private static final int WINDOW = 3;

    /** Event under construction. */
    private SDL_Event event;

    /** Allocates a blank event. */
    @BeforeEach
    public void setUp() {
        event = SDL_Event.calloc();
    }

    /** Releases the native event. */
    @AfterEach
    public void tearDown() {
        event.free();
    }

    /** Control keys, extended keys, function keys and Ctrl combinations are recognized. */
    @Test
    public void keysAreTranslatedAsConioDid() {
        assertEquals(Optional.of(new KeyTypedDto(WINDOW, 13)), translateKey(SDLK_RETURN, 0));
        assertEquals(Optional.of(new ExtendedKeyPressedDto(WINDOW, ExtendedKey.DELETE)),
                translateKey(SDLK_DELETE, 0));
        assertEquals(Optional.of(new ExtendedKeyPressedDto(WINDOW, ExtendedKey.F2)), translateKey(SDLK_F1 + 1, 0));
        assertEquals(Optional.of(new KeyTypedDto(WINDOW, 3)), translateKey('c', SDL_KMOD_CTRL));
        assertEquals(Optional.empty(), translateKey('c', 0));
        assertEquals(Optional.empty(), translateKey('1', SDL_KMOD_CTRL));
    }

    /** Quit and window events keep the window identifier. */
    @Test
    public void windowEventsAreTranslated() {
        event.type(SDL_EVENT_QUIT);
        assertEquals(List.of(new QuitRequestedDto()), translate());

        event.window().type(SDL_EVENT_WINDOW_CLOSE_REQUESTED).windowID(WINDOW);
        assertEquals(List.of(new CloseRequestedDto(WINDOW)), translate());

        event.window().type(SDL_EVENT_WINDOW_EXPOSED).windowID(WINDOW);
        assertEquals(List.of(new ExposedDto(WINDOW)), translate());

        event.window().type(SDL_EVENT_WINDOW_RESIZED).windowID(WINDOW);
        assertEquals(List.of(new ResizedDto(WINDOW)), translate());
    }

    /** Key presses and typed text produce one event per character. */
    @Test
    public void keyboardEventsAreTranslated() {
        event.key().type(SDL_EVENT_KEY_DOWN).windowID(WINDOW).key(SDLK_RETURN);
        assertEquals(List.of(new KeyTypedDto(WINDOW, 13)), translate());

        ByteBuffer text = MemoryUtil.memUTF8("ab");
        try {
            event.text().type(SDL_EVENT_TEXT_INPUT).windowID(WINDOW).text(text);
            assertEquals(List.of(new KeyTypedDto(WINDOW, 'a'), new KeyTypedDto(WINDOW, 'b')), translate());
        } finally {
            MemoryUtil.memFree(text);
        }
    }

    /** Mouse movement and the three buttons are translated; other buttons are ignored. */
    @Test
    public void mouseEventsAreTranslated() {
        event.motion().type(SDL_EVENT_MOUSE_MOTION).windowID(WINDOW).x(4.6f).y(7.2f);
        assertEquals(List.of(new MouseMovedDto(WINDOW, 4, 7)), translate());

        assertEquals(List.of(pressed(MouseButton.LEFT)), press((byte) SDL_BUTTON_LEFT));
        assertEquals(List.of(pressed(MouseButton.RIGHT)), press((byte) SDL_BUTTON_RIGHT));
        assertEquals(List.of(pressed(MouseButton.MIDDLE)), press((byte) SDL_BUTTON_MIDDLE));
        assertEquals(List.of(), press((byte) 9));
    }

    /** Events the library does not use are dropped. */
    @Test
    public void unknownEventsAreIgnored() {
        event.type(SDL_EVENT_USER);

        assertEquals(List.of(), translate());
    }

    /**
     * Translates a key of the test window.
     *
     * @param keycode   SDL key code
     * @param modifiers state of the modifier keys
     * @return the translated event
     */
    private static Optional<InputEvent> translateKey(int keycode, int modifiers) {
        return SdlKeyTranslator.translate(WINDOW, keycode, modifiers);
    }

    /**
     * Translates the current event.
     *
     * @return the delivered events
     */
    private List<InputEvent> translate() {
        List<InputEvent> delivered = new ArrayList<>();
        SdlEventTranslator.translate(event, delivered::add);
        return delivered;
    }

    /**
     * Presses a mouse button.
     *
     * @param sdlButton SDL number of the button
     * @return the delivered events
     */
    private List<InputEvent> press(byte sdlButton) {
        event.button().type(SDL_EVENT_MOUSE_BUTTON_DOWN).windowID(WINDOW).button(sdlButton).down(true)
                .clicks((byte) 1).x(1).y(2);
        return translate();
    }

    /**
     * Expected event of a single press.
     *
     * @param button mouse button
     * @return the event
     */
    private static InputEvent pressed(MouseButton button) {
        return new MouseButtonChangedDto(WINDOW, button, true, 1, 1, 2);
    }
}
