package com.juniverse.graphics.examples.columns;

import com.juniverse.graphics.examples.dto.GameOptionsDto;
import com.juniverse.graphics.examples.dto.ScoreEntryDto;
import com.juniverse.graphics.examples.util.Constants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

/**
 * Store that keeps the options and the top ten in a {@code .properties} file.
 * A missing or damaged file is not an error: the defaults are used.
 */
public final class FileColumnsStore implements ColumnsStore {

    /** Default options. */
    public static final GameOptionsDto DEFAULT_OPTIONS = new GameOptionsDto(1, 1, "Player");
    /** Max name length. */
    public static final int MAX_NAME_LENGTH = 21;

    /** Logger of this class. */
    private static final Logger LOG = LoggerFactory.getLogger(FileColumnsStore.class);

    /** File. */
    private final Path file;

    /**
     * Creates a new {@code FileColumnsStore}.
     *
     * @param file file to use
     */
    public FileColumnsStore(Path file) {
        this.file = file;
    }

    /**
     * Default location: {@code columns.properties} in the user's home folder.
     *
     * @return the store
     */
    public static FileColumnsStore inUserHome() {
        return new FileColumnsStore(Path.of(System.getProperty("user.home"), ".sdl-graphics", "columns.properties"));
    }

    /** {@inheritDoc} */
    @Override
    public GameOptionsDto loadOptions() {
        Properties properties = read();
        int level = number(properties, Constants.LEVEL_KEY, DEFAULT_OPTIONS.level());
        int speed = number(properties, Constants.SPEED_KEY, DEFAULT_OPTIONS.speed());
        String name = properties.getProperty(Constants.NAME_KEY, DEFAULT_OPTIONS.playerName());
        return new GameOptionsDto(clamp(level), clamp(speed), limitName(name));
    }

    /** {@inheritDoc} */
    @Override
    public void saveOptions(GameOptionsDto options) {
        Properties properties = read();
        properties.setProperty(Constants.LEVEL_KEY, Integer.toString(options.level()));
        properties.setProperty(Constants.SPEED_KEY, Integer.toString(options.speed()));
        properties.setProperty(Constants.NAME_KEY, limitName(options.playerName()));
        write(properties);
    }

    /** {@inheritDoc} */
    @Override
    public TopTen loadTopTen() {
        Properties properties = read();
        List<ScoreEntryDto> entries = new ArrayList<>();
        for (int i = 0; i < TopTen.SIZE; i++) {
            String name = properties.getProperty(Constants.TOP_KEY_PREFIX + i + Constants.NAME_KEY_SUFFIX);
            if (name != null) {
                int points = number(properties, Constants.TOP_KEY_PREFIX + i + Constants.POINTS_KEY_SUFFIX, 0);
                entries.add(new ScoreEntryDto(limitName(name), Math.max(points, 0)));
            }
        }
        return entries.isEmpty() ? TopTen.defaults() : new TopTen(entries);
    }

    /** {@inheritDoc} */
    @Override
    public void saveTopTen(TopTen topTen) {
        Properties properties = read();
        List<ScoreEntryDto> entries = topTen.entries();
        for (int i = 0; i < entries.size(); i++) {
            String key = Constants.TOP_KEY_PREFIX + i;
            properties.setProperty(key + Constants.NAME_KEY_SUFFIX, limitName(entries.get(i).name()));
            properties.setProperty(key + Constants.POINTS_KEY_SUFFIX, Integer.toString(entries.get(i).points()));
        }
        write(properties);
    }

    /**
     * Reads the properties file.
     *
     * @return the properties, empty if there is no file
     */
    private Properties read() {
        Properties properties = new Properties();
        if (Files.isRegularFile(file)) {
            try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
                properties.load(reader);
            } catch (IOException | IllegalArgumentException e) {
                LOG.atWarn().setMessage("Could not read {}, using defaults").addArgument(file).setCause(e).log();
            }
        }
        return properties;
    }

    /**
     * Saves the properties file.
     *
     * @param properties the properties
     */
    private void write(Properties properties) {
        try {
            Path parent = file.toAbsolutePath().getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            try (Writer writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
                properties.store(writer, Constants.COLUMNS_TITLE);
            }
        } catch (IOException e) {
            LOG.atWarn().setMessage("Could not write {}").addArgument(file).setCause(e).log();
        }
    }

    /**
     * Reads an integer property.
     *
     * @param properties the properties
     * @param key key code
     * @param fallback the fallback
     * @return the value, or the fallback
     */
    private static int number(Properties properties, String key, int fallback) {
        try {
            return Integer.parseInt(properties.getProperty(key, Integer.toString(fallback)).trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    /**
     * Limits an option to its valid range.
     *
     * @param value value to use
     * @return the limited value
     */
    private static int clamp(int value) {
        return Math.max(1, Math.min(value, GameSession.MAX_LEVEL));
    }

    /**
     * Cuts a player name to the maximum length.
     *
     * @param name name
     * @return the shortened name
     */
    private static String limitName(String name) {
        return name.length() > MAX_NAME_LENGTH ? name.substring(0, MAX_NAME_LENGTH) : name;
    }
}
