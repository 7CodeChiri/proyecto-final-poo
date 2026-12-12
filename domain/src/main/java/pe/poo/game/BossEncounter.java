package pe.poo.game;
import java.util.List;
import java.util.Objects;
/**
 * Encapsulates the state of a future boss encounter without altering the
 * standard {@link LevelLayout} contract or active game loop.
 */
public record BossEncounter(
    int levelNumber,
    Arena arena,
    Boss boss,
    List<Hazard> activeHazards
) {
    public BossEncounter {
        if (levelNumber < 1) {
            throw new IllegalArgumentException("levelNumber must be positive");
        }
        Objects.requireNonNull(arena, "arena");
        Objects.requireNonNull(boss, "boss");
        activeHazards = activeHazards == null ? List.of() : List.copyOf(activeHazards);
    }
    public static BossEncounter initial(int levelNumber, Arena arena, Boss boss) {
        return new BossEncounter(levelNumber, arena, boss, List.of());
    }

    public boolean isCompleted() {
        return boss.isDefeated();
    }
    public BossEncounter withHazards(List<Hazard> hazards) {
        return new BossEncounter(levelNumber, arena, boss, hazards);
    }
}