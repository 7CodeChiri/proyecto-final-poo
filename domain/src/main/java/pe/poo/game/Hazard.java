package pe.poo.game;
import java.util.Objects;
/**
 * Base model representing a temporary environmental or boss-triggered hazard
 * on a specific {@link Enemy.Cell}.
 * <p>
 * Non-intrusive domain scaffold prepared for future integration in {@code Run}
 * and {@code GameWindow}.
 */
public record Hazard(
    Enemy.Cell cell,
    Kind kind,
    int remainingTicks,
    int damage
) {
    public enum Kind {
        TELEGRAPH,
        FLAME_WAVE,
        SHOCKWAVE
    }
    public Hazard {
        Objects.requireNonNull(cell, "cell");
        Objects.requireNonNull(kind, "kind");
        if (remainingTicks < 0) {
            throw new IllegalArgumentException("remainingTicks cannot be negative");
        }
        if (damage < 0) {
            throw new IllegalArgumentException("damage cannot be negative");
        }
    }
    public boolean isExpired() {
        return remainingTicks == 0;
    }
    public Hazard tick() {
        return remainingTicks == 0
            ? this
            : new Hazard(cell, kind, remainingTicks - 1, damage);
    }
}