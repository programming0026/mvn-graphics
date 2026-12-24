package com.juniverse.graphics;

import com.juniverse.graphics.dto.RectDto;
import com.juniverse.graphics.enums.MouseButton;
import com.juniverse.graphics.enums.MouseEventKind;
import com.juniverse.graphics.image.BgiImage;
import com.juniverse.graphics.style.PatternMask;
import com.juniverse.graphics.text.TextMask;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Tests of the small value types of the library. */
public class ValueTypesTest {

    /** Each button maps to its own press, release and double click events. */
    @Test
    public void mouseEventKindsMapButtonsAndCodes() {
        assertEquals(MouseEventKind.RIGHT_BUTTON_DOWN, MouseEventKind.down(MouseButton.RIGHT));
        assertEquals(MouseEventKind.MIDDLE_BUTTON_DOWN, MouseEventKind.down(MouseButton.MIDDLE));
        assertEquals(MouseEventKind.LEFT_BUTTON_UP, MouseEventKind.up(MouseButton.LEFT));
        assertEquals(MouseEventKind.RIGHT_BUTTON_UP, MouseEventKind.up(MouseButton.RIGHT));
        assertEquals(MouseEventKind.MIDDLE_BUTTON_UP, MouseEventKind.up(MouseButton.MIDDLE));
        assertEquals(MouseEventKind.RIGHT_BUTTON_DOUBLE_CLICK, MouseEventKind.doubleClick(MouseButton.RIGHT));
        assertEquals(MouseEventKind.MIDDLE_BUTTON_DOUBLE_CLICK, MouseEventKind.doubleClick(MouseButton.MIDDLE));
        for (MouseEventKind kind : MouseEventKind.values()) {
            assertEquals(kind, MouseEventKind.fromCode(kind.code()));
        }
        assertThrows(IllegalArgumentException.class, () -> MouseEventKind.fromCode(1));
    }

    /** Masks compare by content and reject a wrong number of rows. */
    @Test
    public void patternMasksCompareByContent() {
        PatternMask mask = PatternMask.of(0x80, 0, 0, 0, 0, 0, 0, 0);
        PatternMask same = PatternMask.of(0x180, 0, 0, 0, 0, 0, 0, 0);

        assertEquals(mask, same);
        assertEquals(mask.hashCode(), same.hashCode());
        assertNotEquals(mask, PatternMask.of(0, 0, 0, 0, 0, 0, 0, 0));
        assertTrue(mask.isSet(8, 8));
        assertFalse(mask.isSet(1, 0));
        assertTrue(mask.toString().startsWith("PatternMask["));
        assertThrows(IllegalArgumentException.class, () -> PatternMask.of(1, 2));
    }

    /** Images validate their size and scale with the nearest neighbor. */
    @Test
    public void imagesScaleAndValidateTheirSize() {
        BgiImage image = new BgiImage(2, 1, new int[]{1, 2});

        assertSame(image, image.scaledTo(2, 1));
        assertArrayEquals(new int[]{1, 1, 2, 2}, image.scaledTo(4, 1).pixels());
        assertEquals(2, image.pixel(1, 0));
        assertThrows(IllegalArgumentException.class, () -> new BgiImage(0, 1, new int[0]));
        assertThrows(IllegalArgumentException.class, () -> new BgiImage(1, 0, new int[0]));
        assertThrows(IllegalArgumentException.class, () -> new BgiImage(2, 2, new int[1]));
    }

    /** Rectangles work with their corners in any order. */
    @Test
    public void rectanglesAcceptCornersInAnyOrder() {
        RectDto box = new RectDto(10, 20, 4, 8);

        assertEquals(new RectDto(4, 8, 10, 20), box.normalized());
        assertEquals(7, box.width());
        assertEquals(13, box.height());
        assertTrue(box.contains(4, 8));
        assertFalse(box.contains(3, 8));
        assertFalse(box.contains(11, 8));
        assertFalse(box.contains(4, 7));
        assertFalse(box.contains(4, 21));
    }

    /** Masks rotate for vertical text and reject inconsistent sizes. */
    @Test
    public void textMasksRotateCounterClockwise() {
        TextMask rotated = new TextMask(2, 1, new boolean[]{true, false}).rotateCounterClockwise();

        assertEquals(1, rotated.width());
        assertEquals(2, rotated.height());
        assertTrue(rotated.isSet(0, 1));
        assertFalse(rotated.isSet(0, 0));
        assertEquals(0, TextMask.empty(8).width());
        assertThrows(IllegalArgumentException.class, () -> new TextMask(-1, 1, new boolean[0]));
        assertThrows(IllegalArgumentException.class, () -> new TextMask(1, -1, new boolean[0]));
        assertThrows(IllegalArgumentException.class, () -> new TextMask(2, 2, new boolean[1]));
    }
}
