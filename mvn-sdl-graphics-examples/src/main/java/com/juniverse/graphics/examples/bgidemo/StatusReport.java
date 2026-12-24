package com.juniverse.graphics.examples.bgidemo;

import com.juniverse.graphics.dto.FillSettingsDto;
import com.juniverse.graphics.dto.LineSettingsDto;
import com.juniverse.graphics.dto.TextSettingsDto;
import com.juniverse.graphics.dto.ViewportDto;
import com.juniverse.graphics.enums.HorizontalAlignment;
import com.juniverse.graphics.enums.VerticalAlignment;

import static com.juniverse.graphics.api.Bgi.getColor;
import static com.juniverse.graphics.api.Bgi.getDriverName;
import static com.juniverse.graphics.api.Bgi.getFillSettings;
import static com.juniverse.graphics.api.Bgi.getLineSettings;
import static com.juniverse.graphics.api.Bgi.getMaxX;
import static com.juniverse.graphics.api.Bgi.getMaxY;
import static com.juniverse.graphics.api.Bgi.getModeName;
import static com.juniverse.graphics.api.Bgi.getTextSettings;
import static com.juniverse.graphics.api.Bgi.getViewSettings;
import static com.juniverse.graphics.api.Bgi.getX;
import static com.juniverse.graphics.api.Bgi.getY;
import static com.juniverse.graphics.api.Bgi.setTextJustify;

/**
 * Report of the configuration after starting the graphics mode
 * (equivalent to {@code ReportStatus} of {@code BGIDEMO.C}).
 */
public final class StatusReport {

    /** Frame. */
    private final DemoFrame frame;

    /**
     * Creates a new {@code StatusReport}.
     *
     * @param frame shared frame of the demonstration
     */
    public StatusReport(DemoFrame frame) {
        this.frame = frame;
    }

    /** Shows the report of the current graphics settings. */
    public void run() {
        ViewportDto view = getViewSettings();
        LineSettingsDto line = getLineSettings();
        FillSettingsDto fill = getFillSettings();
        TextSettingsDto text = getTextSettings();

        int x = 10;
        int y = 4;
        frame.mainWindow("Status report after InitGraph");
        setTextJustify(HorizontalAlignment.LEFT, VerticalAlignment.TOP);

        String driver = getDriverName();
        String mode = getModeName(frame.graphMode());

        y = frame.print(x, y, "Graphics device    : %-20s (%d)", driver, frame.graphDriver());
        y = frame.print(x, y, "Graphics mode      : %-20s (%d)", mode, frame.graphMode());
        y = frame.print(x, y, "Screen resolution  : ( 0, 0, %d, %d )", getMaxX(), getMaxY());
        y = frame.print(x, y, "Current view port  : ( %d, %d, %d, %d )",
                view.left(), view.top(), view.right(), view.bottom());
        y = frame.print(x, y, "Clipping           : %s", view.clip() ? "ON" : "OFF");
        y = frame.print(x, y, "Current position   : ( %d, %d )", getX(), getY());
        y = frame.print(x, y, "Colors available   : %d", frame.maxColors());
        y = frame.print(x, y, "Current color      : %d", getColor());
        y = frame.print(x, y, "Line style         : %s", DemoFrame.LINE_STYLE_NAMES.get(line.style().ordinal()));
        y = frame.print(x, y, "Line thickness     : %d", line.thickness());
        y = frame.print(x, y, "Current fill style : %s", DemoFrame.FILL_STYLE_NAMES.get(fill.pattern().ordinal()));
        y = frame.print(x, y, "Current fill color : %d", fill.color());
        y = frame.print(x, y, "Current font       : %s", DemoFrame.FONT_NAMES.get(text.font().ordinal()));
        y = frame.print(x, y, "Text direction     : %s",
                DemoFrame.TEXT_DIRECTION_NAMES.get(text.direction().ordinal()));
        y = frame.print(x, y, "Character size     : %d", text.charSize());
        y = frame.print(x, y, "Horizontal justify : %s",
                DemoFrame.HORIZONTAL_JUSTIFY_NAMES.get(text.horizontal().ordinal()));
        frame.print(x, y, "Vertical justify   : %s", DemoFrame.VERTICAL_JUSTIFY_NAMES.get(text.vertical().ordinal()));

        frame.pause();
    }
}
