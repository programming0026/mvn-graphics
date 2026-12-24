package com.juniverse.graphics.examples.columns;

import com.juniverse.graphics.examples.dto.GameOptions;

/** Store that keeps everything in memory; used by the tests. */
public final class InMemoryColumnsStore implements ColumnsStore {

    private GameOptions options = FileColumnsStore.DEFAULT_OPTIONS;
    private TopTen topTen = TopTen.defaults();

    @Override
    public GameOptions loadOptions() {
        return options;
    }

    @Override
    public void saveOptions(GameOptions options) {
        this.options = options;
    }

    @Override
    public TopTen loadTopTen() {
        return topTen;
    }

    @Override
    public void saveTopTen(TopTen topTen) {
        this.topTen = topTen;
    }
}
