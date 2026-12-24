package com.juniverse.graphics.examples.columns;

import com.juniverse.graphics.examples.dto.GameOptions;

/**
 * Score, level and speed of a game.
 * <p>
 * Same rules as the original: every run scores {@code length * 5 * level * speed}, and
 * every 1000 points the level and the speed go up by one (up to 5) and the
 * jewels fall 10 ms faster.
 */
public final class GameSession {

    public static final int MAX_LEVEL = 5;
    public static final int MAX_SPEED = 5;

    private static final int[] FALL_INTERVAL_MILLIS = {500, 400, 300, 200, 100};
    private static final int POINTS_PER_JEWEL = 5;
    private static final int POINTS_PER_LEVEL = 1000;
    private static final int SPEED_UP_MILLIS = 10;
    private static final int MIN_INTERVAL_MILLIS = 20;

    private int level;
    private int speed;
    private int points;
    private int nextLevelPoints = POINTS_PER_LEVEL;
    private int fallIntervalMillis;

    public GameSession(GameOptions options) {
        this.level = options.level();
        this.speed = options.speed();
        this.fallIntervalMillis = FALL_INTERVAL_MILLIS[speed - 1];
    }

    /**
     * Scores the runs of one search of the board.
     *
     * @param runCells sum of the lengths of the runs
     * @return {@code true} if the level went up
     */
    public boolean addRuns(int runCells) {
        points += runCells * POINTS_PER_JEWEL * level * speed;
        if (points < nextLevelPoints) {
            return false;
        }
        nextLevelPoints += POINTS_PER_LEVEL;
        level = Math.min(level + 1, MAX_LEVEL);
        speed = Math.min(speed + 1, MAX_SPEED);
        fallIntervalMillis = Math.max(fallIntervalMillis - SPEED_UP_MILLIS, MIN_INTERVAL_MILLIS);
        return true;
    }

    public int level() {
        return level;
    }

    public int speed() {
        return speed;
    }

    public int points() {
        return points;
    }

    /** Milliseconds the piece takes to fall one row. */
    public int fallIntervalMillis() {
        return fallIntervalMillis;
    }
}
