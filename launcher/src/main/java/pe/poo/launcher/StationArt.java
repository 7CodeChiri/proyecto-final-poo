package pe.poo.launcher;

import pe.poo.game.Enemy.Cell;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.Map;
import java.util.function.Consumer;

/** Original tile and sprite artwork drawn on a 24 × 24 pixel grid. */
final class StationArt {
    private static final int GRID = 24;
    private static final int OUTLINE = 0x091321;
    static final BufferedImage FLOOR = tile(g -> floor(g, false));
    static final BufferedImage FLOOR_ALT = tile(g -> floor(g, true));
    static final BufferedImage WALL = tile(StationArt::wall);
    static final BufferedImage FRAME = tile(StationArt::frame);
    static final BufferedImage FRAME_PIPE = tile(StationArt::framePipe);
    static final BufferedImage FRAME_CORNER = tile(StationArt::frameCorner);
    static final BufferedImage CRATE = tile(StationArt::crate);
    static final BufferedImage PLAYER = tile(StationArt::player);
    static final BufferedImage CHASER = tile(g -> drone(g, true));
    static final BufferedImage PATROL = tile(g -> drone(g, false));
    static final BufferedImage BOMB = tile(g -> bomb(g, false));
    static final BufferedImage BOMB_FLASH = tile(g -> bomb(g, true));
    static final BufferedImage EXIT_CLOSED = tile(g -> hatch(g, false));
    static final BufferedImage EXIT_OPEN = tile(g -> hatch(g, true));

    private StationArt() {}

    private static BufferedImage tile(Consumer<Graphics2D> painter) {
        var image = new BufferedImage(GRID, GRID, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        painter.accept(g);
        g.dispose();
        return image;
    }

    private static void rect(Graphics2D g, int rgb, int x, int y, int width, int height) {
        g.setColor(new Color(rgb));
        g.fillRect(x, y, width, height);
    }

    private static void floor(Graphics2D g, boolean alternate) {
        rect(g, 0x223553, 0, 0, 24, 24);
        rect(g, alternate ? 0x3b5275 : 0x3e567c, 1, 1, 22, 22);
        rect(g, alternate ? 0x4b6588 : 0x526c90, 1, 1, 22, 1);
        rect(g, 0x2c405f, 2, 22, 20, 1);
        rect(g, 0x31496b, 20, 3, 1, 1);
        rect(g, 0x31496b, 3, 20, 1, 1);
    }

    private static void wall(Graphics2D g) {
        floor(g, false);
        rect(g, OUTLINE, 1, 1, 22, 22);
        rect(g, 0x536785, 2, 2, 20, 20);
        rect(g, 0xa1b4cc, 3, 3, 18, 2);
        rect(g, 0x7f94b0, 3, 5, 2, 14);
        rect(g, 0x8398b3, 5, 5, 14, 14);
        rect(g, 0x617694, 6, 17, 12, 1);
        rect(g, 0x3a4b67, 3, 19, 18, 2);
        bolts(g);
    }

    private static void frame(Graphics2D g) {
        rect(g, OUTLINE, 0, 0, 24, 24);
        rect(g, 0x344b6a, 1, 1, 22, 22);
        rect(g, 0x536f94, 2, 2, 20, 2);
        rect(g, 0x13243d, 3, 6, 18, 13);
        rect(g, 0x253e5d, 4, 7, 16, 11);
        for (int y = 8; y < 18; y += 3) {
            rect(g, 0x102037, 5, y, 14, 1);
        }
        bolts(g);
    }

    private static void framePipe(Graphics2D g) {
        frame(g);
        rect(g, OUTLINE, 0, 9, 24, 9);
        rect(g, 0x7e3d39, 0, 11, 24, 5);
        rect(g, 0xd7654e, 0, 11, 24, 2);
        rect(g, 0x829ac1, 5, 8, 4, 11);
        rect(g, 0x829ac1, 16, 8, 4, 11);
        rect(g, 0xffc764, 11, 11, 3, 3);
    }

    private static void frameCorner(Graphics2D g) {
        frame(g);
        rect(g, OUTLINE, 4, 5, 16, 14);
        for (int y = 0; y < 14; y++) {
            for (int x = 0; x < 16; x++) {
                if ((x + y) % 10 < 4) {
                    rect(g, 0xefb75d, 4 + x, 5 + y, 1, 1);
                }
            }
        }
    }

    private static void bolts(Graphics2D g) {
        rect(g, OUTLINE, 3, 3, 2, 2);
        rect(g, OUTLINE, 19, 3, 2, 2);
        rect(g, OUTLINE, 3, 19, 2, 2);
        rect(g, OUTLINE, 19, 19, 2, 2);
    }

    private static void crate(Graphics2D g) {
        floor(g, true);
        rect(g, OUTLINE, 2, 2, 20, 21);
        rect(g, 0x9b4833, 3, 4, 18, 17);
        rect(g, 0xe19151, 3, 4, 18, 3);
        rect(g, 0x6d322a, 4, 19, 16, 2);
        rect(g, 0x5c2d29, 5, 8, 14, 10);
        rect(g, 0xbd5b36, 6, 9, 12, 8);
        for (int x = 4; x < 20; x += 5) {
            rect(g, 0xffbd6b, x, 3, 2, 2);
        }
        rect(g, 0xffd56c, 12, 9, 5, 2);
        rect(g, 0xffd56c, 10, 11, 5, 2);
        rect(g, 0xffd56c, 8, 13, 6, 2);
        rect(g, 0xffd56c, 8, 15, 3, 1);
    }

    private static void player(Graphics2D g) {
        rect(g, OUTLINE, 4, 20, 16, 3);
        rect(g, OUTLINE, 4, 8, 16, 12);
        rect(g, OUTLINE, 5, 2, 4, 6);
        rect(g, OUTLINE, 15, 2, 4, 6);
        rect(g, 0x69f8cd, 6, 3, 2, 6);
        rect(g, 0x69f8cd, 16, 3, 2, 6);
        rect(g, 0x25bd9c, 5, 9, 14, 11);
        rect(g, 0x87ffda, 6, 9, 12, 2);
        rect(g, OUTLINE, 7, 12, 10, 6);
        rect(g, 0xd0fff0, 9, 13, 2, 3);
        rect(g, 0xd0fff0, 13, 13, 2, 3);
        rect(g, 0x3fd5b0, 6, 20, 4, 2);
        rect(g, 0x3fd5b0, 14, 20, 4, 2);
    }

    private static void drone(Graphics2D g, boolean chaser) {
        int main = chaser ? 0xe94f79 : 0xad85ed;
        int bright = chaser ? 0xffa8a6 : 0xe2bdff;
        rect(g, OUTLINE, 5, 6, 14, 14);
        rect(g, OUTLINE, 3, 9, 18, 9);
        rect(g, OUTLINE, 4, 19, 5, 4);
        rect(g, OUTLINE, 15, 19, 5, 4);
        rect(g, main, 6, 7, 12, 11);
        rect(g, main, 4, 10, 16, 6);
        rect(g, bright, 7, 7, 10, 2);
        rect(g, main, 5, 19, 3, 2);
        rect(g, main, 16, 19, 3, 2);
        rect(g, OUTLINE, 7, 11, 10, 4);
        if (chaser) {
            rect(g, 0xffe4bc, 9, 13, 4, 1);
            rect(g, 0xffe4bc, 12, 12, 4, 1);
        } else {
            rect(g, 0xffe4bc, 9, 12, 2, 2);
            rect(g, 0xffe4bc, 13, 12, 2, 2);
        }
    }

    private static void bomb(Graphics2D g, boolean flash) {
        rect(g, OUTLINE, 6, 9, 13, 14);
        rect(g, OUTLINE, 4, 12, 17, 8);
        rect(g, 0x384c70, 7, 10, 11, 11);
        rect(g, 0x243651, 5, 13, 15, 6);
        rect(g, 0x7e98bd, 8, 11, 5, 2);
        rect(g, 0xffba64, 15, 7, 2, 4);
        rect(g, 0xffba64, 16, 6, 4, 2);
        rect(g, flash ? 0xfff6bb : 0xff9d48, 19, 3, 2, 5);
        rect(g, flash ? 0xfff6bb : 0xff9d48, 18, 4, 5, 2);
    }

    private static void hatch(Graphics2D g, boolean open) {
        rect(g, OUTLINE, 1, 1, 22, 22);
        rect(g, open ? 0x54f3cd : 0x7190b0, 2, 2, 20, 20);
        rect(g, open ? 0x124e57 : 0x283e58, 5, 4, 14, 16);
        rect(g, open ? 0x8affdf : 0x8ca6c2, 3, 6, 1, 12);
        rect(g, open ? 0x8affdf : 0x8ca6c2, 20, 6, 1, 12);
        rect(g, open ? 0xd6fff1 : 0xb4c8df, 11, 7, 2, 8);
        rect(g, open ? 0xd6fff1 : 0xb4c8df, 8, 12, 8, 2);
        rect(g, open ? 0xd6fff1 : 0xb4c8df, 10, 14, 4, 2);
        if (!open) {
            rect(g, 0xffb36a, 5, 8, 14, 2);
            rect(g, 0xffb36a, 5, 15, 14, 2);
        }
    }

    static void flame(Graphics2D g, Cell cell, int size, Map<Cell, Long> active, long clock) {
        int x = cell.x() * size;
        int y = cell.y() * size;
        boolean left = active.containsKey(new Cell(cell.x() - 1, cell.y()));
        boolean right = active.containsKey(new Cell(cell.x() + 1, cell.y()));
        boolean up = active.containsKey(new Cell(cell.x(), cell.y() - 1));
        boolean down = active.containsKey(new Cell(cell.x(), cell.y() + 1));
        int edge = Math.max(5, size / 4);
        int pulse = clock % 120 < 60 ? 1 : 0;
        flameLayer(g, 0xf0772e, x, y, size, edge - pulse, left, right, up, down);
        flameLayer(g, 0xffba51, x, y, size, edge + size / 8, left, right, up, down);
        flameLayer(g, 0xfff1af, x, y, size, edge + size / 5, left, right, up, down);
    }

    private static void flameLayer(Graphics2D g, int color, int x, int y, int size, int inset,
                                   boolean left, boolean right, boolean up, boolean down) {
        int thickness = size - 2 * inset;
        int startX = left ? 0 : inset;
        int startY = up ? 0 : inset;
        rect(g, color, x + startX, y + inset, (right ? size : size - inset) - startX, thickness);
        rect(g, color, x + inset, y + startY, thickness, (down ? size : size - inset) - startY);
    }
}
