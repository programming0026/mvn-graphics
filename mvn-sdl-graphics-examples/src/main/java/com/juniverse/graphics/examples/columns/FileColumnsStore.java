package com.juniverse.graphics.examples.columns;

import com.juniverse.graphics.examples.dto.GameOptions;
import com.juniverse.graphics.examples.dto.ScoreEntry;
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

    public static final GameOptions DEFAULT_OPTIONS = new GameOptions(1, 1, "Player");
    public static final int MAX_NAME_LENGTH = 21;

    private static final Logger LOG = LoggerFactory.getLogger(FileColumnsStore.class);

    private final Path file;

    public FileColumnsStore(Path file) {
        this.file = file;
    }

    /** Default location: {@code columns.properties} in the user's home folder. */
    public static FileColumnsStore inUserHome() {
        return new FileColumnsStore(Path.of(System.getProperty("user.home"), ".sdl-graphics", "columns.properties"));
    }

    @Override
    public GameOptions loadOptions() {
        Properties properties = read();
        int level = number(properties, "level", DEFAULT_OPTIONS.level());
        int speed = number(properties, "speed", DEFAULT_OPTIONS.speed());
        String name = properties.getProperty("name", DEFAULT_OPTIONS.playerName());
        return new GameOptions(clamp(level), clamp(speed), limitName(name));
    }

    @Override
    public void saveOptions(GameOptions options) {
        Properties properties = read();
        properties.setProperty("level", Integer.toString(options.level()));
        properties.setProperty("speed", Integer.toString(options.speed()));
        properties.setProperty("name", limitName(options.playerName()));
        write(properties);
    }

    @Override
    public TopTen loadTopTen() {
        Properties properties = read();
        List<ScoreEntry> entries = new ArrayList<>();
        for (int i = 0; i < TopTen.SIZE; i++) {
            String name = properties.getProperty("top." + i + ".name");
            if (name != null) {
                entries.add(new ScoreEntry(limitName(name), Math.max(number(properties, "top." + i + ".points", 0), 0)));
            }
        }
        return entries.isEmpty() ? TopTen.defaults() : new TopTen(entries);
    }

    @Override
    public void saveTopTen(TopTen topTen) {
        Properties properties = read();
        List<ScoreEntry> entries = topTen.entries();
        for (int i = 0; i < entries.size(); i++) {
            properties.setProperty("top." + i + ".name", limitName(entries.get(i).name()));
            properties.setProperty("top." + i + ".points", Integer.toString(entries.get(i).points()));
        }
        write(properties);
    }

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

    private void write(Properties properties) {
        try {
            Path parent = file.toAbsolutePath().getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            try (Writer writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
                properties.store(writer, "Columns");
            }
        } catch (IOException e) {
            LOG.atWarn().setMessage("Could not write {}").addArgument(file).setCause(e).log();
        }
    }

    private static int number(Properties properties, String key, int fallback) {
        try {
            return Integer.parseInt(properties.getProperty(key, Integer.toString(fallback)).trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private static int clamp(int value) {
        return Math.max(1, Math.min(value, GameSession.MAX_LEVEL));
    }

    private static String limitName(String name) {
        return name.length() > MAX_NAME_LENGTH ? name.substring(0, MAX_NAME_LENGTH) : name;
    }
}
