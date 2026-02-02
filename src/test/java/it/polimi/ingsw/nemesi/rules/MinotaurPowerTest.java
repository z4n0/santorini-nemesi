package it.polimi.ingsw.nemesi.rules;

import it.polimi.ingsw.nemesi.Executor;
import it.polimi.ingsw.nemesi.Game;
import it.polimi.ingsw.nemesi.Player;
import it.polimi.ingsw.nemesi.StandardInitializer;
import it.polimi.ingsw.nemesi.actions.Action;
import it.polimi.ingsw.nemesi.spot.Block1;
import it.polimi.ingsw.nemesi.spot.Block2;
import it.polimi.ingsw.nemesi.spot.Spot;
import it.polimi.ingsw.nemesi.spot.Worker;
import it.polimi.ingsw.nemesi.turn.Turn;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.awt.*;
import java.util.ArrayList;

import static it.polimi.ingsw.nemesi.utilities.MapUtility.getMapSpot;
import static it.polimi.ingsw.nemesi.utilities.MapUtility.updateMap;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName(" Minotaur Power test ")
class MinotaurPowerTest {
    private Spot[][] map;
    private Turn turn;
    private MinotaurPower minotaurPower = new MinotaurPower();
    private Game game ;
    private StandardInitializer initializer = new StandardInitializer();
    private Player player1;
    private Player player2;
    private Spot spot;

    /**
     * this method prepare a game with two players and a decorated map
     */
    @BeforeEach
    void preparer(){
        game = initializer.getNewGame(2);
        map = game.getMap();
        turn = new Turn(1);
        turn.setOwner("Mega");
        game.addTurn(turn);
        game.setCurrentTurn(turn);
        player1=new Player("Mega");
        player2=new Player("notMega");
        game.getPlayers().add(player1);
        game.getPlayers().add(player2);

        //set of my worker in (1,1)
        Worker worker = new Worker(getMapSpot(map, new Point(1,1)), "Mega", 1, 1);
        updateMap(map, new Point(1,1), worker);

        //set of the Opponent worker in (1,2)
        spot = getMapSpot(map,new Point(1,2));
        Worker opponentWorker = new Worker(spot,"notMega",2,2);
        updateMap(map, new Point(1,2), opponentWorker);
    }


    /**
     * this method check if Minotaur power is applied correctly
     * worker can build an additional time but not in a perimetric spot
     */
    @Test
    @DisplayName("Minotaur Power Test")
    void movement() {
        ArrayList<Action> real;

        //thanks to Minotaur power i can move in the spot occupied by the opponent worker if he can go back of one spot
        real = minotaurPower.movement(map, new Point(1,1), new Point(1,2), turn);
        assertFalse(real.isEmpty());

        //this is possible even if there is a tower (h<4) behind the opponent worker but free from workers
        spot = getMapSpot(map,new Point(1,3));
        spot= new Block1(spot);
        spot = new Block2(spot);
        updateMap(map, new Point(1,3), spot);

        real = minotaurPower.movement(map, new Point(1,1), new Point(1,2), turn);
        assertFalse(real.isEmpty());

        //set of my other worker in(1,3) behind opponent worker
        spot = getMapSpot(map,new Point(1,3));
        Worker worker2 = new Worker(spot,"Mega",1,1);
        updateMap(map, new Point(1,3), worker2);

        //now the opponent worker cannot step back--> invalid move
        real = minotaurPower.movement(map, new Point(1,1), new Point(1,2), turn);
        assertTrue(real.isEmpty());
    }
}