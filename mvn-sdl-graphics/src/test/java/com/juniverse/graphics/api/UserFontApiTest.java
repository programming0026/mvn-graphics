package com.juniverse.graphics.api;

import com.juniverse.graphics.dto.DisplaySpecDto;
import com.juniverse.graphics.dto.WindowOptionsDto;
import com.juniverse.graphics.enums.FontName;
import com.juniverse.graphics.enums.TextDirection;
import com.juniverse.graphics.exception.FontLoadException;
import com.juniverse.graphics.image.ImageIoFileStore;
import com.juniverse.graphics.testing.FakePlatform;
import com.juniverse.graphics.text.FontRoutingRasterizer;
import com.juniverse.graphics.window.WindowManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Tests of {@code UserFontApi}. */
public class UserFontApiTest {

    /** Directory. */
    @TempDir
    public Path directory;

    /** Prepares the objects that each test uses. */
    @BeforeEach
    public void setUp() {
        FakePlatform platform = new FakePlatform();
        Bgi.configure(new WindowManager(() -> platform, FontRoutingRasterizer.standard(), new ImageIoFileStore(),
                () -> { }, System::nanoTime));
        Bgi.windowManager().openWindow(DisplaySpecDto.centeredOnScreen(200, 100, "test"), WindowOptionsDto.DEFAULT);
    }

    /** Restores the state after each test. */
    @AfterEach
    public void tearDown() {
        Bgi.windowManager().closeAll();
    }

    /** Verifies that install user font returns a code that set text style accepts. */
    @Test
    public void installUserFontReturnsACodeThatSetTextStyleAccepts() throws IOException {
        Path file = directory.resolve("tiny.chr");
        Files.write(file, tinyChr());

        int code = Bgi.installUserFont(file.toString());
        Bgi.setTextStyle(code, TextDirection.HORIZONTAL, 4);

        assertEquals(FontName.USER.ordinal(), code);
        assertEquals(FontName.USER, Bgi.getTextSettings().font());
        assertEquals(code, Bgi.getTextSettings().userFont());
        assertEquals(12, Bgi.textHeight("!"));
        assertEquals(5, Bgi.textWidth("!"));
        Bgi.outTextXY(10, 10, "!");
    }

    /** Verifies that built in codes still work as numbers. */
    @Test
    public void builtInCodesStillWorkAsNumbers() {
        Bgi.setTextStyle(FontName.TRIPLEX.ordinal(), TextDirection.HORIZONTAL, 4);

        assertEquals(FontName.TRIPLEX, Bgi.getTextSettings().font());
        assertEquals(31, Bgi.textHeight("A"));
    }

    /** Verifies that missing file and invalid code are reported. */
    @Test
    public void missingFileAndInvalidCodeAreReported() {
        String missing = directory.resolve("missing.chr").toString();

        assertThrows(FontLoadException.class, () -> Bgi.installUserFont(missing));
        assertThrows(IllegalArgumentException.class, () -> Bgi.setTextStyle(15, TextDirection.HORIZONTAL, 4));
    }

    /** Minimal .CHR file: glyphs for ' ' and '!', cap height 10, descender -2. */
    private static byte[] tinyChr() {
        byte[] file = new byte[0x80 + 22 + 6];
        byte[] header = {'P', 'K', 8, 8, 'T', 'E', 'S', 'T', 13, 10, 0x1A};
        System.arraycopy(header, 0, file, 0, header.length);
        int block = 0x80;
        file[block] = '+';
        file[block + 1] = 2;
        file[block + 4] = 32;
        file[block + 5] = 22;
        file[block + 8] = 10;
        file[block + 10] = (byte) -2;
        file[block + 16 + 2] = 2;
        file[block + 16 + 4] = 3;
        file[block + 16 + 5] = 5;
        byte[] strokes = {0, 0, (byte) 0x81, 10, (byte) 0x81, (byte) 0x80};
        System.arraycopy(strokes, 0, file, block + 22, strokes.length);
        return file;
    }
}
