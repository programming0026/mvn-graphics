package com.juniverse.graphics.examples.columns;

import com.juniverse.graphics.examples.dto.ScoreEntry;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class TopTenTest {

    @Test
    public void defaultsAreSortedAndHaveTenLines() {
        List<ScoreEntry> entries = TopTen.defaults().entries();

        assertEquals(TopTen.SIZE, entries.size());
        assertEquals(10000, entries.get(0).points());
        assertEquals(1000, entries.get(9).points());
    }

    @Test
    public void aNewScoreEntersInOrderAndPushesTheLastOneOut() {
        TopTen updated = TopTen.defaults().with(new ScoreEntry("Ana", 5500));

        assertEquals("Ana", updated.entries().get(5).name());
        assertEquals(TopTen.SIZE, updated.entries().size());
        assertEquals(2000, updated.entries().get(9).points());
    }

    @Test
    public void onlyScoresAboveTheLastOneQualify() {
        TopTen top = TopTen.defaults();

        assertFalse(top.qualifies(1000));
        assertTrue(top.qualifies(1001));
        assertSame(top, top.with(new ScoreEntry("Low", 10)));
    }

    @Test
    public void shortListsAreFilledWithZeroScores() {
        TopTen top = new TopTen(List.of(new ScoreEntry("Solo", 50)));

        assertEquals(TopTen.SIZE, top.entries().size());
        assertTrue(top.qualifies(1));
        assertEquals("Solo", top.entries().getFirst().name());
    }
}
