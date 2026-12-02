package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import org.junit.jupiter.api.Test;

class GameSessionEasterEggTest {

    @Test
    void adaReceivesAFlavorOnlyEasterEgg() {
        GameSession game = new GameSession(2L,
                new FixedFloorSource().add("Room", "#####", "#@..#", "#####"), "Ada");

        assertTrue(game.messages().lastText().contains("brass engine"));
        assertEquals(0, game.turn());
        assertEquals(0, game.recording().size());
    }
}
