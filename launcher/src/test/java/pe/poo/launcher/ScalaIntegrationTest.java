package pe.poo.launcher;

import org.junit.jupiter.api.Test;
import pe.poo.api.Strategy;
import pe.poo.game.LevelRequest;
import pe.poo.game.LevelLayout;

import static org.junit.jupiter.api.Assertions.*;

class ScalaIntegrationTest {

    private static final String SCALA_PLUGIN =
            "pe.poo.plugins.ChallengeGenerator";

    @Test
    void loadsScalaPluginThroughReflection()
            throws Exception {

        Class<?> pluginClass =
                Class.forName(SCALA_PLUGIN);

        Object plugin = pluginClass
                .getDeclaredConstructor()
                .newInstance();

        assertNotNull(plugin);
        assertTrue(plugin instanceof Strategy);
    }

    @Test
    void invokesScalaMethodsFromJava()
            throws Exception {

        Class<?> pluginClass =
                Class.forName(SCALA_PLUGIN);

        Object plugin = pluginClass
                .getDeclaredConstructor()
                .newInstance();

        Object id = pluginClass
                .getMethod("id")
                .invoke(plugin);

        assertEquals("desafío", id);

        LevelRequest request =
                new LevelRequest(2, 123L, 0, 20);

        Object supported = pluginClass
                .getMethod("supports", LevelRequest.class)
                .invoke(plugin, request);

        assertEquals(Boolean.TRUE, supported);
    }

    @Test
    void generatesLevelThroughReflection()
            throws Exception {

        Class<?> pluginClass =
                Class.forName(SCALA_PLUGIN);

        Object plugin = pluginClass
                .getDeclaredConstructor()
                .newInstance();

        LevelRequest request =
                new LevelRequest(2, 123L, 0, 20);

        Object result = pluginClass
                .getMethod("execute", LevelRequest.class)
                .invoke(plugin, request);

        assertInstanceOf(LevelLayout.class, result);

        LevelLayout layout = (LevelLayout) result;

        assertNotNull(layout.arena());
        assertEquals(6, layout.enemyCount());
    }
}