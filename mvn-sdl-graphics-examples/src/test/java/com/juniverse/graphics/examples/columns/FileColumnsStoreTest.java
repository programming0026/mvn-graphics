package com.juniverse.graphics.examples.columns;

import com.juniverse.graphics.examples.dto.GameOptionsDto;
import com.juniverse.graphics.examples.dto.ScoreEntryDto;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Tests of {@code FileColumnsStore}. */
public class FileColumnsStoreTest {

    /** Directory. */
    @TempDir
    public Path directory;

    /** Verifies that without file the defaults are used. */
    @Test
    public void withoutFileTheDefaultsAreUsed() {
        FileColumnsStore store = new FileColumnsStore(directory.resolve("none.properties"));

        assertEquals(FileColumnsStore.DEFAULT_OPTIONS, store.loadOptions());
        assertEquals(TopTen.defaults().entries(), store.loadTopTen().entries());
    }

    /** Verifies that options and top ten survive a reload. */
    @Test
    public void optionsAndTopTenSurviveAReload() {
        Path file = directory.resolve("sub").resolve("columns.properties");
        new FileColumnsStore(file).saveOptions(new GameOptionsDto(3, 5, "Ana Maria"));
        new FileColumnsStore(file).saveTopTen(TopTen.defaults().with(new ScoreEntryDto("Ana", 7777)));

        FileColumnsStore reloaded = new FileColumnsStore(file);

        assertEquals(new GameOptionsDto(3, 5, "Ana Maria"), reloaded.loadOptions());
        assertEquals(new ScoreEntryDto("Ana", 7777), reloaded.loadTopTen().entries().get(3));
    }

    /** Verifies that damaged values fall back to valid ones. */
    @Test
    public void damagedValuesFallBackToValidOnes() throws IOException {
        Path file = directory.resolve("bad.properties");
        Files.writeString(file, "level=99\nspeed=abc\nname=" + "x".repeat(40) + "\n");

        GameOptionsDto options = new FileColumnsStore(file).loadOptions();

        assertEquals(5, options.level());
        assertEquals(1, options.speed());
        assertEquals(FileColumnsStore.MAX_NAME_LENGTH, options.playerName().length());
    }
}
