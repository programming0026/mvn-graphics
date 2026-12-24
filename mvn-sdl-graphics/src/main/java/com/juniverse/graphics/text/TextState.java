package com.juniverse.graphics.text;

import com.juniverse.graphics.dto.CharScale;
import com.juniverse.graphics.dto.FontSpec;
import com.juniverse.graphics.dto.TextSettings;
import java.util.Objects;

/**
 * Text state of a window: settings and user scale.
 */
public final class TextState {

    private TextSettings settings = TextSettings.DEFAULT;
    private CharScale charScale = CharScale.IDENTITY;
    private boolean userScaleActive;

    /** Restores the default values. */
    public void reset() {
        settings = TextSettings.DEFAULT;
        charScale = CharScale.IDENTITY;
        userScaleActive = false;
    }

    public TextSettings settings() {
        return settings;
    }

    public void setSettings(TextSettings settings) {
        this.settings = Objects.requireNonNull(settings);
    }

    public CharScale charScale() {
        return charScale;
    }

    public void setCharScale(CharScale charScale) {
        this.charScale = Objects.requireNonNull(charScale);
    }

    /**
     * Whether {@code setusercharsize} was called after the last {@code settextstyle}. As in Turbo C, the
     * scale is then used as the magnification whatever the character size is.
     */
    public boolean isUserScaleActive() {
        return userScaleActive;
    }

    public void setUserScaleActive(boolean userScaleActive) {
        this.userScaleActive = userScaleActive;
    }

    /** Effective font according to the current settings. */
    public FontSpec fontSpec() {
        return FontSpec.from(settings, charScale, userScaleActive);
    }
}
