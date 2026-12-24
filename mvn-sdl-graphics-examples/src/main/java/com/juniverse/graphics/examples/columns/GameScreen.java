package com.juniverse.graphics.examples.columns;

import com.juniverse.graphics.enums.BgiColor;
import com.juniverse.graphics.examples.dto.BoardCellDto;
import com.juniverse.graphics.examples.dto.GameOptionsDto;
import com.juniverse.graphics.examples.dto.MatchesDto;
import com.juniverse.graphics.examples.dto.ScoreEntryDto;

import com.juniverse.graphics.examples.util.Constants;
import java.util.List;
import java.util.Random;

import static com.juniverse.graphics.api.Bgi.clearDevice;
import static com.juniverse.graphics.api.Bgi.delay;
import static com.juniverse.graphics.api.Bgi.kbhit;
import static com.juniverse.graphics.api.Bgi.refreshAllBgi;
import static com.juniverse.graphics.api.Bgi.setBkColor;
import static com.juniverse.graphics.api.Bgi.setRefreshingBgi;

/**
 * One game of Columns: draws the screen, moves the falling piece with the keyboard and
 * removes the runs ({@code juego}, {@code mover2} and {@code moverpieza} of the original).
 * <p>
 * The rules live in {@link ColumnsBoard} and {@link GameSession}; this class only
 * connects them with the keyboard and the screen.
 */
public final class GameScreen {

    /** Tick milliseconds. */
    private static final int TICK_MILLIS = 10;
    /** Cell. */
    private static final int CELL = 20;
    /** Board x. */
    private static final int BOARD_X = 225;
    /** Board y. */
    private static final int BOARD_Y = 40;

    /** Next x. */
    private static final int NEXT_X = 162;
    /** Next y. */
    private static final int NEXT_Y = 162;

    /** Options. */
    private final GameOptionsDto options;
    /** Top ten. */
    private final TopTen topTen;
    /** Board. */
    private final ColumnsBoard board;
    /** Session. */
    private final GameSession session;

    /**
     * Creates a new {@code GameScreen}.
     *
     * @param options options to apply
     * @param topTen the top ten
     * @param random the random
     */
    public GameScreen(GameOptionsDto options, TopTen topTen, Random random) {
        this.options = options;
        this.topTen = topTen;
        this.board = new ColumnsBoard(random);
        this.session = new GameSession(options);
    }

    /**
     * Plays until the board fills up or the player quits.
     *
     * @return the final score
     */
    public int play() {
        drawScreen();
        board.fillInitialRows(options.level());
        redrawBoard();
        int[] next = board.randomPiece();
        while (true) {
            int[] current = next;
            next = board.randomPiece();
            drawNextPiece(next);
            if (!board.spawn(current)) {
                gameOver();
                break;
            }
            paintPiece();
            if (!fall()) {
                break;
            }
            board.lockPiece();
            resolveMatches();
        }
        return session.points();
    }

    /**
     * Lets the current piece fall, reading the keys in between.
     *
     * @return {@code false} if the player quit, {@code true} if the piece came to rest
     */
    private boolean fall() {
        int elapsed = 0;
        while (true) {
            while (kbhit()) {
                if (handleKey(Keys.read())) {
                    return false;
                }
            }
            delay(TICK_MILLIS);
            elapsed += TICK_MILLIS;
            if (elapsed >= session.fallIntervalMillis()) {
                elapsed = 0;
                erasePiece();
                boolean moved = board.moveDown();
                paintPiece();
                if (!moved) {
                    return true;
                }
            }
        }
    }

    /**
     * Applies a key to the piece. Returns {@code true} if the player confirmed quitting.
     *
     * @param key key code
     * @return {@code true} if the player confirmed quitting
     */
    private boolean handleKey(int key) {
        switch (key) {
            case Keys.LEFT -> repaintPiece(board::moveLeft);
            case Keys.RIGHT -> repaintPiece(board::moveRight);
            case Keys.UP -> repaintPiece(board::rotate);
            case Keys.DOWN -> repaintPiece(() -> {
                board.moveDown();
                board.moveDown();
            });
            case Keys.PAGE_DOWN, 'p', 'P' -> pause();
            case Keys.ESC -> {
                return confirmQuit();
            }
            default -> {

            }
        }
        return false;
    }

    /**
     * Erases the piece, applies the change and draws it again where it ended up.
     *
     * @param change change to apply
     */
    private void repaintPiece(Runnable change) {
        erasePiece();
        change.run();
        paintPiece();
    }

    /**
     * Removes runs one after another: they flash, disappear and the jewels above fall,
     * which can form new runs.
     */
    private void resolveMatches() {
        redrawBoard();
        MatchesDto matches = board.findMatches();
        while (!matches.isEmpty()) {
            flash(matches.cells());
            board.remove(matches.cells());
            session.addRuns(matches.runCells());
            drawStats();
            board.collapse();
            redrawBoard();
            matches = board.findMatches();
        }
    }

    /**
     * Blinks the matched jewels.
     *
     * @param cells the cells
     */
    private void flash(List<BoardCellDto> cells) {
        for (BoardCellDto cell : cells) {
            JewelPainter.paint(cellX(cell.column()), cellY(cell.row()), board.jewelAt(cell.row(), cell.column()),
                    BgiColor.WHITE);
        }
        delay(100);
        for (BoardCellDto cell : cells) {
            JewelPainter.erase(cellX(cell.column()), cellY(cell.row()));
        }
        delay(50);
    }



    /** Pause: the button stays pressed until a key is pressed. */
    private void pause() {
        Widgets.button(30, 300, 106, 325, Constants.PAUSE_LABEL, BgiColor.RED, true);
        Keys.read();
        Widgets.button(30, 300, 106, 325, Constants.PAUSE_LABEL, BgiColor.RED, false);
    }

    /**
     * Asks for confirmation to quit. Left/right change the choice, Enter accepts and ESC cancels.
     *
     * @return {@code true} if the player accepts
     */
    private boolean confirmQuit() {
        Widgets.button(107, 300, 183, 325, Constants.EXIT_LABEL, BgiColor.RED, true);
        Widgets.dialog(425, 250, 570, 350, Constants.COLUMNS_TITLE);
        Widgets.centeredText(497, 285, "Quit the game?", BgiColor.BLACK, 1);
        boolean yes = true;
        int key;
        do {
            Widgets.button(445, 310, 495, 335, "Yes", BgiColor.BLUE, false);
            Widgets.button(500, 310, 550, 335, "No", BgiColor.BLUE, false);
            if (yes) {
                Widgets.selection(447, 312, 493, 333, BgiColor.DARK_GRAY);
            } else {
                Widgets.selection(502, 312, 548, 333, BgiColor.DARK_GRAY);
            }
            key = Keys.read();
            if (key == Keys.LEFT || key == Keys.RIGHT) {
                yes = !yes;
            }
        } while (key != Keys.ENTER && key != Keys.ESC);
        boolean quit = yes && key == Keys.ENTER;
        Widgets.fill(425, 250, 570, 350, BgiColor.BLACK);
        Widgets.button(107, 300, 183, 325, Constants.EXIT_LABEL, BgiColor.RED, false);
        return quit;
    }

    /** "Game" and "Over" slide in from both sides and stay on screen for a moment. */
    private void gameOver() {
        int rightX = 410;
        for (int leftX = 0; leftX < 190; leftX += 2) {
            Widgets.text(leftX - 2, 436, Constants.GAME_WORD, BgiColor.BLACK, 4);
            Widgets.text(rightX + 2, 436, Constants.OVER_WORD, BgiColor.BLACK, 4);
            Widgets.text(leftX, 436, Constants.GAME_WORD, BgiColor.YELLOW, 4);
            Widgets.text(rightX, 436, Constants.OVER_WORD, BgiColor.YELLOW, 4);
            rightX -= 2;
            delay(5);
        }
        delay(1500);
        while (kbhit()) {
            Keys.read();
        }
    }



    /** Draws the whole screen. */
    private void drawScreen() {
        setBkColor(BgiColor.BLACK);
        clearDevice();
        Widgets.titleBar(1, 1, 638, 13, Constants.COLUMNS_TITLE);
        Widgets.text(50, 110, "Score:", BgiColor.RED, 1);
        Widgets.text(50, 170, "Level:", BgiColor.RED, 1);
        Widgets.text(50, 225, Constants.SPEED_LABEL, BgiColor.RED, 1);
        Widgets.text(146, 138, "Next", BgiColor.RED, 1);
        drawStats();
        Widgets.button(30, 300, 106, 325, Constants.PAUSE_LABEL, BgiColor.RED, false);
        Widgets.button(107, 300, 183, 325, Constants.EXIT_LABEL, BgiColor.RED, false);
        Widgets.sunkenBox(213, 29, 418, 431, BgiColor.BLACK);
        Widgets.text(430, 225, options.playerName(), BgiColor.GREEN, 2);
        drawTopTen();
    }

    /** Draws the stats. */
    private void drawStats() {
        Widgets.valueBox(50, 130, 130, 150, Integer.toString(session.points()));
        Widgets.valueBox(50, 190, 130, 210, Integer.toString(session.level()));
        Widgets.valueBox(50, 245, 130, 265, Integer.toString(session.speed()));
    }

    /** Draws the top ten. */
    private void drawTopTen() {
        Widgets.sunkenBox(430, 30, 630, 220, BgiColor.BLACK);
        Widgets.button(432, 32, 628, 60, "Top Ten", BgiColor.BLACK, false);
        List<ScoreEntryDto> entries = topTen.entries();
        for (int i = 0; i < entries.size(); i++) {
            int y = (i + 1) * 15 + 50;
            Widgets.text(433, y, Integer.toString(i + 1), BgiColor.RED, 1);
            Widgets.text(450, y, entries.get(i).name(), BgiColor.RED, 1);
            Widgets.text(580, y, Integer.toString(entries.get(i).points()), BgiColor.RED, 1);
        }
    }

    /**
     * Draws the next piece.
     *
     * @param jewels jewels from top to bottom
     */
    private void drawNextPiece(int[] jewels) {
        Widgets.button(150, 150, 173, 213, "", BgiColor.BLACK, false);
        for (int i = 0; i < jewels.length; i++) {
            JewelPainter.paint(NEXT_X, NEXT_Y + i * CELL, jewels[i]);
        }
    }

    /** Draws the whole board at once, so the window never shows it half drawn. */
    private void redrawBoard() {
        setRefreshingBgi(false);
        try {
            Widgets.fill(214, 30, 417, 430, BgiColor.BLACK);
            for (int row = 0; row < ColumnsBoard.ROWS; row++) {
                for (int column = 0; column < ColumnsBoard.COLUMNS; column++) {
                    int jewel = board.jewelAt(row, column);
                    if (jewel != 0) {
                        JewelPainter.paint(cellX(column), cellY(row), jewel);
                    }
                }
            }
        } finally {
            setRefreshingBgi(true);
            refreshAllBgi();
        }
    }

    /** Paints the piece. */
    private void paintPiece() {
        for (int i = 0; i < ColumnsBoard.PIECE_SIZE; i++) {
            JewelPainter.paint(cellX(board.pieceColumn()), cellY(board.pieceRow() + i), board.pieceJewel(i));
        }
    }

    /** Erases the piece. */
    private void erasePiece() {
        for (int i = 0; i < ColumnsBoard.PIECE_SIZE; i++) {
            JewelPainter.erase(cellX(board.pieceColumn()), cellY(board.pieceRow() + i));
        }
    }

    /**
     * Screen x coordinate of a board column.
     *
     * @param column column index
     * @return the x coordinate
     */
    private static int cellX(int column) {
        return BOARD_X + column * CELL;
    }

    /**
     * Screen y coordinate of a board row.
     *
     * @param row row index
     * @return the y coordinate
     */
    private static int cellY(int row) {
        return BOARD_Y + row * CELL;
    }
}
