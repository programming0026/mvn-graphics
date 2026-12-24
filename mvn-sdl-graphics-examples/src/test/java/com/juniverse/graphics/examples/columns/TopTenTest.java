package com.juniverse.graphics.examples.columns;

import com.juniverse.graphics.examples.dto.ScoreEntryDto;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Tests of {@code TopTen}. */
public class TopTenTest {

    /** Verifies that defaults are sorted and have ten lines. */
    @Test
    public void defaultsAreSortedAndHaveTenLines() {
        List<ScoreEntryDto> entries = TopTen.defaults().entries();

        assertEquals(TopTen.SIZE, entries.size());
        assertEquals(10000, entries.get(0).points());
        assertEquals(1000, entries.get(9).points());
    }

    /** Verifies that a new score enters in order and pushes the last one out. */
    @Test
    public void aNewScoreEntersInOrderAndPushesTheLastOneOut() {
        TopTen updated = TopTen.defaults().with(new ScoreEntryDto("Ana", 5500));

        assertEquals("Ana", updated.entries().get(5).name());
        assertEquals(TopTen.SIZE, updated.entries().size());
        assertEquals(2000, updated.entries().get(9).points());
    }

    /** Verifies that only scores above the last one qualify. */
    @Test
    public void onlyScoresAboveTheLastOneQualify() {
        TopTen top = TopTen.defaults();

        assertFalse(top.qualifies(1000));
        assertTrue(top.qualifies(1001));
        assertSame(top, top.with(new ScoreEntryDto("Low", 10)));
    }

    /** Verifies that short lists are filled with zero scores. */
    @Test
    public void shortListsAreFilledWithZeroScores() {
        TopTen top = new TopTen(List.of(new ScoreEntryDto("Solo", 50)));

        assertEquals(TopTen.SIZE, top.entries().size());
        assertTrue(top.qualifies(1));
        assertEquals("Solo", top.entries().getFirst().name());
    }
}
