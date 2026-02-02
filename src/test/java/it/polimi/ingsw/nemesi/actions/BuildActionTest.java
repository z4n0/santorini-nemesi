package it.polimi.ingsw.nemesi.actions;

import com.sun.org.apache.bcel.internal.generic.FADD;
import it.polimi.ingsw.nemesi.Game;
import it.polimi.ingsw.nemesi.Player;
import it.polimi.ingsw.nemesi.StandardInitializer;
import it.polimi.ingsw.nemesi.spot.Worker;
import it.polimi.ingsw.nemesi.turn.Turn;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.*;

import static it.polimi.ingsw.nemesi.utilities.MapUtility.getMapSpot;
import static it.polimi.ingsw.nemesi.utilities.MapUtility.updateMap;
import static org.junit.jupiter.api.Assertions.*;

class BuildActionTest {
    /**
     * This is the game to test
     */
    Game game;

    /**
     * This is the initializer for the game
     */
    final StandardInitializer initializer = new StandardInitializer();

    /**
     * This prepare the game for the test
     */
    @BeforeEach
    void preparer(){
        game = initializer.getNewGame(2);
        game.getPlayers().add(new Player("Mega"));

        game.setCurrentTurn(new Turn(1));
        game.getCurrentTurn().setOwner("Mega");
    }

    /**
     * This test if the perform perform correctly
     */
    @Test
    void perform1() {
        Action action = new BuildAction(new Point(1,1), 1, true, 1);
        action.perform(game);
        //Check if the action is performed correctly
        assertEquals(1, game.getMap()[1][1].getId());
        assertEquals(0, game.getMap()[1][1].getUnder().getId());
        //Check the end turn
        assertTrue(game.getCurrentTurn().isEndTurn());
    }

    /**
     * This test when you build under the worker
     */
    @Test
    void perform2(){
        Worker worker = new Worker(getMapSpot(game.getMap(), new Point(1, 1)), "Mega", 1, 1);
        updateMap(game.getMap(), new Point(1, 1), worker);
        Action action = new BuildAction(new Point(1,1), 1, true, 1);
        action.perform(game);
        //Check if the action is performed correctly
        assertEquals(-1, game.getMap()[1][1].getId());
        assertEquals("Mega", game.getMap()[1][1].getOwner());
        assertEquals(1, game.getMap()[1][1].getUnder().getId());
        assertEquals(0, game.getMap()[1][1].getUnder().getUnder().getId());
        //Check if end turn
        assertTrue(game.getCurrentTurn().isEndTurn());
    }
}