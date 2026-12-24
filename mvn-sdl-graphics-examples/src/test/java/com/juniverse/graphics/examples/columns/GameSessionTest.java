package com.juniverse.graphics.examples.columns;

import com.juniverse.graphics.examples.dto.GameOptions;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class GameSessionTest {

    @Test
    public void speedChoosesTheFallInterval() {
        assertEquals(500, new GameSession(new GameOptions(1, 1, "A")).fallIntervalMillis());
        assertEquals(300, new GameSession(new GameOptions(1, 3, "A")).fallIntervalMillis());
        assertEquals(100, new GameSession(new GameOptions(1, 5, "A")).fallIntervalMillis());
    }

    @Test
    public void runsScoreFiveTimesLengthLevelAndSpeed() {
        GameSession session = new GameSession(new GameOptions(2, 3, "A"));

        assertFalse(session.addRuns(3));

        assertEquals(3 * 5 * 2 * 3, session.points());
    }

    @Test
    public void everyThousandPointsRaisesLevelAndSpeedButNotPastFive() {
        GameSession session = new GameSession(new GameOptions(4, 4, "A"));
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
