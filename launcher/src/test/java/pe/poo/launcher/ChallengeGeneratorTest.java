package pe.poo.launcher;

import org.junit.jupiter.api.Test;
import pe.poo.game.Arena;
import pe.poo.game.LevelRequest;
import pe.poo.plugins.ChallengeGenerator;

import static org.junit.jupiter.api.Assertions.*;

class ChallengeGeneratorTest {

    private final ChallengeGenerator generator =
            new ChallengeGenerator();

    @Test
    void rejectsInvalidRequests() {
        assertFalse(generator.supports(null));
        assertFalse(generator.supports(
                new LevelRequest(0, 123L, 0, 20)));
        assertFalse(generator.supports(
                new LevelRequest(2, 123L, -1, 20)));
        assertFalse(generator.supports(
                new LevelRequest(2, 123L, 0, -1)));

        assertThrows(IllegalArgumentException.class,
                () -> generator.execute(null));

        assertThrows(IllegalArgumentException.class,
                () -> generator.execute(
                        new LevelRequest(0, 123L, 0, 20)));
    }

    @Test
    void acceptsValidRequests() {
        assertTrue(generator.supports(
                new LevelRequest(2, -123L, 0, 20)));
    }

    @Test
    void rewardsPerformanceWithMoreEnemies() {
        var normal = generator.execute(
                new LevelRequest(2, 123L, 1, 40));

        var excellent = generator.execute(
                new LevelRequest(2, 123L, 0, 20));

        assertEquals(4, normal.enemyCount());
        assertEquals(6, excellent.enemyCount());
    }

    @Test
    void respectsMaximumEnemyCount() {
        var layout = generator.execute(
                new LevelRequest(100, 123L, 0, 10));

        assertEquals(10, layout.enemyCount());
    }

    @Test
    void increasesObstacleDensityWithLevel() {
        var initial = generator.execute(
                new LevelRequest(2, 123L, 0, 20));

        var advanced = generator.execute(
                new LevelRequest(18, 123L, 0, 20));

        assertTrue(countCrates(advanced.arena())
                > countCrates(initial.arena()));
    }

    @Test
    void respectsMaximumObstacleDensity() {
        var level18 = generator.execute(
                new LevelRequest(18, 123L, 0, 20));

        var level100 = generator.execute(
                new LevelRequest(100, 123L, 0, 20));

        for (int y = 0; y < Arena.HEIGHT; y++) {
            for (int x = 0; x < Arena.WIDTH; x++) {
                assertEquals(
                        level18.arena().at(x, y),
                        level100.arena().at(x, y));
            }
        }
    }

    private int countCrates(Arena arena) {
        int count = 0;

        for (int y = 0; y < Arena.HEIGHT; y++) {
            for (int x = 0; x < Arena.WIDTH; x++) {
                if (arena.at(x, y) == Arena.Tile.CRATE) {
                    count++;
                }
            }
        }

        return count;
    }
}