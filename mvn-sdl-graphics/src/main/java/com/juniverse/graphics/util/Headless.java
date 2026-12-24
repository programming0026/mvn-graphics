package com.juniverse.graphics.util;

/** AWT headless mode, needed to use fonts and images without a desktop. */
public final class Headless {

    /** System property that AWT reads. */
    private static final String PROPERTY = "java.awt.headless";

    /** Utility class: it is not instantiated. */
    private Headless() {
    }

    /** Turns headless mode on, unless the program already chose a value. */
    public static void enableIfUnset() {
        if (System.getProperty(PROPERTY) == null) {
            System.setProperty(PROPERTY, Boolean.TRUE.toString());
        }
    }
}
