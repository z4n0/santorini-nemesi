package it.polimi.ingsw.nemesi.rules;

import it.polimi.ingsw.nemesi.Game;
import it.polimi.ingsw.nemesi.Player;
import it.polimi.ingsw.nemesi.StandardInitializer;
import it.polimi.ingsw.nemesi.actions.Action;
import it.polimi.ingsw.nemesi.spot.*;
import it.polimi.ingsw.nemesi.turn.MovePhase;
import it.polimi.ingsw.nemesi.turn.Turn;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;


import java.awt.*;
import java.util.ArrayList;

import static it.polimi.ingsw.nemesi.utilities.MapUtility.*;
import static org.junit.jupiter.api.Assertions.*;

class ZeusPowerTest {

    private Spot[][] map;
    private Turn turn;
    private ZeusPower zeusPower = new ZeusPower();
    private Game game ;
    private StandardInitializer initializer = new StandardInitializer();
    private Player player1;
    private static Point myWorkerPoint = new Point(1,1);

    /**
     * this method prepare a game with a players and a decorated map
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
        game.getPlayers().add(player1);

        //set of my worker in (1,1)
        Worker worker = new Worker(getMapSpot(map, myWorkerPoint), "Mega", 1, 1);
        updateMap(map, myWorkerPoint, worker);
    }

    /**
     * this method check if Zeus power is applied correctly
     * workers can build a Block under Themselves
     */

    @Test
    @DisplayName(" Build test ")
    void build() {
        ArrayList<Action> buildAction;

        //created move phase to enable buildAction
        MovePhase phase = new MovePhase();
        phase.setActions(zeusPower.movement(map, myWorkerPoint, adjacentPointProvider(myWorkerPoint).get(0), turn));
        turn.addPhase(phase);

        //building under my self
        buildAction = zeusPower.build(map, myWorkerPoint, myWorkerPoint,turn,getHeight(getMapSpot(map, myWorkerPoint))+1);
        assertFalse(buildAction.isEmpty());
    }


    /**
     * @return an ArrayList of all the adjacent point to
     * @param p
     */
    static ArrayList<Point> adjacentPointProvider(Point p) {
        ArrayList<Point> points = new ArrayList<Point>();
        for(int j=0; j<5; j++){
            for (int i=0; i<5; i++){
                if(isAdjacent(new Point(i,j),p)){
                    points.add(new Point(i,j));
                }
            }
        }
        return points;
    }
}