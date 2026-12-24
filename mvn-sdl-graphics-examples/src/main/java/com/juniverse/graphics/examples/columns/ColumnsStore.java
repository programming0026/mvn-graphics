package com.juniverse.graphics.examples.columns;

import com.juniverse.graphics.examples.dto.GameOptions;

/**
 * Persistence of the options and the top ten (the {@code opc.dat} and {@code top.dat}
 * files of the original), so the game does not depend on where they are kept.
 */
public interface ColumnsStore {

    /** Saved options, or the default ones if there are none. */
    GameOptions loadOptions();

    void saveOptions(GameOptions options);

    /** Saved top ten, or the default one if there is none. */
    TopTen loadTopTen();

    void saveTopTen(TopTen topTen);
}
