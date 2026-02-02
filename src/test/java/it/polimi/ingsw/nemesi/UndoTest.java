package it.polimi.ingsw.nemesi;

import it.polimi.ingsw.nemesi.actions.BuildAction;
import it.polimi.ingsw.nemesi.actions.MoveAction;
import it.polimi.ingsw.nemesi.spot.Block1;
import it.polimi.ingsw.nemesi.spot.Worker;
import it.polimi.ingsw.nemesi.turn.BuildPhase;
import it.polimi.ingsw.nemesi.turn.MovePhase;
import it.polimi.ingsw.nemesi.turn.Turn;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.*;

import static it.polimi.ingsw.nemesi.utilities.MapUtility.*;
import static org.junit.jupiter.api.Assertions.*;

class UndoTest {
    /**
     * This is the game to test
     */
    private Game game;

    /**
     * This is the undo to test
     */
    private final Undo undo = new Undo();

    /**
     * This is the initializer for the game
     */
    private final StandardInitializer standardInitializer = new StandardInitializer();

    /**
     * This method prepare the test
     */
    @BeforeEach
    void preparer(){
        game = standardInitializer.getNewGame(2);
        //Place the worker of the player
        Worker worker = new Worker(getMapSpot(game.getMap(), new Point(1,1)), "Mega", 1,1);
        updateMap(game.getMap(), new Point(1,1), worker);
        //Add the position of the player to the player
        game.getPlayers().add(new Player("Mega"));
        game.getPlayers().get(0).setWorker1(new Point(1,1));
        //Place a block
        Block1 block1 = new Block1(getMapSpot(game.getMap(), new Point(1,2)));
        updateMap(game.getMap(), new Point(1,2), block1);
    }

    /**
     * Test the movement undo
     */
    @Test
    void undoActionMoveTest() {
        //Check if in the point there is a worker
        assertFalse(isFree(getMapSpot(game.getMap(), new Point(1, 1))));
        assertEquals("Mega", getMapSpot(game.getMap(), new Point(1,1)).getOwner());
        //Add the turn to revert
        game.addTurn(new Turn(0));
        //Add phase to revert
        game.getTurns().get(0).addPhase(new MovePhase());
        //Add the action to revert
        game.getTurns().get(0).getPhases().get(0).addAction(new MoveAction(new Point(0,0), new Point(1,1), false, 1));
        game.setCurrentTurn(game.getTurns().get(0));
        undo.undoAction(game);
        //Check if the previous point is free of worker
        assertTrue(isFree(getMapSpot(game.getMap(), new Point(1, 1))));
        //Check if the undo is correct
        assertFalse(isFree(getMapSpot(game.getMap(), new Point(0, 0))));
        assertEquals("Mega", getMapSpot(game.getMap(), new Point(0,0)).getOwner());
        //Check if the point in the player is updated
        assertEquals(new Point(0,0), game.getPlayers().get(0).getWorker1());
    }

    /**
     * Test the build undo
     */
    @Test
    void undoActionBuildTest(){
        //Check if in the point there is a build
        assertEquals(1, getMapSpot(game.getMap(), new Point(1,2)).getId());
        //Add the turn tu revert
        game.addTurn(new Turn(0));
        //Add the phase to revert
        game.getTurns().get(0).addPhase(new BuildPhase());
        //Add the action to revert
        game.getTurns().get(0).getPhases().get(0).addAction(new BuildAction(new Point(1,2), 1, true, 1));
        game.setCurrentTurn(game.getTurns().get(0));

        undo.undoAction(game);

        //Check the undo
        assertEquals(0, getMapSpot(game.getMap(), new Point(1,2)).getId());
    }

    /**
     * Check the variable action done when the action od done :-)
     */
    @Test
    void undoActionDone(){
        undo.undoActionDone();
        assertTrue(undo.getUndoAction());
    }

    /**
     * Check the variable action done when the action is finished
     */
    @Test
    void undoActionFinished(){
        undo.undoActionDone();
        undo.undoActionFinished();
        assertFalse(undo.getUndoAction());
    }
}