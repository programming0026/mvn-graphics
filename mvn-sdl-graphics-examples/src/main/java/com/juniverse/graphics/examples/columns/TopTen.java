package com.juniverse.graphics.examples.columns;

import com.juniverse.graphics.examples.dto.ScoreEntryDto;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * The ten best scores, sorted from highest to lowest. Immutable: adding a score
 * returns a new list.
 */
public final class TopTen {

    /** Size. */
    public static final int SIZE = 10;

    /** Entries. */
    private final List<ScoreEntryDto> entries;

    /**
     * Sorts the entries and keeps the best {@link #SIZE}; missing lines are filled with zero scores.
     *
     * @param entries entries of the list
     */
    public TopTen(List<ScoreEntryDto> entries) {
        List<ScoreEntryDto> sorted = new ArrayList<>(entries);
        sorted.sort(Comparator.comparingInt(ScoreEntryDto::points).reversed());
        while (sorted.size() < SIZE) {
            sorted.add(new ScoreEntryDto("---", 0));
        }
        this.entries = List.copyOf(sorted.subList(0, SIZE));
    }

    /**
     * The initial list, with the names of the original.
     *
     * @return the initial list
     */
    public static TopTen defaults() {
        return new TopTen(List.of(
                new ScoreEntryDto("Name1", 10000),
                new ScoreEntryDto("Name2", 9000),
                new ScoreEntryDto("Name3", 8000),
                new ScoreEntryDto("Name4", 7000),
                new ScoreEntryDto("Name5", 6000),
                new ScoreEntryDto("Name6", 5000),
                new ScoreEntryDto("Name7", 4000),
                new ScoreEntryDto("Name8", 3000),
                new ScoreEntryDto("Name9", 2000),
                new ScoreEntryDto("Name10", 1000)));
    }

    /**
     * Whether a score is high enough to enter the list (it must beat the last one).
     *
     * @param points points to use
     * @return {@code true} if it enters
     */
    public boolean qualifies(int points) {
        return points > entries.get(SIZE - 1).points();
    }

    /**
     * Returns the list with the score added; equal scores keep the older one first.
     *
     * @param entry entry to add
     * @return the new list
     */
    public TopTen with(ScoreEntryDto entry) {
        if (!qualifies(entry.points())) {
            return this;
        }
        List<ScoreEntryDto> all = new ArrayList<>(entries);
        all.add(entry);
        return new TopTen(all);
    }

    /**
     * Copy of the current entries.
     *
     * @return the entries as 0xRRGGBB values
     */
    public List<ScoreEntryDto> entries() {
        return entries;
    }
}
