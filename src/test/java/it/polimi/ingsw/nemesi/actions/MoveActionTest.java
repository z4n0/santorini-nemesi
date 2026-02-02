package it.polimi.ingsw.nemesi.actions;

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

class MoveActionTest {
    /**
     * This is the game to test
     */
    Game game;

    /**
     * This is the initializer for the game
     */
    final StandardInitializer initializer = new StandardInitializer();

    /**
     * This prepare the game for each test
     */
    @BeforeEach
    void preparer(){
        game = initializer.getNewGame(2);
        game.getPlayers().add(new Player("Mega"));
        game.getPlayers().add(new Player("Dropbox"));
        //Set everything for mega
        Worker worker = new Worker(getMapSpot(game.getMap(), new Point(1, 1)), "Mega", 1, 1);
        updateMap(game.getMap(), new Point(1, 1), worker);
        game.getPlayers().get(0).setWorker1(new Point(1,1));
        //Set everything for dropbox
        Worker worker2 = new Worker(getMapSpot(game.getMap(), new Point(1, 2)), "Dropbox", 2, 1);
        updateMap(game.getMap(), new Point(1, 2), worker2);
        game.getPlayers().get(1).setWorker1(new Point(1,2));
        //Set the turn
        game.setCurrentTurn(new Turn(1));
        game.getCurrentTurn().setOwner("Mega");
    }
    /**
     * This test if the perform perform correctly
     */
    @Test
    void perform1() {
        Action action = new MoveAction(new Point(1,1), new Point(2,2), false, 1);
        action.perform(game);
        //Check the previous position
        assertNotEquals(-1, game.getMap()[1][1].getId());
        assertEquals(0, game.getMap()[1][1].getId());
        //Check the new position
        assertEquals(-1, game.getMap()[2][2].getId());
        assertEquals("Mega", game.getMap()[2][2].getOwner());
        assertEquals(0, game.getMap()[2][2].getUnder().getId());
        //Check the end Turn
        assertFalse(game.getCurrentTurn().isEndTurn());
    }

    /**
     * This test the case when a person move into the place of another player
     */
    @Test
    void perform2(){
        Action action = new MoveAction(new Point(1,1), new Point(1,2), false, 1);
        action.perform(game);
        //Check the previous position
        assertEquals(-1, game.getMap()[1][1].getId());
        assertEquals("Dropbox", game.getMap()[1][1].getOwner());
        assertEquals(0, game.getMap()[1][1].getUnder().getId());
        //Check the new position
        assertEquals(-1, game.getMap()[1][2].getId());
        assertEquals("Mega", game.getMap()[1][2].getOwner());
        assertEquals(0, game.getMap()[1][2].getUnder().getId());
        //Check the end Turn
        assertFalse(game.getCurrentTurn().isEndTurn());
    }
}