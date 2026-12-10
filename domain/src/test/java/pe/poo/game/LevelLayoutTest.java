package pe.poo.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;

class LevelLayoutTest {

    @Test
    void levelLayoutStoresArenaAndEnemyCount() {
        Arena arena = new Arena(42L, 0.35);
        LevelLayout layout = new LevelLayout(arena, 4);

        assertNotNull(layout.arena());
        assertEquals(arena, layout.arena());
        assertEquals(4, layout.enemyCount());
    }
}
