package com.juniverse.graphics.examples.columns;

import com.juniverse.graphics.examples.dto.ScoreEntry;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * The ten best scores, sorted from highest to lowest. Immutable: adding a score
 * returns a new list.
 */
public final class TopTen {

    public static final int SIZE = 10;

    private final List<ScoreEntry> entries;

    /** Sorts the entries and keeps the best {@link #SIZE}; missing lines are filled with zero scores. */
    public TopTen(List<ScoreEntry> entries) {
        List<ScoreEntry> sorted = new ArrayList<>(entries);
        sorted.sort(Comparator.comparingInt(ScoreEntry::points).reversed());
        while (sorted.size() < SIZE) {
            sorted.add(new ScoreEntry("---", 0));
        }
        this.entries = List.copyOf(sorted.subList(0, SIZE));
    }

    /** The initial list, with the names of the original. */
    public static TopTen defaults() {
        return new TopTen(List.of(
                new ScoreEntry("Name1", 10000),
                new ScoreEntry("Name2", 9000),
                new ScoreEntry("Name3", 8000),
                new ScoreEntry("Name4", 7000),
                new ScoreEntry("Name5", 6000),
                new ScoreEntry("Name6", 5000),
                new ScoreEntry("Name7", 4000),
                new ScoreEntry("Name8", 3000),
                new ScoreEntry("Name9", 2000),
                new ScoreEntry("Name10", 1000)));
    }

    /** Whether a score is high enough to enter the list (it must beat the last one). */
    public boolean qualifies(int points) {
        return points > entries.get(SIZE - 1).points();
    }

    /** Returns the list with the score added; equal scores keep the older one first. */
    public TopTen with(ScoreEntry entry) {
        if (!qualifies(entry.points())) {
            return this;
        }
        List<ScoreEntry> all = new ArrayList<>(entries);
        all.add(entry);
        return new TopTen(all);
    }

    public List<ScoreEntry> entries() {
        return entries;
    }
}
