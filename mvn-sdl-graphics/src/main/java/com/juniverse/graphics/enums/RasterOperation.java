package com.juniverse.graphics.enums;

import com.juniverse.graphics.color.ColorCode;

/**
 * Pixel combination operations used by {@code setwritemode} and
 * {@code putimage} ({@code putimage_ops}).
 * <p>
 * Each operation combines the destination pixel with the source pixel over the 24
 * color bits and keeps the alpha channel opaque.
 */
public enum RasterOperation {
    /** Copy. */
    COPY {
        @Override
        protected int combine(int destination, int source) {
            return source;
        }
    },
    /** Xor. */
    XOR {
        @Override
        protected int combine(int destination, int source) {
            return destination ^ source;
        }
    },
    /** Or. */
    OR {
        @Override
        protected int combine(int destination, int source) {
            return destination | source;
        }
    },
    /** And. */
    AND {
        @Override
        protected int combine(int destination, int source) {
            return destination & source;
        }
    },
    /** Not. */
    NOT {
        @Override
        protected int combine(int destination, int source) {
            return ~source;
        }
    };

    /**
     * Combines two ARGB pixels and returns the opaque result.
     *
     * @param destination pixel already on the surface
     * @param source origin of the data
     * @return the opaque result
     */
    public int apply(int destination, int source) {
        return ColorCode.OPAQUE | (combine(destination, source) & ColorCode.RGB_MASK);
    }

    protected abstract int combine(int destination, int source);

    /**
     * Gets the operation from its BGI numeric code.
     *
     * @param code numeric code
     * @return the value
     */
    public static RasterOperation fromCode(int code) {
        if (code < 0 || code >= values().length) {
            throw new IllegalArgumentException("Invalid write mode: " + code);
        }
        return values()[code];
    }
}
