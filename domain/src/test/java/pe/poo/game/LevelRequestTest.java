package pe.poo.game;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class LevelRequestTest {

    @Test
    void levelRequestStoresLevelMetricsCorrectly() {
        LevelRequest request = new LevelRequest(3, 999L, 2, 45L);

        assertEquals(3, request.number());
        assertEquals(999L, request.seed());
        assertEquals(2, request.damage());
        assertEquals(45L, request.seconds());
    }
}
