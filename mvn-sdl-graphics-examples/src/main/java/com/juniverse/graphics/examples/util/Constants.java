package com.juniverse.graphics.examples.util;

/** Texts used by more than one class or place of the examples. */
public final class Constants {

    /** Name of the Columns game. */
    public static final String COLUMNS_TITLE = "Columns";
    /** Log message when a menu window cannot be opened. */
    public static final String MENU_OPEN_FAILED_LOG = "Could not open the menu: {}";
    /** Log message for a key that is not a menu option. */
    public static final String MENU_KEY_IGNORED_LOG = "Ignored key in menu: {}";
    /** Title of the examples. */
    public static final String APP_TITLE = "SDL Graphics";
    /** Start of the footer of a numbered menu. */
    public static final String PRESS_NUMBER_PREFIX = "Press 1-";
    /** Status line of the demonstration pause. */
    public static final String ESC_OR_KEY_HINT = "Esc aborts or press a key...";
    /** Status line between demo screens. */
    public static final String CONTINUE_OR_ABORT_HINT = "Press any key to continue, ESC to Abort";
    /** Status line of the animated demos. */
    public static final String STOP_ANIMATION_HINT = "ESC Aborts - Press a Key to stop";
    /** Label of a quarter slice. */
    public static final String QUARTER_LABEL = "25 %";
    /** Name of the centered justification, as BgiDemo shows it. */
    public static final String CENTER_TEXT_LABEL = "CenterText";
    /** Log message of a graphics error. */
    public static final String GRAPHICS_ERROR_LOG = "Graphics error: {}";
    /** Invitation to continue. */
    public static final String PRESS_KEY_TO_CONTINUE = "Press a key to continue...";
    /** Sample text written vertically. */
    public static final String VERTICAL_LABEL = "Vertical";
    /** Title of the mode demo. */
    public static final String MODE_DEMO_TITLE = "SetGraphMode / RestoreCRTMode demo";
    /** Properties key of the level. */
    public static final String LEVEL_KEY = "level";
    /** Properties key of the speed. */
    public static final String SPEED_KEY = "speed";
    /** Properties key of the player name. */
    public static final String NAME_KEY = "name";
    /** Start of the properties keys of the best scores. */
    public static final String TOP_KEY_PREFIX = "top.";
    /** End of the properties key of a score name. */
    public static final String NAME_KEY_SUFFIX = ".name";
    /** End of the properties key of a score. */
    public static final String POINTS_KEY_SUFFIX = ".points";
    /** Label of the pause button. */
    public static final String PAUSE_LABEL = "Pause";
    /** Label of the exit option. */
    public static final String EXIT_LABEL = "Exit";
    /** First word of the game over banner. */
    public static final String GAME_WORD = "Game";
    /** Second word of the game over banner. */
    public static final String OVER_WORD = "Over";
    /** Label of the speed. */
    public static final String SPEED_LABEL = "Speed:";
    /** Label and title of the options. */
    public static final String OPTIONS_LABEL = "Options";
    /** Label of the accept button. */
    public static final String ACCEPT_LABEL = "Accept";
    /** Label of the back button. */
    public static final String BACK_LABEL = "Back";
    /** Format of a color number. */
    public static final String COLOR_FORMAT = "Color: %d";
    /** Format of the palette size. */
    public static final String PALETTE_SIZE_FORMAT = "The palette has %d modifiable entries.";
    /** Start of the window titles. */
    public static final String WINDOW_TITLE_PREFIX = "SDL Graphics - ";
    /** Format of a pair of coordinates. */
    public static final String COORDINATES_FORMAT = " (%d, %d)";
    /** Log message of a sample that did not finish. */
    public static final String SAMPLE_ENDED_EARLY_LOG = "Sample {} ended early: {}";
    /** Start of the message of a graphics error. */
    public static final String GRAPHICS_ERROR_PREFIX = "Graphics error: ";
    /** Message of a sample ended with ESC. */
    public static final String SAMPLE_ABORTED_MESSAGE = "Sample aborted with ESC";
    /** Invitation to end a sample. */
    public static final String PRESS_KEY_TO_QUIT = "Press any key to quit:";
    /** Mark of the origin of the full screen. */
    public static final String DEFAULT_VIEWPORT_ORIGIN = "* <-- (0, 0) in default viewport";
    /** Mark of the origin of a viewport. */
    public static final String SMALLER_VIEWPORT_ORIGIN = "* <-- (0, 0) in smaller viewport";
    /** Text drawn on page 1. */
    public static final String PAGE_ONE_MESSAGE = "This is page #1:";
    /** Invitation to halt a sample. */
    public static final String PRESS_KEY_TO_HALT = "Press any key to halt:";
    /** Invitation to show page 1. */
    public static final String PRESS_KEY_TO_VIEW_PAGE_ONE = "Press any key to view page #1:";
    /** Format of a page number. */
    public static final String PAGE_NUMBER_FORMAT = "This is page #%d:";
    /** Format of a marked point. */
    public static final String MARKED_POINT_FORMAT = "*- (%d, %d)";
    /** Name of the centered justification constant. */
    public static final String CENTER_TEXT_NAME = "CENTER_TEXT";
    /** Start of the message of a character size. */
    public static final String SIZE_PREFIX = "Size: ";
    /** Format of a number with three decimals. */
    public static final String THREE_DECIMALS_FORMAT = "%1.3f";

    /** Utility class: it is not instantiated. */
    private Constants() {
    }
}
