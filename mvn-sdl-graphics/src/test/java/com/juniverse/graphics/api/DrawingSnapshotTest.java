package com.juniverse.graphics.api;

import com.juniverse.graphics.enums.BgiColor;
import com.juniverse.graphics.enums.FillPattern;
import com.juniverse.graphics.enums.FontName;
import com.juniverse.graphics.enums.HorizontalAlignment;
import com.juniverse.graphics.enums.LineStyle;
import com.juniverse.graphics.enums.RasterOperation;
import com.juniverse.graphics.enums.TextDirection;
import com.juniverse.graphics.enums.VerticalAlignment;
import com.juniverse.graphics.image.BgiImage;
import com.juniverse.graphics.image.ImageIoFileStore;
import com.juniverse.graphics.testing.FakePlatform;
import com.juniverse.graphics.text.FontRoutingRasterizer;
import com.juniverse.graphics.window.WindowManager;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;
import java.util.zip.CRC32;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Pins the exact pixels of every drawing operation, so that any change in a rasterization
 * algorithm is noticed. The expected values are the checksums of the current behavior.
 */
public class DrawingSnapshotTest {

    /** Width of the snapshot window. */
    private static final int WIDTH = 200;
    /** Height of the snapshot window. */
    private static final int HEIGHT = 150;

    /** Expected checksum of each scene. */
    private static final Map<String, Long> EXPECTED = new LinkedHashMap<>();
    static {
        String[] checksums = {
            "line=2311820926", "thickDashed=2559433237", "userPattern=707142579", "relative=4250731150",
            "circle=2592775446", "arc=2229453353", "thickEllipse=2758389380", "arcCoordinates=3989842938",
            "bar=3040788553", "bar3dTop=4182502932", "bar3dOpen=56449321", "fillEllipse=923004339",
            "pieSlice=1077419628", "sector=257294392", "fillPoly=3835475476", "floodFill=1899421825",
            "bitmapText=3598604398", "verticalText=106411697", "strokeText=2352252003",
            "scaledStroke=2732697483", "viewport=2830166575", "unclippedViewport=285316733",
            "clearViewport=860629913", "clearDevice=1995909148", "xor=2507771783", "images=2859740295"};
        for (String entry : checksums) {
            String[] parts = entry.split("=");
            EXPECTED.put(parts[0], Long.valueOf(parts[1]));
        }
    }

    /** Every operation draws the same pixels as before and refreshes the screen. */
    @Test
    public void everyOperationKeepsItsPixelsAndRefreshesTheScreen() {
        FakePlatform platform = new FakePlatform();
        AtomicLong nanos = new AtomicLong();
        Bgi.configure(new WindowManager(() -> platform, FontRoutingRasterizer.standard(), new ImageIoFileStore(),
                () -> { }, () -> nanos.addAndGet(1_000_000_000L)));

        Map<String, Long> actual = new LinkedHashMap<>();
        List<String> stale = new ArrayList<>();
        scenes().forEach((name, scene) -> {
            Bgi.initWindow(WIDTH, HEIGHT);
            Bgi.setColor(BgiColor.WHITE);
            Bgi.setFillStyle(FillPattern.SLASH, BgiColor.GREEN);
            int before = platform.displays().get(platform.displays().size() - 1).presentCount();
            scene.run();
            if (platform.displays().get(platform.displays().size() - 1).presentCount() == before) {
                stale.add(name);
            }
            actual.put(name, checksum());
            Bgi.closeGraph();
        });

        assertEquals(List.of(), stale, "operations that did not refresh the screen");
        assertEquals(EXPECTED, actual);
    }

    /**
     * Checksum of the color codes of the whole window.
     *
     * @return the checksum
     */
    private static long checksum() {
        CRC32 crc = new CRC32();
        for (int y = 0; y < HEIGHT; y++) {
            for (int x = 0; x < WIDTH; x++) {
                int color = Bgi.getPixel(x, y);
                crc.update(color);
                crc.update(color >>> 8);
                crc.update(color >>> 16);
                crc.update(color >>> 24);
            }
        }
        return crc.getValue();
    }

    /**
     * Scenes to draw, one per operation.
     *
     * @return the scenes by name
     */
    private static Map<String, Runnable> scenes() {
        Map<String, Runnable> scenes = new LinkedHashMap<>();
        addLines(scenes);
        addShapes(scenes);
        addFills(scenes);
        addTexts(scenes);
        addScreenAndImages(scenes);
        return scenes;
    }

    /**
     * Adds the line scenes.
     *
     * @param scenes scenes to extend
     */
    private static void addLines(Map<String, Runnable> scenes) {
        scenes.put("line", () -> {
            Bgi.line(3, 5, 180, 71);
            Bgi.line(20, 140, 41, 8);
            Bgi.line(-30, -20, 230, 170);
        });
        scenes.put("thickDashed", () -> {
            Bgi.setLineStyle(LineStyle.DASHED, 0, Bgi.THICK_WIDTH);
            Bgi.line(10, 20, 190, 30);
            Bgi.line(30, 10, 45, 140);
            Bgi.circle(100, 75, 50);
        });
        scenes.put("userPattern", () -> {
            Bgi.setLineStyle(LineStyle.USER_BIT, 0xF00F, Bgi.NORM_WIDTH);
            Bgi.rectangle(10, 10, 150, 100);
            Bgi.drawPoly(5, 140, 60, 110, 120, 145, 180, 60);
        });
        scenes.put("relative", () -> {
            Bgi.moveTo(10, 10);
            Bgi.lineTo(90, 40);
            Bgi.lineRel(-20, 60);
            Bgi.moveRel(50, -10);
            Bgi.lineRel(40, 20);
        });
    }

    /**
     * Adds the outline scenes.
     *
     * @param scenes scenes to extend
     */
    private static void addShapes(Map<String, Runnable> scenes) {
        scenes.put("circle", () -> Bgi.circle(100, 75, 61));
        scenes.put("arc", () -> Bgi.arc(100, 75, 300, 45, 55));
        scenes.put("thickEllipse", () -> {
            Bgi.setLineStyle(LineStyle.SOLID, 0, Bgi.THICK_WIDTH);
            Bgi.ellipse(100, 75, 20, 250, 80, 40);
        });
        scenes.put("arcCoordinates", () -> {
            Bgi.arc(100, 75, 30, 130, 50);
            var arc = Bgi.getArcCoords();
            Bgi.line(arc.x(), arc.y(), arc.xStart(), arc.yStart());
            Bgi.line(arc.x(), arc.y(), arc.xEnd(), arc.yEnd());
        });
    }

    /**
     * Adds the filled scenes.
     *
     * @param scenes scenes to extend
     */
    private static void addFills(Map<String, Runnable> scenes) {
        scenes.put("bar", () -> Bgi.bar(150, 90, 20, 15));
        scenes.put("bar3dTop", () -> Bgi.bar3d(30, 50, 110, 130, 25, true));
        scenes.put("bar3dOpen", () -> Bgi.bar3d(110, 130, 30, 50, 25, false));
        scenes.put("fillEllipse", () -> Bgi.fillEllipse(100, 75, 70, 45));
        scenes.put("pieSlice", () -> Bgi.pieSlice(100, 75, 20, 140, 60));
        scenes.put("sector", () -> Bgi.sector(100, 75, 200, 340, 80, 40));
        scenes.put("fillPoly", () -> Bgi.fillPoly(20, 20, 180, 40, 90, 70, 160, 140, 30, 110));
        scenes.put("floodFill", () -> {
            Bgi.circle(100, 75, 60);
            Bgi.rectangle(80, 55, 120, 95);
            Bgi.floodFill(50, 75, BgiColor.WHITE);
        });
    }

    /**
     * Adds the text scenes.
     *
     * @param scenes scenes to extend
     */
    private static void addTexts(Map<String, Runnable> scenes) {
        scenes.put("bitmapText", () -> {
            Bgi.setTextStyle(FontName.DEFAULT, TextDirection.HORIZONTAL, 2);
            Bgi.moveTo(5, 10);
            Bgi.outText("Ab");
            Bgi.outText("cd");
            Bgi.setTextJustify(HorizontalAlignment.CENTER, VerticalAlignment.CENTER);
            Bgi.outTextXY(100, 75, "Center");
            Bgi.setTextJustify(HorizontalAlignment.RIGHT, VerticalAlignment.BOTTOM);
            Bgi.outTextXY(195, 145, "End");
        });
        scenes.put("verticalText", () -> {
            Bgi.setTextStyle(FontName.DEFAULT, TextDirection.VERTICAL, 2);
            Bgi.outTextXY(40, 120, "Up");
            Bgi.moveTo(100, 140);
            Bgi.outText("On");
            Bgi.outText("Top");
        });
        scenes.put("strokeText", () -> {
            Bgi.setTextStyle(FontName.TRIPLEX, TextDirection.HORIZONTAL, 4);
            Bgi.outTextXY(5, 5, "Wg@");
            Bgi.setTextStyle(FontName.GOTHIC, TextDirection.VERTICAL, 2);
            Bgi.outTextXY(150, 140, "Aq");
        });
        scenes.put("scaledStroke", () -> {
            Bgi.setTextStyle(FontName.SIMPLEX, TextDirection.HORIZONTAL, Bgi.USER_CHAR_SIZE);
            Bgi.setUserCharSize(3, 2, 5, 3);
            Bgi.outTextXY(5, 20, "Size é€");
            Bgi.outTextXY(5, 90, String.valueOf(Bgi.textWidth("Size")));
        });
    }

    /**
     * Adds the scenes about pages, viewports, clearing and images.
     *
     * @param scenes scenes to extend
     */
    private static void addScreenAndImages(Map<String, Runnable> scenes) {
        scenes.put("viewport", () -> {
            Bgi.setViewport(40, 30, 120, 90, true);
            Bgi.line(-10, -10, 150, 100);
            Bgi.circle(40, 30, 50);
            Bgi.floodFill(2, 40, BgiColor.WHITE);
        });
        scenes.put("unclippedViewport", () -> {
            Bgi.setViewport(40, 30, 120, 90, false);
            Bgi.line(-10, -10, 150, 100);
        });
        scenes.put("clearViewport", () -> {
            Bgi.bar(0, 0, 199, 149);
            Bgi.setViewport(40, 30, 120, 90, true);
            Bgi.clearViewport();
        });
        scenes.put("clearDevice", () -> {
            Bgi.bar(0, 0, 199, 149);
            Bgi.setBkColor(BgiColor.BLUE);
            Bgi.moveTo(30, 30);
            Bgi.clearDevice();
            Bgi.lineRel(20, 20);
        });
        scenes.put("xor", () -> {
            Bgi.bar(20, 20, 100, 100);
            Bgi.setWriteMode(RasterOperation.XOR);
            Bgi.line(0, 0, 150, 140);
            Bgi.rectangle(60, 60, 160, 130);
        });
        scenes.put("images", () -> {
            Bgi.bar(0, 0, 40, 30);
            BgiImage image = Bgi.getImage(0, 0, 49, 39);
            Bgi.putImage(60, 40, image, RasterOperation.COPY);
            Bgi.putImage(80, 55, image, RasterOperation.XOR);
            Bgi.putImage(175, 130, image, RasterOperation.OR);
            Bgi.putImage(10, 80, image, RasterOperation.NOT);
        });
    }
}
