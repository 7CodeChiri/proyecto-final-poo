package pe.poo.game;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
class BossDomainTest {
    @Test
    void wardenBossTransitionsToEnragedAndDefeated() {
        Enemy.Cell spawn = new Enemy.Cell(Arena.EXIT_X - 1, Arena.EXIT_Y);
        Boss boss = new Boss.WardenBoss(spawn, 10);
        assertEquals(10, boss.maxHealth());
        assertEquals(10, boss.health());
        assertEquals(Boss.Phase.STANDARD, boss.phase());
        assertFalse(boss.isDefeated());
        boss.takeDamage(3);
        assertEquals(7, boss.health());
        assertEquals(Boss.Phase.STANDARD, boss.phase());
        boss.takeDamage(3);
        assertEquals(4, boss.health());
        assertEquals(Boss.Phase.ENRAGED, boss.phase());
        assertFalse(boss.isDefeated());

        boss.takeDamage(20);
        assertEquals(0, boss.health());
        assertTrue(boss.isDefeated());
    }
    @Test
    void hazardTicksDownAndValidatesArguments() {
        Enemy.Cell target = new Enemy.Cell(3, 3);
        Hazard hazard = new Hazard(target, Hazard.Kind.TELEGRAPH, 2, 1);

        assertFalse(hazard.isExpired());

        Hazard afterFirstTick = hazard.tick();
        assertEquals(1, afterFirstTick.remainingTicks());
        assertFalse(afterFirstTick.isExpired());

        Hazard afterSecondTick = afterFirstTick.tick();
        assertEquals(0, afterSecondTick.remainingTicks());
        assertTrue(afterSecondTick.isExpired());

        // No debe bajar de 0 aunque se siga llamando a tick()
        assertEquals(0, afterSecondTick.tick().remainingTicks());

        assertThrows(
            IllegalArgumentException.class,
            () -> new Hazard(target, Hazard.Kind.FLAME_WAVE, -1, 1)
        );
        assertThrows(
            IllegalArgumentException.class,
            () -> new Hazard(target, Hazard.Kind.SHOCKWAVE, 1, -1)
        );
    }
    @Test
    void bossEncounterKeepsImmutableHazardsAndTracksCompletion() {
       Arena arena = new Arena(20261212L, 0.25);
        Enemy.Cell spawn = new Enemy.Cell(Arena.EXIT_X - 1, Arena.EXIT_Y);
        Boss boss = new Boss.WardenBoss(spawn, 4);

        BossEncounter initial = BossEncounter.initial(5, arena, boss);
        assertEquals(5, initial.levelNumber());
        assertTrue(initial.activeHazards().isEmpty());
        assertFalse(initial.isCompleted());

        List<Hazard> mutable = new ArrayList<>();
        mutable.add(new Hazard(spawn, Hazard.Kind.FLAME_WAVE, 2, 1));
        BossEncounter withHazards = initial.withHazards(mutable);

        assertEquals(1, withHazards.activeHazards().size());
        assertThrows(
            UnsupportedOperationException.class,
            () -> withHazards.activeHazards().add(
                new Hazard(spawn, Hazard.Kind.SHOCKWAVE, 1, 1)
            )
        );

        boss.takeDamage(4);
        assertTrue(withHazards.isCompleted());
    }
    @Test
    void bossSpawnRuleSchedulesAndScalesEncounters() {
        BossSpawnRule rule = BossSpawnRule.defaultRule();
        Arena arena = new Arena(999L, 0.25);

        assertFalse(rule.triggersAt(1));
        assertFalse(rule.triggersAt(4));
        assertTrue(rule.triggersAt(5));
        assertTrue(rule.triggersAt(10));

        assertEquals(6, rule.scaledHealth(5));
        assertEquals(8, rule.scaledHealth(10));

        BossEncounter encounter = rule.createEncounter(5, arena);
        assertNotNull(encounter.boss());
        assertEquals(6, encounter.boss().maxHealth());
        assertEquals(
            new Enemy.Cell(Arena.EXIT_X - 1, Arena.EXIT_Y),
            encounter.boss().cell()
        );
    }
}