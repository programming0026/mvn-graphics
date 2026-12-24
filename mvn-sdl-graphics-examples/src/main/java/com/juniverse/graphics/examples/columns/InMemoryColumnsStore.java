package com.juniverse.graphics.examples.columns;

import com.juniverse.graphics.examples.dto.GameOptionsDto;

/** Store that keeps everything in memory; used by the tests. */
public final class InMemoryColumnsStore implements ColumnsStore {

    /** Options. */
    private GameOptionsDto options = FileColumnsStore.DEFAULT_OPTIONS;
    /** Top ten. */
    private TopTen topTen = TopTen.defaults();

    /** {@inheritDoc} */
    @Override
    public GameOptionsDto loadOptions() {
        return options;
    }

    /** {@inheritDoc} */
    @Override
    public void saveOptions(GameOptionsDto options) {
        this.options = options;
    }

    /** {@inheritDoc} */
    @Override
    public TopTen loadTopTen() {
        return topTen;
    }

    /** {@inheritDoc} */
    @Override
    public void saveTopTen(TopTen topTen) {
        this.topTen = topTen;
    }
}
