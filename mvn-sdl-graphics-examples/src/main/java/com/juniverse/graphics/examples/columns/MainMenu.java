package com.juniverse.graphics.examples.columns;

import com.juniverse.graphics.color.BgiColor;
import com.juniverse.graphics.examples.dto.GameOptions;
import com.juniverse.graphics.examples.dto.ScoreEntry;

import java.util.Random;

import static com.juniverse.graphics.api.Bgi.*;

/**
 * Main menu of Columns ({@code menu}, {@code teclas} and {@code ayuda} of the original):
 * new game, options, player name and exit.
 */
public final class MainMenu {

    private static final String[] LABELS = {"New game", "Options", "Player name", "Exit"};
    private static final String[][] QUICK_HELP = {
            {"Starts a", "new game"},
            {"Choose the", "difficulty and", "the speed"},
            {"Type the name", "of the player"},
            {"Leaves the", "game"}};

    private static final int BUTTON_LEFT = 50;
    private static final int BUTTON_RIGHT = 180;
    private static final int FIRST_BUTTON_TOP = 100;
    private static final int BUTTON_STEP = 50;
    private static final int BUTTON_HEIGHT = 25;

    private final ColumnsStore store;
    private final Random random;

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

    private void activate(int item) {
        GameOptions options = store.loadOptions();
        switch (item) {
            case 0 -> playGame(options);
            case 1 -> store.saveOptions(new OptionsDialog().show(options));
            case 2 -> store.saveOptions(new GameOptions(options.level(), options.speed(),
                    new NameDialog().show(options.playerName())));
            default -> throw new IllegalArgumentException("Unknown menu item: " + item);
        }
    }

    private void playGame(GameOptions options) {
        TopTen topTen = store.loadTopTen();
        int points = new GameScreen(options, topTen, random).play();
        if (topTen.qualifies(points)) {
            store.saveTopTen(topTen.with(new ScoreEntry(options.playerName(), points)));
        }
    }

    private void drawAll() {
        setBkColor(BgiColor.LIGHT_GRAY);
        clearDevice();
        Widgets.titleBar(1, 1, 638, 13, "Main menu");
        for (int i = 0; i < LABELS.length; i++) {
            drawButton(i, false);
        }
        drawKeysHelp();
        Widgets.text(2, 460, "SDL Graphics", BgiColor.GREEN, 1);
    }

    private void drawButton(int item, boolean pressed) {
        int top = FIRST_BUTTON_TOP + item * BUTTON_STEP;
        Widgets.button(BUTTON_LEFT, top, BUTTON_RIGHT, top + BUTTON_HEIGHT, LABELS[item], BgiColor.RED, pressed);
    }

    private void clickButton(int item) {
        drawButton(item, true);
        delay(200);
        drawButton(item, false);
    }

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

    /** Panel with a short description of the selected item. */
    private void drawQuickHelp(int item) {
        Widgets.sunkenBox(500, 252, 635, 350, BgiColor.BLACK);
        Widgets.button(502, 254, 633, 274, "Quick help", BgiColor.BLUE, false);
        String[] lines = QUICK_HELP[item];
        for (int i = 0; i < lines.length; i++) {
            Widgets.text(505, 290 + i * 12, lines[i], BgiColor.WHITE, 1);
        }
    }
}
