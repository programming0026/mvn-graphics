package com.juniverse.graphics.text;

import com.juniverse.graphics.dto.CharScale;
import com.juniverse.graphics.dto.FontSpec;
import com.juniverse.graphics.dto.TextSettings;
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

public class StrokeFontTest {

    private final StrokeFontLibrary library = new StrokeFontLibrary();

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

    @Test
    public void codecRejectsInvalidData() {
        StrokeFontCodec codec = new StrokeFontCodec();
        assertThrows(FontLoadException.class, () -> codec.read(new ByteArrayInputStream(new byte[] {1, 2, 3}), "bad"));
    }

    @Test
    public void bundledTriplexKeepsTheSdlBgiGlyphs() {
        StrokeFont triplex = library.load(spec(FontName.TRIPLEX, 4));

        // the '!' of trip.h starts with the segment 2,21 -> 3,13 and is 7 units wide
        assertArrayEquals(new int[] {2, 21, 3, 13}, Arrays.copyOf(triplex.segments('!'), 4));
        assertEquals(7, triplex.advance('!'));
        assertEquals(0, triplex.segments(' ').length);
    }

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

    @Test
    public void textMetricsFollowSdlBgi() {
        StrokeGlyphRasterizer rasterizer = new StrokeGlyphRasterizer(library);
        StrokeFont triplex = library.load(spec(FontName.TRIPLEX, 4));
        FontSpec native4 = spec(FontName.TRIPLEX, 4);

        assertEquals(31, rasterizer.textHeight("Hola", native4));
        assertEquals(triplex.advance('H') + triplex.advance('o') + triplex.advance('l') + triplex.advance('a'),
                rasterizer.textWidth("Hola", native4));
        // charSize 1 is 18 pixels high
        assertEquals(18, rasterizer.textHeight("Hola", spec(FontName.TRIPLEX, 1)));
        assertEquals(240, rasterizer.textHeight("x", spec(FontName.BOLD, 10)));
    }

    @Test
    public void userCharSizeIsTheMagnification() {
        StrokeGlyphRasterizer rasterizer = new StrokeGlyphRasterizer(library);
        TextSettings settings = TextSettings.DEFAULT.withStyle(FontName.SIMPLEX,
                TextDirection.HORIZONTAL, TextSettings.USER_CHAR_SIZE);
        FontSpec doubled = FontSpec.from(settings, new CharScale(2, 1, 2, 1));
        FontSpec single = FontSpec.from(settings, CharScale.IDENTITY);

        assertEquals(35, rasterizer.textHeight("A", single));
        assertEquals(70, rasterizer.textHeight("A", doubled));
        assertEquals(2 * rasterizer.textWidth("AAAA", single), rasterizer.textWidth("AAAA", doubled));
    }

    @Test
    public void rendersStrokesAndLeavesSpaceEmpty() {
        StrokeGlyphRasterizer rasterizer = new StrokeGlyphRasterizer(library);
        FontSpec spec = spec(FontName.SANS_SERIF, 4);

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

    @Test
    public void unknownCharactersAreDrawnAsQuestionMark() {
        StrokeGlyphRasterizer rasterizer = new StrokeGlyphRasterizer(library);
        FontSpec spec = spec(FontName.GOTHIC, 5);

        assertEquals(rasterizer.textWidth("?", spec), rasterizer.textWidth("\u20AC", spec));
        assertEquals(rasterizer.textWidth("?", spec), rasterizer.render("\u20AC", spec).width());
    }

    @Test
    public void standardRoutingUsesStrokeFontsForBorlandFonts() {
        FontRoutingRasterizer routing = FontRoutingRasterizer.standard();

        assertEquals(31, routing.textHeight("A", spec(FontName.TRIPLEX, 4)));
        assertEquals(8, routing.textHeight("A", spec(FontName.DEFAULT, 1)));
    }

    @Test
    public void chrDecoderBuildsTopDownSegments() {
        StrokeFont font = new ChrFontDecoder().decode(chrFile(), "test.chr");

        // cap height 10 and descender -2: nominal height 12
        assertEquals(12, font.height());
        assertEquals(2, font.glyphCount());
        assertEquals(5, font.advance('!'));
        assertEquals(0, font.segments(' ').length);
        // move to (1,10), line to (1,0), with Y turned downwards from the top of the capitals
        assertArrayEquals(new int[] {1, 0, 1, 10}, font.segments('!'));
    }

    @Test
    public void chrDecoderRejectsInvalidFiles() {
        ChrFontDecoder decoder = new ChrFontDecoder();
        assertThrows(FontLoadException.class, () -> decoder.decode(new byte[300], "zeros.chr"));
        assertThrows(FontLoadException.class, () -> decoder.decode(new byte[] {'P', 'K'}, "short.chr"));
    }

    @Test
    public void installedUserFontsGetConsecutiveCodesAndAreDrawn() {
        FontRoutingRasterizer routing = FontRoutingRasterizer.standard();
        int first = routing.installUserFont(new ChrFontDecoder().decode(chrFile(), "a.chr"));
        int second = routing.installUserFont(new ChrFontDecoder().decode(chrFile(), "b.chr"));

        assertEquals(FontName.USER.ordinal(), first);
        assertEquals(first + 1, second);
        assertTrue(routing.hasUserFont(second));
        assertFalse(routing.hasUserFont(second + 1));

        // charSize 4 is magnification 1, so the height is the nominal one
        FontSpec spec = FontSpec.from(TextSettings.DEFAULT.withUserFont(first, TextDirection.HORIZONTAL, 4),
                CharScale.IDENTITY);
        assertEquals(12, routing.textHeight("!", spec));
        assertEquals(5, routing.textWidth("!", spec));
        TextMask mask = routing.render("!", spec);
        assertTrue(mask.isSet(1, 0));
        assertTrue(mask.isSet(1, 10));
        assertFalse(mask.isSet(3, 5));
    }

    @Test
    public void userFontSizeCanBeSetWithSetUserCharSize() {
        FontRoutingRasterizer routing = FontRoutingRasterizer.standard();
        int code = routing.installUserFont(new ChrFontDecoder().decode(chrFile(), "a.chr"));
        TextSettings settings = TextSettings.DEFAULT.withUserFont(code, TextDirection.HORIZONTAL,
                TextSettings.USER_CHAR_SIZE);

        FontSpec spec = FontSpec.from(settings, new CharScale(3, 1, 2, 1));

        assertEquals(24, routing.textHeight("!", spec));
        assertEquals(15, routing.textWidth("!", spec));
    }

    @Test
    public void charactersMissingFromASmallUserFontAreSkipped() {
        StrokeFontLibrary small = new StrokeFontLibrary();
        int code = small.installUserFont(new ChrFontDecoder().decode(chrFile(), "a.chr"));
        StrokeGlyphRasterizer rasterizer = new StrokeGlyphRasterizer(small);
        FontSpec spec = FontSpec.from(TextSettings.DEFAULT.withUserFont(code, TextDirection.HORIZONTAL, 4),
                CharScale.IDENTITY);

        // the font has only ' ' and '!': the rest become spaces (width 3 each)
        assertEquals(5 + 3 + 3, rasterizer.textWidth("!ab", spec));
        assertEquals(12, rasterizer.render("!ab", spec).height());
    }

    @Test
    public void unknownUserFontIsRejected() {
        StrokeGlyphRasterizer rasterizer = new StrokeGlyphRasterizer(library);
        FontSpec spec = FontSpec.from(TextSettings.DEFAULT.withUserFont(12, TextDirection.HORIZONTAL, 4),
                CharScale.IDENTITY);

        assertThrows(FontLoadException.class, () -> rasterizer.textWidth("A", spec));
    }

    @Test
    public void userFontsAreLimited() {
        StrokeFont font = new ChrFontDecoder().decode(chrFile(), "a.chr");
        for (int i = 0; i < StrokeFontLibrary.MAX_USER_FONTS; i++) {
            library.installUserFont(font);
        }
        assertThrows(FontLoadException.class, () -> library.installUserFont(font));
    }

    /** A minimal .CHR file: glyphs for ' ' and '!', cap height 10, descender -2. */
    private static byte[] chrFile() {
        byte[] file = new byte[0x80 + 22 + 6];
        byte[] header = {'P', 'K', 8, 8, 'T', 'E', 'S', 'T', 13, 10, 0x1A};
        System.arraycopy(header, 0, file, 0, header.length);
        int block = 0x80;
        file[block] = '+';
        file[block + 1] = 2;       // glyph count
        file[block + 3] = 0;
        file[block + 4] = 32;      // first character
        file[block + 5] = 22;      // offset of the strokes from the start of the block
        file[block + 8] = 10;      // cap height
        file[block + 10] = (byte) -2; // descender
        int offsets = block + 16;
        file[offsets] = 0;         // ' ' strokes at 0
        file[offsets + 2] = 2;     // '!' strokes at 2
        file[offsets + 4] = 3;     // widths
        file[offsets + 5] = 5;
        int strokes = block + 22;
        // ' ': end; '!': move (1,10), line (1,0), end
        byte[] data = {0, 0, (byte) 0x81, 10, (byte) 0x81, (byte) 0x80, 0, 0};
        System.arraycopy(data, 0, file, strokes, data.length - 2);
        return file;
    }

    private static FontSpec spec(FontName font, int charSize) {
        return FontSpec.from(TextSettings.DEFAULT.withStyle(font, TextDirection.HORIZONTAL, charSize),
                CharScale.IDENTITY);
    }

    @Test
    public void dosCharactersUseTheGlyphOfTheirDosCode() {
        StrokeFontLibrary fonts = new StrokeFontLibrary();
        StrokeGlyphRasterizer rasterizer = new StrokeGlyphRasterizer(fonts);
        FontSpec spec = spec(FontName.TRIPLEX, 4);
        StrokeFont font = fonts.load(spec);
        // U+221E (infinity) is DOS code 236: its width is the advance of glyph 236, not of '?'
        int expected = font.advance(236);
        assertEquals(expected, rasterizer.textWidth("\u221e", spec), 1);
    }
}
