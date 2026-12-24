package com.juniverse.graphics.text;

import com.juniverse.graphics.util.Constants;

import java.util.HashMap;
import java.util.Map;

/**
 * 8x8 glyphs for the DOS code page 437 characters that are not
 * in ASCII: symbols of codes 1..31 (☺♥♪...), accented letters,
 * box-drawing lines (│┤╗═...), blocks (░▒▓█), Greek letters and
 * mathematical symbols.
 * <p>
 * Glyphs are written as drawings of 8 rows of 8 characters, where
 * {@code '#'} is an on pixel and {@code '.'} an off one; the first
 * column is the left one. This way they can be reviewed and fixed at a glance.
 * Accented letters are composed from the base letter of
 * {@link BitmapFont} plus the accent.
 */
public final class Cp437Glyphs {

    /** Size. */
    private static final int SIZE = BitmapFont.GLYPH_SIZE;
    /** On. */
    private static final char ON = '#';
    /** Off. */
    private static final char OFF = '.';

    // Two-row accents for lowercase letters (the body starts at row 2).
    // The acute accent (á é í ó ú) is already in BitmapFont along with the rest of Spanish.
    /** Grave. */
    private static final String[] GRAVE = {".##.....", "..##...."};
    /** Circumflex. */
    private static final String[] CIRCUMFLEX = {"..##....", ".#..#..."};
    /** Diaeresis. */
    private static final String[] DIAERESIS = {"##..##..", "........"};
    /** Ring. */
    private static final String[] RING = {".###....", ".#.#...."};

    // One-row accents for capital letters.
    /** Diaeresis upper. */
    private static final String DIAERESIS_UPPER = "##..##..";
    /** Ring upper. */
    private static final String RING_UPPER = "..##....";

    /** Glyphs. */
    private static final Map<Character, int[]> GLYPHS = new HashMap<>();

    static {
        addControlSymbols();
        addAccentedLetters();
        addLatinSymbols();
        addShadesAndBlocks();
        addBoxDrawing();
        addGreekAndMath();
    }

    /** Utility class: it is not instantiated. */
    private Cp437Glyphs() {
    }

    /**
     * Glyph of the character, or {@code null} if it does not belong to this table.
     *
     * @param character character to process
     * @return the rows
     */
    public static int[] glyph(char character) {
        return GLYPHS.get(character);
    }

    // ------------------------------------------------------------------
    // Codes 0x01..0x1F and 0x7F
    // ------------------------------------------------------------------

    /** Adds the symbols of the control codes. */
    private static void addControlSymbols() {
        put('☺', "..####..", ".#....#.", "#.#..#.#", "#......#", "#.#..#.#", "#..##..#", ".#....#.", "..####..");
        put('☻', "..####..", ".######.", "##.##.##", "########", "##.##.##", "###..###", ".######.", "..####..");
        put('♥', ".##.##..", "#######.", "#######.", "#######.", ".#####..", "..###...", "...#....", "........");
        put('♦', "...#....", "..###...", ".#####..", "#######.", ".#####..", "..###...", "...#....", "........");
        put('♣', "..###...", ".#####..", "..###...", "#######.", "#######.", "...#....", "..###...", "........");
        put('♠', "...#....", "..###...", ".#####..", "#######.", "#######.", "...#....", "..###...", "........");
        put('•', "........", "........", "...##...", "..####..", "..####..", "...##...", "........", "........");
        put('◘', "########", "########", "###..###", "##....##", "##....##", "###..###", "########", "########");
        put('○', "........", "..####..", ".##..##.", ".#....#.", ".#....#.", ".##..##.", "..####..", "........");
        put('◙', "########", "##....##", "#..##..#", "#.####.#", "#.####.#", "#..##..#", "##....##", "########");
        put('♂', "....####", "......##", ".....#.#", "..####..", ".##..##.", ".##..##.", "..####..", "........");
        put('♀', "..####..", ".##..##.", ".##..##.", "..####..", "...##...", ".######.", "...##...", "........");
        put('♪', "...###..", "...#.##.", "...#..#.", "...#....", ".###....", "####....", ".##.....", "........");
        put('♫', ".#######", ".##...##", ".#######", ".##...##", ".##..###", "###..##.", "##......", "........");
        put('☼', "#..##..#", ".#.##.#.", "..####..", "###..###", "###..###", "..####..", ".#.##.#.", "#..##..#");
        put('►', "#.......", "###.....", "#####...", "#######.", "#####...", "###.....", "#.......", "........");
        put('◄', "......#.", "....###.", "..#####.", "#######.", "..#####.", "....###.", "......#.", "........");
        put('↕', "...##...", "..####..", ".######.", "...##...", "...##...", ".######.", "..####..", "...##...");
        put('‼', ".##..##.", ".##..##.", ".##..##.", ".##..##.", ".##..##.", "........", ".##..##.", "........");
        put('¶', ".#######", "##.##.##", "##.##.##", ".####.##", "...##.##", "...##.##", "...##.##", "........");
        put('§', "..####..", ".##..##.", "..##....", ".##.##..", "..##.##.", "....##..", ".##..##.", "..####..");
        put('▬', "........", "........", "........", "........", "........", "#######.", "#######.", "........");
        put('↨', "...##...", "..####..", ".######.", "...##...", ".######.", "..####..", "...##...", "########");
        put('↑', "...##...", "..####..", ".######.", "...##...", "...##...", "...##...", "...##...", "........");
        put('↓', "...##...", "...##...", "...##...", "...##...", ".######.", "..####..", "...##...", "........");
        put('→', "........", "....##..", ".....##.", "#######.", ".....##.", "....##..", "........", "........");
        put('←', "........", "..##....", ".##.....", "#######.", ".##.....", "..##....", "........", "........");
        put('∟', "........", "........", "##......", "##......", "##......", "#######.", "........", "........");
        put('↔', "........", "..#..#..", ".##..##.", "########", ".##..##.", "..#..#..", "........", "........");
        put('▲', "........", "...#....", "..###...", ".#####..", "#######.", "#######.", "........", "........");
        put('▼', "........", "#######.", "#######.", ".#####..", "..###...", "...#....", "........", "........");
        put('⌂', "...#....", "..###...", ".##.##..", "##...##.", "##...##.", "#######.", "........", "........");
    }

    // ------------------------------------------------------------------
    // Accented letters (the Spanish ones are already in BitmapFont)
    // ------------------------------------------------------------------

    /** Adds the accented letters. */
    private static void addAccentedLetters() {
        lower('â', 'a', CIRCUMFLEX);
        lower('ä', 'a', DIAERESIS);
        lower('à', 'a', GRAVE);
        lower('å', 'a', RING);
        lower('ê', 'e', CIRCUMFLEX);
        lower('ë', 'e', DIAERESIS);
        lower('è', 'e', GRAVE);
        lower('ï', 'i', DIAERESIS);
        lower('î', 'i', CIRCUMFLEX);
        lower('ì', 'i', GRAVE);
        lower('ô', 'o', CIRCUMFLEX);
        lower('ö', 'o', DIAERESIS);
        lower('ò', 'o', GRAVE);
        lower('û', 'u', CIRCUMFLEX);
        lower('ù', 'u', GRAVE);
        lower('ÿ', 'y', DIAERESIS);
        upper('Ä', 'A', DIAERESIS_UPPER);
        upper('Å', 'A', RING_UPPER);
        upper('Ö', 'O', DIAERESIS_UPPER);
        cedilla('ç', 'c', "..##....");
        cedilla('Ç', 'C', "...##...");
    }

    // ------------------------------------------------------------------
    // Ligatures, currencies and signs of 0x80..0xAF
    // ------------------------------------------------------------------

    /** Adds the Latin symbols. */
    private static void addLatinSymbols() {
        put('æ', "........", "........", "###.##..", "...##.#.", ".######.", "#..##...", ".##.###.", "........");
        put('Æ', "..######", ".##.##..", "##..##..", "########", "##..##..", "##..##..", "##..####", "........");
        put('¢', "..##....", ".#####..", "##.#....", "##.#....", "##.#....", ".#####..", "..##....", "........");
        put('£', "..###...", ".##.##..", ".##.....", "####....", ".##.....", ".##..##.", "######..", "........");
        put('¥', "##..##..", "##..##..", ".####...", "######..", "..##....", "######..", "..##....", "........");
        put('₧', "####....", "##.##...", "##.##.#.", "####.###", "##....#.", "##....#.", "##.....#", "........");
        put('ƒ', "....###.", "...##.##", "...##...", ".######.", "...##...", "...##...", "##.##...", ".###....");
        put('ª', "..####..", ".....##.", "..#####.", ".##..##.", "..#####.", "........", ".######.", "........");
        put('º', "..####..", ".##..##.", ".##..##.", ".##..##.", "..####..", "........", ".######.", "........");
        put('⌐', "........", "........", "#######.", "##......", "##......", "........", "........", "........");
        put('¬', "........", "........", "#######.", ".....##.", ".....##.", "........", "........", "........");
        put('½', "#.....#.", "#....#..", "#...#...", "...#.##.", "..#....#", ".#....#.", "#....#..", "....####");
        put('¼', "#.....#.", "#....#..", "#...#...", "...#.#.#", "..#.#..#", ".#..####", "#......#", "........");
        put('«', "........", "..##..##", ".##..##.", "##..##..", ".##..##.", "..##..##", "........", "........");
        put('»', "........", "##..##..", ".##..##.", "..##..##", ".##..##.", "##..##..", "........", "........");
    }

    // ------------------------------------------------------------------
    // Shading and blocks
    // ------------------------------------------------------------------

    /** Adds the shades and blocks. */
    private static void addShadesAndBlocks() {
        stack('░', ".#...#..", 1, "...#...#", 1, ".#...#..", 1, "...#...#", 1,
                ".#...#..", 1, "...#...#", 1, ".#...#..", 1, "...#...#", 1);
        stack('▒', "#.#.#.#.", 1, ".#.#.#.#", 1, "#.#.#.#.", 1, ".#.#.#.#", 1,
                "#.#.#.#.", 1, ".#.#.#.#", 1, "#.#.#.#.", 1, ".#.#.#.#", 1);
        stack('▓', "#.###.##", 1, "###.###.", 1, "#.###.##", 1, "###.###.", 1,
                "#.###.##", 1, "###.###.", 1, "#.###.##", 1, "###.###.", 1);
        stack('█', "########", 8);
        stack('▄', "........", 4, "########", 4);
        stack('▌', "####....", 8);
        stack('▐', "....####", 8);
        stack('▀', "########", 4, "........", 4);
        stack('■', "........", 2, "..####..", 4, "........", 2);
        stack(CodePage437.NO_BREAK_SPACE, "........", 8);
    }

    // ------------------------------------------------------------------
    // Box-drawing lines. Single line: 2 pixels (columns or rows
    // 3 and 4). Double line: two 1-pixel lines (columns or rows 2 and 5).
    // ------------------------------------------------------------------

    /** Adds the box-drawing glyphs; {@code sv} and {@code dv} are the single and double vertical rows. */
    private static void addBoxDrawing() {
        final String sv = "...##...";
        final String dv = "..#..#..";
        final String none = "........";
        final String full = "########";

        stack('│', sv, 8);
        stack('┤', sv, 3, "#####...", 2, sv, 3);
        stack('╡', sv, 2, "#####...", 1, sv, 2, "#####...", 1, sv, 2);
        stack('╢', dv, 3, "###..#..", 2, dv, 3);
        stack('╖', none, 3, "######..", 2, dv, 3);
        stack('╕', none, 2, "#####...", 1, sv, 2, "#####...", 1, sv, 2);
        stack('╣', dv, 2, "###..#..", 1, ".....#..", 2, "###..#..", 1, dv, 2);
        stack('║', dv, 8);
        stack('╗', none, 2, "######..", 1, ".....#..", 2, "###..#..", 1, dv, 2);
        stack('╝', dv, 2, "###..#..", 1, ".....#..", 2, "######..", 1, none, 2);
        stack('╜', dv, 3, "######..", 2, none, 3);
        stack('╛', sv, 2, "#####...", 1, sv, 2, "#####...", 1, none, 2);
        stack('┐', none, 3, "#####...", 2, sv, 3);
        stack('└', sv, 3, "...#####", 2, none, 3);
        stack('┴', sv, 3, full, 2, none, 3);
        stack('┬', none, 3, full, 2, sv, 3);
        stack('├', sv, 3, "...#####", 2, sv, 3);
        stack('─', none, 3, full, 2, none, 3);
        stack('┼', sv, 3, full, 2, sv, 3);
        stack('╞', sv, 2, "...#####", 1, sv, 2, "...#####", 1, sv, 2);
        stack('╟', dv, 3, "..#..###", 2, dv, 3);
        stack('╚', dv, 2, "..#..###", 1, "..#.....", 2, "..######", 1, none, 2);
        stack('╔', none, 2, "..######", 1, "..#.....", 2, "..#..###", 1, dv, 2);
        stack('╩', dv, 2, "###..###", 1, none, 2, full, 1, none, 2);
        stack('╦', none, 2, full, 1, none, 2, "###..###", 1, dv, 2);
        stack('╠', dv, 2, "..#..###", 1, "..#.....", 2, "..#..###", 1, dv, 2);
        stack('═', none, 2, full, 1, none, 2, full, 1, none, 2);
        stack('╬', dv, 2, "###..###", 1, none, 2, "###..###", 1, dv, 2);
        stack('╧', sv, 2, full, 1, none, 2, full, 1, none, 2);
        stack('╨', dv, 3, full, 2, none, 3);
        stack('╤', none, 2, full, 1, none, 2, full, 1, sv, 2);
        stack('╥', none, 3, full, 2, dv, 3);
        stack('╙', dv, 3, "..######", 2, none, 3);
        stack('╘', sv, 2, "...#####", 1, sv, 2, "...#####", 1, none, 2);
        stack('╒', none, 2, "...#####", 1, sv, 2, "...#####", 1, sv, 2);
        stack('╓', none, 3, "..######", 2, dv, 3);
        stack('╫', dv, 3, full, 2, dv, 3);
        stack('╪', sv, 2, full, 1, sv, 2, full, 1, sv, 2);
        stack('┘', sv, 3, "#####...", 2, none, 3);
        stack('┌', none, 3, "...#####", 2, sv, 3);
    }

    // ------------------------------------------------------------------
    // Greek letters and mathematical symbols of 0xE0..0xFD
    // ------------------------------------------------------------------

    /**
     * Adds the Greek letters and math symbols. The superscripts 3 and 1 are not in code page 437,
     * but programs ported from Turbo C use them for exponents (for example x³).
     */
    private static void addGreekAndMath() {
        put('α', "........", "........", ".###.##.", "##.###..", "##..#...", "##.###..", ".###.##.", "........");
        put('ß', "..###...", ".##.##..", ".##.##..", ".####...", ".##.##..", ".##..##.", ".##.##..", ".##.....");
        put('Γ', "#######.", ".##..##.", ".##.....", ".##.....", ".##.....", ".##.....", "####....", "........");
        put('π', "........", "#######.", ".##.##..", ".##.##..", ".##.##..", ".##.##..", ".##.##..", "........");
        put('Σ', "#######.", "##...##.", ".##.....", "..##....", ".##.....", "##...##.", "#######.", "........");
        put('σ', "........", "........", ".######.", "##.##...", "##.##...", "##.##...", ".###....", "........");
        put('µ', "........", "........", ".##..##.", ".##..##.", ".##..##.", ".#####..", ".##.....", "##......");
        put('τ', "........", ".###.##.", "##.###..", "...##...", "...##...", "...##...", "...##...", "........");
        put('Φ', "######..", "..##....", ".####...", "##..##..", "##..##..", ".####...", "..##....", "######..");
        put('Θ', "..###...", ".##.##..", "##...##.", "#######.", "##...##.", ".##.##..", "..###...", "........");
        put('Ω', "..###...", ".##.##..", "##...##.", "##...##.", ".##.##..", ".##.##..", "###.###.", "........");
        put('δ', "...###..", "..##....", "...##...", ".#####..", "##..##..", "##..##..", ".####...", "........");
        put('∞', "........", "........", ".######.", "##.##.##", "##.##.##", ".######.", "........", "........");
        put('φ', ".....##.", "....##..", ".######.", "##.##.##", "##.##.##", ".######.", ".##.....", "##......");
        put('ε', "..####..", ".##.....", "##......", "#####...", "##......", ".##.....", "..####..", "........");
        put('∩', ".####...", "##..##..", "##..##..", "##..##..", "##..##..", "##..##..", "##..##..", "........");
        put('≡', "........", "######..", "........", "######..", "........", "######..", "........", "........");
        put('±', "..##....", "..##....", "######..", "..##....", "..##....", "........", "######..", "........");
        put('≥', ".##.....", "..##....", "...##...", "..##....", ".##.....", "........", "######..", "........");
        put('≤', "...##...", "..##....", ".##.....", "..##....", "...##...", "........", "######..", "........");
        put('⌠', "....###.", "...##.##", "...##.##", "...##...", "...##...", "...##...", "...##...", "...##...");
        put('⌡', "...##...", "...##...", "...##...", "...##...", "##.##...", "##.##...", ".###....", "........");
        put('÷', "..##....", "..##....", "........", "######..", "........", "..##....", "..##....", "........");
        put('≈', "........", ".###.##.", "##.###..", "........", ".###.##.", "##.###..", "........", "........");
        put('°', ".###....", "##.##...", "##.##...", ".###....", "........", "........", "........", "........");
        put('∙', "........", "........", "........", "...##...", "...##...", "........", "........", "........");
        put('·', "........", "........", "........", "...#....", "........", "........", "........", "........");
        put('√', "....####", "....##..", "....##..", "....##..", "###.##..", ".##.##..", "..####..", "...###..");
        put('ⁿ', "####....", "##.##...", "##.##...", "##.##...", "........", "........", "........", "........");
        put('²', ".###....", "...##...", "..##....", ".##.....", "#####...", "........", "........", "........");
        put('³', ".##.....", "#..#....", "..#.....", "#..#....", ".##.....", "........", "........", "........");
        put('¹', "..#.....", ".##.....", "..#.....", "..#.....", ".###....", "........", "........", "........");
    }

    // ------------------------------------------------------------------
    // Glyph construction
    // ------------------------------------------------------------------

    /**
     * Registers a glyph drawn with 8 rows of {@code '#'} and {@code '.'}.
     *
     * @param character character to process
     * @param rows rows to use
     */
    private static void put(char character, String... rows) {
        if (rows.length != SIZE) {
            throw new IllegalStateException(Constants.GLYPH_MESSAGE_PREFIX + character
                    + "' must have " + SIZE + Constants.ROWS_MESSAGE_SUFFIX);
        }
        int[] glyph = new int[SIZE];
        for (int y = 0; y < SIZE; y++) {
            glyph[y] = parseRow(character, rows[y]);
        }
        GLYPHS.put(character, glyph);
    }

    /**
     * Registers a glyph made of repeated rows: (row, repetitions) pairs,
     * for example {@code stack('┤', "...##...", 3, "#####...", 2, "...##...", 3)}.
     *
     * @param character character to process
     * @param rowsAndCounts pairs of row and number of repetitions
     */
    private static void stack(char character, Object... rowsAndCounts) {
        String[] rows = new String[SIZE];
        int y = 0;
        for (int i = 0; i < rowsAndCounts.length; i += 2) {
            String row = (String) rowsAndCounts[i];
            int count = (Integer) rowsAndCounts[i + 1];
            for (int n = 0; n < count; n++) {
                if (y >= SIZE) {
                    throw new IllegalStateException(Constants.GLYPH_MESSAGE_PREFIX + character
                            + "' has more than " + SIZE + Constants.ROWS_MESSAGE_SUFFIX);
                }
                rows[y++] = row;
            }
        }
        put(character, rows);
    }

    /**
     * Accented lowercase: the accent takes rows 0 and 1, above the body of the base letter.
     *
     * @param character character to process
     * @param base base letter
     * @param accent rows of the accent
     */
    private static void lower(char character, char base, String[] accent) {
        int[] glyph = BitmapFont.glyph(base).clone();
        glyph[0] = parseRow(character, accent[0]);
        glyph[1] = parseRow(character, accent[1]);
        GLYPHS.put(character, glyph);
    }

    /**
     * Accented capital: the accent takes row 0 and the base letter is
     * compacted into rows 1..6 (its middle row is omitted).
     *
     * @param character character to process
     * @param base base letter
     * @param accent rows of the accent
     */
    private static void upper(char character, char base, String accent) {
        int[] source = BitmapFont.glyph(base);
        int[] glyph = new int[SIZE];
        glyph[0] = parseRow(character, accent);
        int target = 1;
        for (int y = 0; y < SIZE - 1; y++) {
            if (y != 3) {
                glyph[target++] = source[y];
            }
        }
        GLYPHS.put(character, glyph);
    }

    /**
     * Letter with cedilla: the full base letter and the cedilla in row 7.
     *
     * @param character character to process
     * @param base base letter
     * @param mark rows of the cedilla
     */
    private static void cedilla(char character, char base, String mark) {
        int[] glyph = BitmapFont.glyph(base).clone();
        glyph[SIZE - 1] = parseRow(character, mark);
        GLYPHS.put(character, glyph);
    }

    /**
     * Converts a row of a glyph into bits.
     *
     * @param character character to process
     * @param row row index
     * @return the bits
     */
    private static int parseRow(char character, String row) {
        if (row.length() != SIZE) {
            throw new IllegalStateException(Constants.GLYPH_MESSAGE_PREFIX + character
                    + "' has a row that is not " + SIZE + " wide");
        }
        int bits = 0;
        for (int x = 0; x < SIZE; x++) {
            char pixel = row.charAt(x);
            if (pixel == ON) {
                bits |= 1 << x;
            } else if (pixel != OFF) {
                throw new IllegalStateException(Constants.GLYPH_MESSAGE_PREFIX + character
                        + "' has an invalid pixel: " + pixel);
            }
        }
        return bits;
    }
}
