package com.juniverse.graphics.text;

import com.juniverse.graphics.dto.CharScaleDto;
import com.juniverse.graphics.dto.FontSpecDto;
import com.juniverse.graphics.dto.TextSettingsDto;
import com.juniverse.graphics.enums.FontName;
import com.juniverse.graphics.enums.TextDirection;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Tests of {@code BitmapFont}. */
public class BitmapFontTest {

    /** Rasterizer. */
    private final BitmapGlyphRasterizer rasterizer = new BitmapGlyphRasterizer();

    /** Verifies that default font uses eight pixel cells times char size. */
    @Test
    public void defaultFontUsesEightPixelCellsTimesCharSize() {
        TextMask size1 = rasterizer.render("Hola", spec(1));
        TextMask size3 = rasterizer.render("Hola", spec(3));

        assertEquals(32, size1.width());
        assertEquals(8, size1.height());
        assertEquals(96, size3.width());
        assertEquals(24, size3.height());
    }

    /** Row 4 of 'A' (0x3F) is the horizontal bar, in columns 0 to 5. */
    @Test
    public void glyphPixelsMatchFontData() {
        TextMask mask = rasterizer.render("A", spec(1));
        for (int x = 0; x <= 5; x++) {
            assertTrue(mask.isSet(x, 4));
        }
        assertFalse(mask.isSet(6, 4));
        assertFalse(mask.isSet(0, 7));
    }

    /** Verifies that scaling repeats pixels. */
    @Test
    public void scalingRepeatsPixels() {
        TextMask size1 = rasterizer.render("A", spec(1));
        TextMask size2 = rasterizer.render("A", spec(2));
        for (int y = 0; y < 8; y++) {
            for (int x = 0; x < 8; x++) {
                assertEquals(size1.isSet(x, y), size2.isSet(2 * x + 1, 2 * y + 1));
            }
        }
    }

    /** Verifies that spanish characters have glyphs and unknown falls back to question mark. */
    @Test
    public void spanishCharactersHaveGlyphsAndUnknownFallsBackToQuestionMark() {
        assertFalse(Arrays.equals(BitmapFont.glyph('?'), BitmapFont.glyph('ñ')));
        assertFalse(Arrays.equals(BitmapFont.glyph('?'), BitmapFont.glyph('¿')));
        assertArrayEquals(BitmapFont.glyph('?'), BitmapFont.glyph('€'));
    }

    /** Verifies that every code page 437 character has its own glyph. */
    @Test
    public void everyCodePage437CharacterHasItsOwnGlyph() {
        for (int code = 0; code < 256; code++) {
            char character = CodePage437.toUnicode(code);
            assertTrue(BitmapFont.hasGlyph(character),
                    "Missing glyph for " + character + " (code " + code + ")");
        }
    }

    /**
     * Checks the single vertical line (columns 3 and 4 in all 8 rows, bit 0 = left column), the
     * full and lower half blocks, and that accented letters keep rows 2..7 of the base letter.
     */
    @Test
    public void glyphsAreDrawnAsDescribed() {
        for (int row : BitmapFont.glyph('│')) {
            assertEquals(0x18, row);
        }
        assertArrayEquals(new int[]{0xFF, 0xFF, 0xFF, 0xFF, 0xFF, 0xFF, 0xFF, 0xFF}, BitmapFont.glyph('█'));
        assertArrayEquals(new int[]{0, 0, 0, 0, 0xFF, 0xFF, 0xFF, 0xFF}, BitmapFont.glyph('▄'));
        int[] base = BitmapFont.glyph('o');
        int[] accented = BitmapFont.glyph('ô');
        for (int row = 2; row < 8; row++) {
            assertEquals(base[row], accented[row]);
        }
        assertFalse(Arrays.equals(BitmapFont.glyph('ô'), BitmapFont.glyph('ö')));
    }

    /** Verifies that routing rasterizer selects engine by font. */
    @Test
    public void routingRasterizerSelectsEngineByFont() {
        GlyphRasterizer fallback = (text, spec) -> TextMask.empty(99);
        FontRoutingRasterizer routing = new FontRoutingRasterizer(
                Map.of(FontName.DEFAULT, rasterizer), fallback);

        assertEquals(8, routing.render("x", spec(1)).height());
        assertEquals(99, routing.render("x", new FontSpecDto(FontName.TRIPLEX, 8, 1.0)).height());
        assertSame(FontRoutingRasterizer.class, FontRoutingRasterizer.standard().getClass());
    }

    /**
     * Builds the font specification of a test.
     *
     * @param charSize character size
     * @return the specification
     */
    private static FontSpecDto spec(int charSize) {
        return FontSpecDto.from(TextSettingsDto.DEFAULT.withStyle(FontName.DEFAULT, TextDirection.HORIZONTAL, charSize),
                CharScaleDto.IDENTITY);
    }

    /** Verifies that superscript digits outside code page 437 are drawn. */
    @Test
    public void superscriptDigitsOutsideCodePage437AreDrawn() {
        for (char digit : new char[] {'\u00b9', '\u00b2', '\u00b3'}) {
            assertNotNull(Cp437Glyphs.glyph(digit), "missing glyph for " + digit);
        }
    }
}
