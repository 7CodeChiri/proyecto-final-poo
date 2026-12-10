package pe.poo.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;
import pe.poo.game.Enemy.Cell;
import pe.poo.game.Enemy.Chaser;
import pe.poo.game.Enemy.Patrol;

class EnemyTest {

    @Test
    void cellOperationsWorkCorrectly() {
        Cell start = new Cell(2, 3);
        Cell moved = start.plus(new Cell(1, -2));

        assertEquals(new Cell(3, 1), moved);
        assertEquals(3, start.distance(moved));
    }

    @Test
    void chaserMovesClosestToPlayer() {
        Chaser chaser = new Chaser(new Cell(0, 0));
        Cell far = new Cell(1, 0);
        Cell near = new Cell(0, 1);
        Cell player = new Cell(0, 3);

        chaser.move(List.of(far, near), player, new Random(1));

        assertEquals(near, chaser.cell());
    }

    @Test
    void patrolMovesWithinAvailableOptions() {
        Patrol patrol = new Patrol(new Cell(5, 5));
        List<Cell> options = List.of(new Cell(5, 4), new Cell(6, 5));

        patrol.move(options, new Cell(0, 0), new Random(42));

        assertTrue(options.contains(patrol.cell()));
    }
}
