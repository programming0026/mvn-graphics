package com.juniverse.graphics.text;

import com.juniverse.graphics.dto.CharScaleDto;
import com.juniverse.graphics.dto.FontSpecDto;
import com.juniverse.graphics.dto.TextSettingsDto;
import java.util.Objects;

/**
 * Text state of a window: settings and user scale.
 */
public final class TextState {

    /** Settings. */
    private TextSettingsDto settings = TextSettingsDto.DEFAULT;
    /** Char scale. */
    private CharScaleDto charScale = CharScaleDto.IDENTITY;
    /** User scale active. */
    private boolean userScaleActive;

    /** Restores the default values. */
    public void reset() {
        settings = TextSettingsDto.DEFAULT;
        charScale = CharScaleDto.IDENTITY;
        userScaleActive = false;
    }

    /**
     * Sets the tings.
     *
     * @return the settings
     */
    public TextSettingsDto settings() {
        return settings;
    }

    /**
     * Sets the settings.
     *
     * @param settings the settings
     */
    public void setSettings(TextSettingsDto settings) {
        this.settings = Objects.requireNonNull(settings);
    }

    /**
     * Char scale.
     *
     * @return the char scale
     */
    public CharScaleDto charScale() {
        return charScale;
    }

    /**
     * Sets the char scale.
     *
     * @param charScale the char scale
     */
    public void setCharScale(CharScaleDto charScale) {
        this.charScale = Objects.requireNonNull(charScale);
    }

    /**
     * Whether {@code setusercharsize} was called after the last {@code settextstyle}. As in Turbo C, the
     * scale is then used as the magnification whatever the character size is.
     *
     * @return {@code true} if it is
     */
    public boolean isUserScaleActive() {
        return userScaleActive;
    }

    /**
     * Sets the user scale active.
     *
     * @param userScaleActive the user scale active
     */
    public void setUserScaleActive(boolean userScaleActive) {
        this.userScaleActive = userScaleActive;
    }

    /**
     * Effective font according to the current settings.
     *
     * @return the specification
     */
    public FontSpecDto fontSpec() {
        return FontSpecDto.from(settings, charScale, userScaleActive);
    }
}
