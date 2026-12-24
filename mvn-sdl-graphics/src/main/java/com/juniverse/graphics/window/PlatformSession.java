package com.juniverse.graphics.window;

import com.juniverse.graphics.dto.InputEvent;
import com.juniverse.graphics.platform.Platform;

import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Supplier;

/** Platform that is created when first needed and released with the last window. */
public final class PlatformSession {

    /** Creates the platform. */
    private final Supplier<Platform> factory;
    /** Platform in use, or {@code null} while it is closed. */
    private Platform platform;

    /**
     * Creates a closed session.
     *
     * @param factory creates the platform when first needed
     */
    public PlatformSession(Supplier<Platform> factory) {
        this.factory = Objects.requireNonNull(factory);
    }

    /**
     * Returns the platform, creating it if needed.
     *
     * @return the platform in use
     */
    public Platform platform() {
        if (platform == null) {
            platform = Objects.requireNonNull(factory.get(), "The platform factory returned null");
        }
        return platform;
    }

    /**
     * Tells whether the platform has been created and not released.
     *
     * @return {@code true} while the platform is open
     */
    public boolean isOpen() {
        return platform != null;
    }

    /**
     * Delivers the pending events. The session must be open.
     *
     * @param consumer receives each event
     */
    public void pollEvents(Consumer<InputEvent> consumer) {
        platform.pollEvents(consumer);
    }

    /** Releases the platform, if it is open. */
    public void close() {
        if (platform != null) {
            platform.close();
            platform = null;
        }
    }
}
