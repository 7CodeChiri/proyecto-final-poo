package pe.poo.game;
import java.util.Objects;
/**
 * Encapsulates the scheduling and scaling rules for future boss encounters
 * without coupling into {@code LevelSelector} or {@code Run}.
 */
public record BossSpawnRule(
    int levelInterval,
    int baseBossHealth,
    int healthStepPerTier
) {
    public BossSpawnRule {
        if (levelInterval < 1) {
            throw new IllegalArgumentException("levelInterval must be positive");
        }
        if (baseBossHealth < 1) {
            throw new IllegalArgumentException("baseBossHealth must be positive");
        }
        if (healthStepPerTier < 0) {
            throw new IllegalArgumentException("healthStepPerTier cannot be negative");
        }
    }
    public static BossSpawnRule defaultRule() {
        return new BossSpawnRule(5, 6, 2);
    }
    public boolean triggersAt(int levelNumber) {
        return levelNumber > 0 && levelNumber % levelInterval == 0;
    }
    public int scaledHealth(int levelNumber) {
        if (levelNumber < 1) {
            throw new IllegalArgumentException("levelNumber must be positive");
        }
        int tier = Math.max(0, (levelNumber / levelInterval) - 1);
        return baseBossHealth + tier * healthStepPerTier;
    }
    public BossEncounter createEncounter(int levelNumber, Arena arena) {
        Objects.requireNonNull(arena, "arena");
        Enemy.Cell spawn = new Enemy.Cell(Arena.EXIT_X - 1, Arena.EXIT_Y);
        Boss boss = new Boss.WardenBoss(spawn, scaledHealth(levelNumber));
        return BossEncounter.initial(levelNumber, arena, boss);
    }
}