package it.polimi.ingsw.nemesi.rules;

import it.polimi.ingsw.nemesi.Game;
import it.polimi.ingsw.nemesi.StandardInitializer;
import it.polimi.ingsw.nemesi.actions.Action;
import it.polimi.ingsw.nemesi.actions.MoveAction;
import it.polimi.ingsw.nemesi.spot.Spot;
import it.polimi.ingsw.nemesi.spot.Worker;
import it.polimi.ingsw.nemesi.turn.MovePhase;
import it.polimi.ingsw.nemesi.turn.Turn;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.awt.*;
import java.util.ArrayList;

import static it.polimi.ingsw.nemesi.utilities.MapUtility.*;
import static org.junit.jupiter.api.Assertions.*;

class ArtemisPowerTest {

    private Spot[][] map;
    private Turn turn;
    private ArtemisPower artemisPower = new ArtemisPower();
    private Game game;
    private StandardInitializer initializer = new StandardInitializer();

    /**
     * this method prepare a game with one player and a map with the player's worker set
     */
    @BeforeEach
    void preparer() {
        game = initializer.getNewGame(2);
        map = game.getMap();
        Worker worker = new Worker(getMapSpot(map, new Point(1, 1)), "Mega", 1, 1);
        updateMap(map, new Point(1, 1), worker);
        turn = new Turn(1);
        turn.setOwner("Mega");
        game.addTurn(turn);
    }

    /**
     * this method test if Artemis power is applied correctly
     * workers can move an additional time but not get back to the starting point
     */

    @Test
    @DisplayName("valid Artemis move Test")
    void movement() {
        //invalid move--> starting position doesnt have a worker
        ArrayList<Action> invalidAction = artemisPower.movement(map, new Point(1, 2), new Point(1, 3), turn);
        assertTrue(invalidAction.isEmpty());

        //added 2 movePhase
        MovePhase phase0 = (new MovePhase());
        phase0.addAction((new MoveAction(new Point(1, 1), new Point(1, 2), false, getWID(map, new Point(1, 1)))));
        turn.addPhase(phase0);

        //thanks to artemis power im able to move again
        ArrayList<Action> validAction = (ArrayList<Action>) artemisPower.movement(map, new Point(1, 1), new Point(1, 0), turn);
        assertFalse(validAction.isEmpty());

        //invalid move --> trying to come back to the starting Point
        ArrayList<Action> invalidAction1 = artemisPower.movement(map, new Point(1, 2), new Point(1, 3), turn);
        assertTrue(invalidAction1.isEmpty());

        MovePhase phase1 = (new MovePhase());
        phase1.addAction((new MoveAction(new Point(1, 2), new Point(1, 3), false, getWID(map, new Point(1, 1)))));
        turn.addPhase(phase1);

        //invalid move --> worker has already moved 2 times
        ArrayList<Action> real3 = artemisPower.movement(map, new Point(1, 1), new Point(1, 2), turn);
        assertTrue(real3.isEmpty());
    }

}