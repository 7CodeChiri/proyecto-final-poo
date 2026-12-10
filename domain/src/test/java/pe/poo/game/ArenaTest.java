package pe.poo.game;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import pe.poo.game.Arena.Tile;

class ArenaTest {

    @Test
    void outerBordersAndOutOfBoundsAreWalls() {
        Arena arena = new Arena(100L, 0.5);

        assertEquals(Tile.WALL, arena.at(0, 0));
        assertEquals(Tile.WALL, arena.at(Arena.WIDTH - 1, Arena.HEIGHT - 1));
        assertEquals(Tile.WALL, arena.at(-1, 5));
        assertEquals(Tile.WALL, arena.at(Arena.WIDTH + 2, 3));
    }

    @Test
    void spawnAndExitTilesAreAlwaysFloor() {
        Arena arena = new Arena(200L, 1.0);

        assertEquals(Tile.FLOOR, arena.at(1, 1));
        assertEquals(Tile.FLOOR, arena.at(Arena.EXIT_X, Arena.EXIT_Y));
    }

    @Test
    void clearCrateConvertsCrateToFloor() {
        Arena arena = new Arena(300L, 1.0);

        assertEquals(Tile.CRATE, arena.at(3, 3));
        arena.clearCrate(3, 3);
        assertEquals(Tile.FLOOR, arena.at(3, 3));
    }
}
