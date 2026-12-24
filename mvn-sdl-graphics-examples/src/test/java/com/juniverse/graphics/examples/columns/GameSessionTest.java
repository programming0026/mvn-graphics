package com.juniverse.graphics.examples.columns;

import com.juniverse.graphics.examples.dto.GameOptionsDto;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Tests of {@code GameSession}. */
public class GameSessionTest {

    /** Verifies that speed chooses the fall interval. */
    @Test
    public void speedChoosesTheFallInterval() {
        assertEquals(500, new GameSession(new GameOptionsDto(1, 1, "A")).fallIntervalMillis());
        assertEquals(300, new GameSession(new GameOptionsDto(1, 3, "A")).fallIntervalMillis());
        assertEquals(100, new GameSession(new GameOptionsDto(1, 5, "A")).fallIntervalMillis());
    }

    /** Verifies that runs score five times length level and speed. */
    @Test
    public void runsScoreFiveTimesLengthLevelAndSpeed() {
        GameSession session = new GameSession(new GameOptionsDto(2, 3, "A"));

        assertFalse(session.addRuns(3));

        assertEquals(3 * 5 * 2 * 3, session.points());
    }

    /** Verifies that every thousand points raises level and speed but not past five. */
    @Test
    public void everyThousandPointsRaisesLevelAndSpeedButNotPastFive() {
        GameSession session = new GameSession(new GameOptionsDto(4, 4, "A"));
        int before = session.fallIntervalMillis();

        assertTrue(session.addRuns(50));

        assertEquals(5, session.level());
        assertEquals(5, session.speed());
        assertEquals(before - 10, session.fallIntervalMillis());

        session.addRuns(500);
        assertEquals(5, session.level());
        assertEquals(5, session.speed());
    }
}
