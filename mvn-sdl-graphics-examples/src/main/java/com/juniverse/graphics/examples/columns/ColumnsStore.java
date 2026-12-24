package com.juniverse.graphics.examples.columns;

import com.juniverse.graphics.examples.dto.GameOptionsDto;

/**
 * Persistence of the options and the top ten (the {@code opc.dat} and {@code top.dat}
 * files of the original), so the game does not depend on where they are kept.
 */
public interface ColumnsStore {

    /**
     * Saved options, or the default ones if there are none.
     *
     * @return the saved options, or the default ones
     */
    GameOptionsDto loadOptions();

    void saveOptions(GameOptionsDto options);

    /**
     * Saved top ten, or the default one if there is none.
     *
     * @return the saved list, or the default one
     */
    TopTen loadTopTen();

    void saveTopTen(TopTen topTen);
}
