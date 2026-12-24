package com.juniverse.graphics.text;

import com.juniverse.graphics.dto.CharScaleDto;
import com.juniverse.graphics.dto.FontSpecDto;
import com.juniverse.graphics.dto.TextSettingsDto;
import com.juniverse.graphics.enums.FontName;
import com.juniverse.graphics.enums.TextDirection;
import com.juniverse.graphics.exception.FontLoadException;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Tests of {@code StrokeFont}. */
public class StrokeFontTest {

    /** Library. */
    private final StrokeFontLibrary library = new StrokeFontLibrary();

    /** Verifies that codec round trip keeps glyphs. */
    @Test
    public void codecRoundTripKeepsGlyphs() throws IOException {
        StrokeFont font = new StrokeFont(8, new int[][] {{}, {1, 0, 1, 6, -1, 2, -1, 3}}, new int[] {4, 5});
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        new StrokeFontCodec().write(font, bytes);

        StrokeFont read = new StrokeFontCodec().read(new ByteArrayInputStream(bytes.toByteArray()), "test");

        assertEquals(8, read.height());
        assertEquals(2, read.glyphCount());
        assertEquals(5, read.advance('!'));
        assertArrayEquals(new int[] {1, 0, 1, 6, -1, 2, -1, 3}, read.segments('!'));
        assertFalse(read.hasGlyph('"'));
    }

    /** Verifies that codec rejects invalid data. */
    @Test
    public void codecRejectsInvalidData() {
        StrokeFontCodec codec = new StrokeFontCodec();
        assertThrows(FontLoadException.class, () -> codec.read(new ByteArrayInputStream(new byte[] {1, 2, 3}), "bad"));
    }

    /** The '!' of trip.h starts with the segment 2,21 to 3,13 and is 7 units wide. */
    @Test
    public void bundledTriplexKeepsTheSdlBgiGlyphs() {
        StrokeFont triplex = library.load(spec(FontName.TRIPLEX, 4));

        assertArrayEquals(new int[] {2, 21, 3, 13}, Arrays.copyOf(triplex.segments('!'), 4));
        assertEquals(7, triplex.advance('!'));
        assertEquals(0, triplex.segments(' ').length);
    }

    /** Verifies that every bundled font loads with its nominal height. */
    @Test
    public void everyBundledFontLoadsWithItsNominalHeight() {
        for (FontName name : FontName.bgiFonts()) {
            if (!name.isStroke()) {
                continue;
            }
            StrokeFont font = library.load(spec(name, 4));
            assertEquals(name.nativeHeight(), font.height(), name.toString());
            assertTrue(font.glyphCount() >= 223, name.toString());
            assertEquals(name.nativeHeight(), name.heightForCharSize(4), name.toString());
            for (int code = 32; code < 255; code++) {
                assertTrue(font.hasGlyph(code), name + " " + code);
            }
        }
    }

    /** In the triplex font, charSize 1 is 18 pixels high. */
    @Test
    public void textMetricsFollowSdlBgi() {
        StrokeGlyphRasterizer rasterizer = new StrokeGlyphRasterizer(library);
        StrokeFont triplex = library.load(spec(FontName.TRIPLEX, 4));
        FontSpecDto native4 = spec(FontName.TRIPLEX, 4);

        assertEquals(31, rasterizer.textHeight("Hola", native4));
        assertEquals(triplex.advance('H') + triplex.advance('o') + triplex.advance('l') + triplex.advance('a'),
                rasterizer.textWidth("Hola", native4));
        assertEquals(18, rasterizer.textHeight("Hola", spec(FontName.TRIPLEX, 1)));
        assertEquals(240, rasterizer.textHeight("x", spec(FontName.BOLD, 10)));
    }

    /** Verifies that user char size is the magnification. */
    @Test
    public void userCharSizeIsTheMagnification() {
        StrokeGlyphRasterizer rasterizer = new StrokeGlyphRasterizer(library);
        TextSettingsDto settings = TextSettingsDto.DEFAULT.withStyle(FontName.SIMPLEX,
                TextDirection.HORIZONTAL, TextSettingsDto.USER_CHAR_SIZE);
        FontSpecDto doubled = FontSpecDto.from(settings, new CharScaleDto(2, 1, 2, 1));
        FontSpecDto single = FontSpecDto.from(settings, CharScaleDto.IDENTITY);

        assertEquals(35, rasterizer.textHeight("A", single));
        assertEquals(70, rasterizer.textHeight("A", doubled));
        assertEquals(2 * rasterizer.textWidth("AAAA", single), rasterizer.textWidth("AAAA", doubled));
    }

    /** Verifies that renders strokes and leaves space empty. */
    @Test
    public void rendersStrokesAndLeavesSpaceEmpty() {
        StrokeGlyphRasterizer rasterizer = new StrokeGlyphRasterizer(library);
        FontSpecDto spec = spec(FontName.SANS_SERIF, 4);

        TextMask exclamation = rasterizer.render("!", spec);
        TextMask space = rasterizer.render(" ", spec);

        int pixels = 0;
        for (int y = 0; y < exclamation.height(); y++) {
            for (int x = 0; x < exclamation.width(); x++) {
                pixels += exclamation.isSet(x, y) ? 1 : 0;
            }
        }
        assertTrue(pixels > 10);
        assertTrue(exclamation.height() >= 32);
        for (int y = 0; y < space.height(); y++) {
            for (int x = 0; x < space.width(); x++) {
                assertFalse(space.isSet(x, y));
            }
        }
    }

    /** Verifies that unknown characters are drawn as question mark. */
    @Test
    public void unknownCharactersAreDrawnAsQuestionMark() {
        StrokeGlyphRasterizer rasterizer = new StrokeGlyphRasterizer(library);
        FontSpecDto spec = spec(FontName.GOTHIC, 5);

        assertEquals(rasterizer.textWidth("?", spec), rasterizer.textWidth("\u20AC", spec));
        assertEquals(rasterizer.textWidth("?", spec), rasterizer.render("\u20AC", spec).width());
    }

    /** Verifies that standard routing uses stroke fonts for borland fonts. */
    @Test
    public void standardRoutingUsesStrokeFontsForBorlandFonts() {
        FontRoutingRasterizer routing = FontRoutingRasterizer.standard();

        assertEquals(31, routing.textHeight("A", spec(FontName.TRIPLEX, 4)));
        assertEquals(8, routing.textHeight("A", spec(FontName.DEFAULT, 1)));
    }

    /**
     * Cap height 10 and descender -2 give a nominal height of 12. The '!' moves to (1,10) and
     * draws to (1,0), with Y turned downwards from the top of the capitals.
     */
    @Test
    public void chrDecoderBuildsTopDownSegments() {
        StrokeFont font = new ChrFontDecoder().decode(chrFile(), "test.chr");

        assertEquals(12, font.height());
        assertEquals(2, font.glyphCount());
        assertEquals(5, font.advance('!'));
        assertEquals(0, font.segments(' ').length);
        assertArrayEquals(new int[] {1, 0, 1, 10}, font.segments('!'));
    }

    /** Verifies that chr decoder rejects invalid files. */
    @Test
    public void chrDecoderRejectsInvalidFiles() {
        ChrFontDecoder decoder = new ChrFontDecoder();
        assertThrows(FontLoadException.class, () -> decoder.decode(new byte[300], "zeros.chr"));
        assertThrows(FontLoadException.class, () -> decoder.decode(new byte[] {'P', 'K'}, "short.chr"));
    }

    /** CharSize 4 is magnification 1, so the height is the nominal one. */
    @Test
    public void installedUserFontsGetConsecutiveCodesAndAreDrawn() {
        FontRoutingRasterizer routing = FontRoutingRasterizer.standard();
        int first = routing.installUserFont(new ChrFontDecoder().decode(chrFile(), "a.chr"));
        int second = routing.installUserFont(new ChrFontDecoder().decode(chrFile(), "b.chr"));

        assertEquals(FontName.USER.ordinal(), first);
        assertEquals(first + 1, second);
        assertTrue(routing.hasUserFont(second));
        assertFalse(routing.hasUserFont(second + 1));

        FontSpecDto spec = FontSpecDto.from(TextSettingsDto.DEFAULT.withUserFont(first, TextDirection.HORIZONTAL, 4),
                CharScaleDto.IDENTITY);
        assertEquals(12, routing.textHeight("!", spec));
        assertEquals(5, routing.textWidth("!", spec));
        TextMask mask = routing.render("!", spec);
        assertTrue(mask.isSet(1, 0));
        assertTrue(mask.isSet(1, 10));
        assertFalse(mask.isSet(3, 5));
    }

    /** Verifies that user font size can be set with set user char size. */
    @Test
    public void userFontSizeCanBeSetWithSetUserCharSize() {
        FontRoutingRasterizer routing = FontRoutingRasterizer.standard();
        int code = routing.installUserFont(new ChrFontDecoder().decode(chrFile(), "a.chr"));
        TextSettingsDto settings = TextSettingsDto.DEFAULT.withUserFont(code, TextDirection.HORIZONTAL,
                TextSettingsDto.USER_CHAR_SIZE);

        FontSpecDto spec = FontSpecDto.from(settings, new CharScaleDto(3, 1, 2, 1));

        assertEquals(24, routing.textHeight("!", spec));
        assertEquals(15, routing.textWidth("!", spec));
    }

    /** The font has only ' ' and '!': the rest become spaces, 3 units wide each. */
    @Test
    public void charactersMissingFromASmallUserFontAreSkipped() {
        StrokeFontLibrary small = new StrokeFontLibrary();
        int code = small.installUserFont(new ChrFontDecoder().decode(chrFile(), "a.chr"));
        StrokeGlyphRasterizer rasterizer = new StrokeGlyphRasterizer(small);
        FontSpecDto spec = FontSpecDto.from(TextSettingsDto.DEFAULT.withUserFont(code, TextDirection.HORIZONTAL, 4),
                CharScaleDto.IDENTITY);

        assertEquals(5 + 3 + 3, rasterizer.textWidth("!ab", spec));
        assertEquals(12, rasterizer.render("!ab", spec).height());
    }

    /** Verifies that unknown user font is rejected. */
    @Test
    public void unknownUserFontIsRejected() {
        StrokeGlyphRasterizer rasterizer = new StrokeGlyphRasterizer(library);
        FontSpecDto spec = FontSpecDto.from(TextSettingsDto.DEFAULT.withUserFont(12, TextDirection.HORIZONTAL, 4),
                CharScaleDto.IDENTITY);

        assertThrows(FontLoadException.class, () -> rasterizer.textWidth("A", spec));
    }

    /** Verifies that user fonts are limited. */
    @Test
    public void userFontsAreLimited() {
        StrokeFont font = new ChrFontDecoder().decode(chrFile(), "a.chr");
        for (int i = 0; i < StrokeFontLibrary.MAX_USER_FONTS; i++) {
            library.installUserFont(font);
        }
        assertThrows(FontLoadException.class, () -> library.installUserFont(font));
    }

    /**
     * A minimal .CHR file: glyphs for ' ' and '!', cap height 10, descender -2.
     * <p>
     * Offsets from the start of the font block: 1 glyph count, 4 first character, 5 offset of the
     * strokes, 8 cap height, 10 descender and 16 the tables (stroke offset of each glyph, then
     * widths). The strokes of ' ' are just the end mark; those of '!' move to (1,10), draw to
     * (1,0) and end.
     */
    private static byte[] chrFile() {
        byte[] file = new byte[0x80 + 22 + 6];
        byte[] header = {'P', 'K', 8, 8, 'T', 'E', 'S', 'T', 13, 10, 0x1A};
        System.arraycopy(header, 0, file, 0, header.length);
        int block = 0x80;
        file[block] = '+';
        file[block + 1] = 2;
        file[block + 3] = 0;
        file[block + 4] = 32;
        file[block + 5] = 22;
        file[block + 8] = 10;
        file[block + 10] = (byte) -2;
        int offsets = block + 16;
        file[offsets] = 0;
        file[offsets + 2] = 2;
        file[offsets + 4] = 3;
        file[offsets + 5] = 5;
        int strokes = block + 22;
        byte[] data = {0, 0, (byte) 0x81, 10, (byte) 0x81, (byte) 0x80, 0, 0};
        System.arraycopy(data, 0, file, strokes, data.length - 2);
        return file;
    }

    /**
     * Builds the font specification of a test.
     *
     * @param font font to use
     * @param charSize character size
     * @return the specification
     */
    private static FontSpecDto spec(FontName font, int charSize) {
        return FontSpecDto.from(TextSettingsDto.DEFAULT.withStyle(font, TextDirection.HORIZONTAL, charSize),
                CharScaleDto.IDENTITY);
    }

    /** U+221E (infinity) is DOS code 236: its width is the advance of glyph 236, not of '?'. */
    @Test
    public void dosCharactersUseTheGlyphOfTheirDosCode() {
        StrokeFontLibrary fonts = new StrokeFontLibrary();
        StrokeGlyphRasterizer rasterizer = new StrokeGlyphRasterizer(fonts);
        FontSpecDto spec = spec(FontName.TRIPLEX, 4);
        StrokeFont font = fonts.load(spec);
        int expected = font.advance(236);
        assertEquals(expected, rasterizer.textWidth("\u221e", spec), 1);
    }
}
