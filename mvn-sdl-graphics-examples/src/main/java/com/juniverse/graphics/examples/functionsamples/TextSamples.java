package com.juniverse.graphics.examples.functionsamples;

import com.juniverse.graphics.dto.TextSettingsDto;
import com.juniverse.graphics.enums.FontName;
import com.juniverse.graphics.enums.HorizontalAlignment;
import com.juniverse.graphics.enums.TextDirection;
import com.juniverse.graphics.enums.VerticalAlignment;
import com.juniverse.graphics.examples.util.Constants;
import com.juniverse.graphics.examples.util.FunctionNames;
import com.juniverse.graphics.exception.FontLoadException;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static com.juniverse.graphics.api.Bgi.clearDevice;
import static com.juniverse.graphics.api.Bgi.getTextSettings;
import static com.juniverse.graphics.api.Bgi.installUserFont;
import static com.juniverse.graphics.api.Bgi.line;
import static com.juniverse.graphics.api.Bgi.moveTo;
import static com.juniverse.graphics.api.Bgi.outText;
import static com.juniverse.graphics.api.Bgi.outTextXY;
import static com.juniverse.graphics.api.Bgi.setTextJustify;
import static com.juniverse.graphics.api.Bgi.setTextStyle;
import static com.juniverse.graphics.api.Bgi.setUserCharSize;
import static com.juniverse.graphics.api.Bgi.textHeight;
import static com.juniverse.graphics.api.Bgi.textWidth;

/**
 * Ports of the SDL_bgi test programs about text: {@code outtext}, {@code outtextxy},
 * {@code settextjustify}, {@code settextstyle}, {@code gettextsettings}, {@code setusercharsize},
 * {@code textheight}, {@code textwidth} and {@code installuserfont}.
 */
public final class TextSamples {

    /** System property with the path of the {@code .CHR} file that {@code installuserfont} loads. */
    public static final String USER_FONT_PROPERTY = "bgi.userfont";
    /** Default user font. */
    private static final String DEFAULT_USER_FONT = "USER.CHR";

    /** Style names. */
    private static final List<String> STYLE_NAMES = List.of("DEFAULT font", "TRIPLEX font", "SMALL font",
            "SANS SERIF font", "GOTHIC font", "SCRIPT font", "SIMPLEX font", "TRIPLEX SCRIPT font",
            "COMPLEX font", "EUROPEAN font", "BOLD font");
    /** Font names. */
    private static final List<String> FONT_NAMES = List.of("DEFAULT_FONT", "TRIPLEX_FONT", "SMALL_FONT",
            "SANS_SERIF_FONT", "GOTHIC_FONT", "SCRIPT_FONT", "SIMPLEX_FONT", "TRIPLEX_SCRIPT_FONT",
            "COMPLEX_FONT", "EUROPEAN_FONT", "BOLD_FONT", "USER_FONT");
    /** Direction names. */
    private static final List<String> DIRECTION_NAMES = List.of("HORIZ_DIR", "VERT_DIR");
    /** Horizontal names. */
    private static final List<String> HORIZONTAL_NAMES = List.of("LEFT_TEXT", Constants.CENTER_TEXT_NAME, "RIGHT_TEXT");
    /** Vertical names. */
    private static final List<String> VERTICAL_NAMES = List.of("BOTTOM_TEXT", Constants.CENTER_TEXT_NAME, "TOP_TEXT");

    /** Shows how to use {@code outtext}. */
    public void outTextSample() {
        SampleRunner.run(FunctionNames.OUTTEXT, s -> {
            moveTo(s.midX(), s.midY());
            outText("This ");
            outText("is ");
            outText("a ");
            outText("test.");
            s.waitKey();
        });
    }

    /** Shows how to use {@code outtextxy}. */
    public void outTextXYSample() {
        SampleRunner.run(FunctionNames.OUTTEXTXY, s -> {
            outTextXY(s.midX(), s.midY(), "This is a test.");
            s.waitKey();
        });
    }

    /** Shows how to use {@code settextjustify}. */
    public void setTextJustifySample() {
        SampleRunner.run(FunctionNames.SETTEXTJUSTIFY, s -> {
            for (HorizontalAlignment horizontal : HorizontalAlignment.values()) {
                for (VerticalAlignment vertical : VerticalAlignment.values()) {
                    clearDevice();
                    setTextJustify(horizontal, vertical);
                    line(s.midX() - 4, s.midY(), s.midX() + 4, s.midY());
                    line(s.midX(), s.midY() - 4, s.midX(), s.midY() + 4);
                    s.print(s.midX(), s.midY(), "%s  %s", HORIZONTAL_NAMES.get(horizontal.ordinal()),
                            VERTICAL_NAMES.get(vertical.ordinal()));
                    s.waitKey();
                }
            }
        });
    }

    /** Shows how to use {@code settextstyle}. */
    public void setTextStyleSample() {
        SampleRunner.run(FunctionNames.SETTEXTSTYLE, s -> {
            s.centerText();
            int size = 1;
            for (FontName font : FontName.bgiFonts()) {
                clearDevice();
                if (font == FontName.TRIPLEX) {
                    size = 4;
                }
                setTextStyle(font, TextDirection.HORIZONTAL, size);
                outTextXY(s.midX(), s.midY(), STYLE_NAMES.get(font.ordinal()));
                s.waitKey();
            }
        });
    }

    /** Shows how to use {@code gettextsettings}. */
    public void getTextSettingsSample() {
        SampleRunner.run(FunctionNames.GETTEXTSETTINGS, s -> {
            TextSettingsDto info = getTextSettings();
            int height = s.lineHeight();
            s.centerText();
            s.print(s.midX(), s.midY(), "%s is the text style.", FONT_NAMES.get(info.font().ordinal()));
            s.print(s.midX(), s.midY() + 2 * height, "%s is the text direction.",
                    DIRECTION_NAMES.get(info.direction().ordinal()));
            s.print(s.midX(), s.midY() + 4 * height, "%d is the text size.", info.charSize());
            s.print(s.midX(), s.midY() + 6 * height, "%s is the horizontal justification.",
                    HORIZONTAL_NAMES.get(info.horizontal().ordinal()));
            s.print(s.midX(), s.midY() + 8 * height, "%s is the vertical justification.",
                    VERTICAL_NAMES.get(info.vertical().ordinal()));
            s.waitKey();
        });
    }

    /** Shows how to use {@code setusercharsize}. */
    public void setUserCharSizeSample() {
        SampleRunner.run(FunctionNames.SETUSERCHARSIZE, s -> {
            setTextStyle(FontName.TRIPLEX, TextDirection.HORIZONTAL, 4);
            moveTo(0, s.maxY() / 2);
            outText("Norm ");
            setUserCharSize(1, 3, 1, 1);
            outText("Short ");
            setUserCharSize(3, 1, 1, 1);
            outText("Wide");
            s.waitKey();
        });
    }

    /** Shows how to use {@code textheight}. */
    public void textHeightSample() {
        SampleRunner.run(FunctionNames.TEXTHEIGHT, s -> {
            int y = 0;
            for (int size = 1; size < 11; size++) {
                setTextStyle(FontName.TRIPLEX, TextDirection.HORIZONTAL, size);
                String message = Constants.SIZE_PREFIX + size;
                outTextXY(1, y, message);
                y += textHeight(message);
            }
            s.waitKey();
        });
    }

    /** Shows how to use {@code textwidth}. */
    public void textWidthSample() {
        SampleRunner.run(FunctionNames.TEXTWIDTH, s -> {
            int x = 0;
            int y = s.maxY() / 2;
            setTextJustify(HorizontalAlignment.LEFT, VerticalAlignment.CENTER);
            for (int size = 1; size < 11; size++) {
                setTextStyle(FontName.TRIPLEX, TextDirection.HORIZONTAL, size);
                String message = Constants.SIZE_PREFIX + size;
                outTextXY(x, y, message);
                x += textWidth(message);
            }
            s.waitKey();
        });
    }

    /**
     * Loads a Borland {@code .CHR} font from {@code USER.CHR} in the working directory (or from the
     * path in the system property {@value #USER_FONT_PROPERTY}). Without the file it only explains it.
     */
    public void installUserFontSample() {
        SampleRunner.run(FunctionNames.INSTALLUSERFONT, s -> {
            Path file = Path.of(System.getProperty(USER_FONT_PROPERTY, DEFAULT_USER_FONT));
            if (!Files.isRegularFile(file)) {
                explainMissingFont(s, file);
                return;
            }
            try {
                int userFont = installUserFont(file.toString());
                setTextStyle(userFont, TextDirection.HORIZONTAL, 4);
                outTextXY(s.midX(), s.midY(), "Testing!");
            } catch (FontLoadException e) {
                s.centerText();
                outTextXY(s.midX(), s.midY(), e.getMessage());
            }
            s.waitKey();
        });
    }

    /**
     * Tells the user that the font file was not found.
     *
     * @param s screen of the sample
     * @param file file to use
     */
    private static void explainMissingFont(SampleScreen s, Path file) {
        s.centerText();
        int height = s.lineHeight();
        s.print(s.midX(), s.midY() - height, "Font file not found: %s", file);
        outTextXY(s.midX(), s.midY() + height, "Put a Borland .CHR file named USER.CHR in the working");
        s.print(s.midX(), s.midY() + 3 * height, "directory, or use -D%s=<path>.", USER_FONT_PROPERTY);
        s.waitKey();
    }
}
