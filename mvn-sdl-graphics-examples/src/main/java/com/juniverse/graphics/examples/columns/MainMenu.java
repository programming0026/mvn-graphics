package com.juniverse.graphics.examples.columns;

import com.juniverse.graphics.enums.BgiColor;
import com.juniverse.graphics.examples.dto.GameOptionsDto;
import com.juniverse.graphics.examples.dto.ScoreEntryDto;

import com.juniverse.graphics.examples.util.Constants;
import java.util.Random;

import static com.juniverse.graphics.api.Bgi.clearDevice;
import static com.juniverse.graphics.api.Bgi.delay;
import static com.juniverse.graphics.api.Bgi.setBkColor;

/**
 * Main menu of Columns ({@code menu}, {@code teclas} and {@code ayuda} of the original):
 * new game, options, player name and exit.
 */
public final class MainMenu {

    /** Labels. */
    private static final String[] LABELS = {"New game", Constants.OPTIONS_LABEL, "Player name", Constants.EXIT_LABEL};
    /** Quick help. */
    private static final String[][] QUICK_HELP = {
            {"Starts a", "new game"},
            {"Choose the", "difficulty and", "the speed"},
            {"Type the name", "of the player"},
            {"Leaves the", "game"}};

    /** Button left. */
    private static final int BUTTON_LEFT = 50;
    /** Button right. */
    private static final int BUTTON_RIGHT = 180;
    /** First button top. */
    private static final int FIRST_BUTTON_TOP = 100;
    /** Button step. */
    private static final int BUTTON_STEP = 50;
    /** Button height. */
    private static final int BUTTON_HEIGHT = 25;

    /** Store. */
    private final ColumnsStore store;
    /** Random. */
    private final Random random;

    /**
     * Creates a new {@code MainMenu}.
     *
     * @param store the store
     * @param random the random
     */
    public MainMenu(ColumnsStore store, Random random) {
        this.store = store;
        this.random = random;
    }

    /** Shows the menu until the player chooses Exit or presses ESC. */
    public void run() {
        int selected = 0;
        drawAll();
        while (true) {
            drawSelection(selected, BgiColor.DARK_GRAY);
            drawQuickHelp(selected);
            int key = Keys.read();
            drawSelection(selected, BgiColor.LIGHT_GRAY);
            if (key == Keys.ESC) {
                return;
            }
            if (key == Keys.UP) {
                selected = (selected + LABELS.length - 1) % LABELS.length;
            } else if (key == Keys.DOWN) {
                selected = (selected + 1) % LABELS.length;
            } else if (key == Keys.ENTER) {
                clickButton(selected);
                if (selected == LABELS.length - 1) {
                    return;
                }
                activate(selected);
                drawAll();
            }
        }
    }

    /**
     * Executes the selected menu item.
     *
     * @param item index of the menu item
     */
    private void activate(int item) {
        GameOptionsDto options = store.loadOptions();
        switch (item) {
            case 0 -> playGame(options);
            case 1 -> store.saveOptions(new OptionsDialog().show(options));
            case 2 -> store.saveOptions(new GameOptionsDto(options.level(), options.speed(),
                    new NameDialog().show(options.playerName())));
            default -> throw new IllegalArgumentException("Unknown menu item: " + item);
        }
    }

    /**
     * Plays one game with the options.
     *
     * @param options options to apply
     */
    private void playGame(GameOptionsDto options) {
        TopTen topTen = store.loadTopTen();
        int points = new GameScreen(options, topTen, random).play();
        if (topTen.qualifies(points)) {
            store.saveTopTen(topTen.with(new ScoreEntryDto(options.playerName(), points)));
        }
    }

    /** Draws the all. */
    private void drawAll() {
        setBkColor(BgiColor.LIGHT_GRAY);
        clearDevice();
        Widgets.titleBar(1, 1, 638, 13, "Main menu");
        for (int i = 0; i < LABELS.length; i++) {
            drawButton(i, false);
        }
        drawKeysHelp();
        Widgets.text(2, 460, Constants.APP_TITLE, BgiColor.GREEN, 1);
    }

    /**
     * Draws the button.
     *
     * @param item index of the menu item
     * @param pressed whether it is pressed
     */
    private void drawButton(int item, boolean pressed) {
        int top = FIRST_BUTTON_TOP + item * BUTTON_STEP;
        Widgets.button(BUTTON_LEFT, top, BUTTON_RIGHT, top + BUTTON_HEIGHT, LABELS[item], BgiColor.RED, pressed);
    }

    /**
     * Animates a click on the button.
     *
     * @param item index of the menu item
     */
    private void clickButton(int item) {
        drawButton(item, true);
        delay(200);
        drawButton(item, false);
    }

    /**
     * Draws the selection.
     *
     * @param item index of the menu item
     * @param color color to use
     */
    private void drawSelection(int item, BgiColor color) {
        int top = FIRST_BUTTON_TOP + item * BUTTON_STEP;
        Widgets.selection(BUTTON_LEFT + 2, top + 2, BUTTON_RIGHT - 2, top + BUTTON_HEIGHT - 2, color);
    }

    /** Fixed panel that explains the keys. */
    private void drawKeysHelp() {
        Widgets.sunkenBox(500, 20, 635, 250, BgiColor.BLACK);
        Widgets.button(502, 22, 633, 50, "Help", BgiColor.YELLOW, false);
        Widgets.text(504, 70, "To move:", BgiColor.RED, 1);
        Widgets.text(504, 90, "UP    Up", BgiColor.WHITE, 1);
        Widgets.text(504, 105, "LEFT  Left", BgiColor.WHITE, 1);
        Widgets.text(504, 120, "RIGHT Right", BgiColor.WHITE, 1);
        Widgets.text(504, 135, "DOWN  Down", BgiColor.WHITE, 1);
        Widgets.text(504, 165, "To select:", BgiColor.RED, 1);
        Widgets.text(504, 185, "Enter", BgiColor.WHITE, 1);
        Widgets.text(504, 215, "In game:", BgiColor.RED, 1);
        Widgets.text(504, 230, "Up rotates", BgiColor.WHITE, 1);
    }

    /**
     * Panel with a short description of the selected item.
     *
     * @param item index of the menu item
     */
    private void drawQuickHelp(int item) {
        Widgets.sunkenBox(500, 252, 635, 350, BgiColor.BLACK);
        Widgets.button(502, 254, 633, 274, "Quick help", BgiColor.BLUE, false);
        String[] lines = QUICK_HELP[item];
        for (int i = 0; i < lines.length; i++) {
            Widgets.text(505, 290 + i * 12, lines[i], BgiColor.WHITE, 1);
        }
    }
}
