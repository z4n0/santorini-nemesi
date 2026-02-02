package it.polimi.ingsw.nemesi.rules;

import it.polimi.ingsw.nemesi.Executor;
import it.polimi.ingsw.nemesi.Game;
import it.polimi.ingsw.nemesi.Player;
import it.polimi.ingsw.nemesi.StandardInitializer;
import it.polimi.ingsw.nemesi.actions.Action;
import it.polimi.ingsw.nemesi.spot.*;
import it.polimi.ingsw.nemesi.turn.Turn;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;


import java.awt.*;
import java.util.ArrayList;

import static it.polimi.ingsw.nemesi.utilities.MapUtility.*;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName(" Apollo Power test ")
class ApolloPowerTest {
    private Spot[][] map;
    private Turn turn;
    private ApolloPower apolloPower = new ApolloPower();
    private Game game ;
    private StandardInitializer initializer = new StandardInitializer();
    private Executor executor;
    private Player player1;
    private Player player2;


    @BeforeEach
    void preparer(){
        game = initializer.getNewGame(2);
        map = game.getMap();
        turn = new Turn(1);
        turn.setOwner("Mega");
        game.addTurn(turn);
        executor=new Executor(game);
        game.setCurrentTurn(turn);
        player1=new Player("Mega");
        player2=new Player("notMega");
        game.getPlayers().add(player1);
        game.getPlayers().add(player2);

        //set of my worker in (1,1)
        Worker worker = new Worker(getMapSpot(map, new Point(1,1)), "Mega", 1, 1);
        updateMap(map, new Point(1,1), worker);
    }

    /**
     * this method test if Apollo power is applied correctly
     * the owner of apollo card's players can move into an opponent position by switching their position
     */
    @Test
    @DisplayName("Apollo Power Test ")
    void movement() {
        //set of the Opponent worker in the place i wanna go (1,2)
        Spot endSpot = getMapSpot(map,new Point(1,2));
        Worker worker2 = new Worker(endSpot,"notMega",2,2);
        updateMap(map, new Point(1,2), worker2);

        //thanks to Apollo power i can move in the spot occupied by the opponent worker
        ArrayList<Action> real = apolloPower.movement(map, new Point(1,1), new Point(1,2), turn);
        assertFalse(real.isEmpty());

        //check if players have swapped
        executor.performAction(real);
        Worker opponent = (Worker) getMapSpot(map,new Point(1,1));
        assertTrue(opponent.getWorkerID()==2);

        //invalidMove -->trying to move in a place occupied by one of my workers.
        Spot spot = getMapSpot(map,new Point(1,0));
        Worker worker3 = new Worker(spot,"Mega",1,1);
        updateMap(map, new Point(1,0), worker3);

        ArrayList<Action> real1 =  apolloPower.movement(map, new Point(1,1), new Point(1,0), turn);
        assertTrue(real1.isEmpty());
    }
}