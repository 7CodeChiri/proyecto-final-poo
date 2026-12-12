package pe.poo.game;

import java.util.List;
import java.util.Objects;
import java.util.Random;

/**
 * Base model for boss enemies in {@code pe.poo.game}.
 * Kept as a modular extension point over {@link Enemy} for future integration.
 */
public abstract class Boss extends Enemy {

    public enum Phase {
        STANDARD,
        ENRAGED
    }

    private int health;
    private final int maxHealth;

    protected Boss(Cell cell, int maxHealth) {
        super(cell);
        if (maxHealth < 1) {
            throw new IllegalArgumentException("maxHealth must be positive");
        }
        this.maxHealth = maxHealth;
        this.health = maxHealth;
    }

    public int health() {
        return health;
    }

    public int maxHealth() {
        return maxHealth;
    }

    public boolean isDefeated() {
        return health <= 0;
    }

    public Phase phase() {
        return health <= maxHealth / 2 ? Phase.ENRAGED : Phase.STANDARD;
    }

    public void takeDamage(int amount) {
        if (amount > 0 && health > 0) {
            health = Math.max(0, health - amount);
        }
    }

    /**
     * Future hook for boss-specific actions (e.g., spawning hazards or bombs)
     * without forcing immediate changes in {@code Run} or {@code GameWindow}.
     */
    public List<Cell> plannedHazards(Arena arena, Cell player, Random random) {
        Objects.requireNonNull(arena, "arena");
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(random, "random");
        return List.of();
    }

    /**
     * Example concrete boss that alternates between patrolling and pursuing
     * depending on its current {@link Phase}.
     */
    public static final class WardenBoss extends Boss {
        private final Enemy patrolDelegate;
        private final Enemy chaserDelegate;

        public WardenBoss(Cell cell, int maxHealth) {
            super(cell, maxHealth);
            this.patrolDelegate = new Patrol(cell);
            this.chaserDelegate = new Chaser(cell);
        }

        @Override
        protected Cell choose(List<Cell> options, Cell player, Random random) {
            if (phase() == Phase.ENRAGED) {
                return chaserDelegate.choose(options, player, random);
            }
            return patrolDelegate.choose(options, player, random);
        }
    }
}