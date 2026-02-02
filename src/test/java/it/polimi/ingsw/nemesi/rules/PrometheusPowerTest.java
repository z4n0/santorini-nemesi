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
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.awt.*;
import java.util.ArrayList;
import java.util.stream.Stream;

import static it.polimi.ingsw.nemesi.utilities.MapUtility.*;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Prometheus power test ")
class PrometheusPowerTest {

    private Spot[][] map;
    private Turn turn;
    private PrometheusPower prometheusPower = new PrometheusPower();
    private Game game ;
    private StandardInitializer initializer = new StandardInitializer();
    private Executor executor;
    private Player player1;
    private static Point myWorkerPoint = new Point(1,1);
    private Spot endSpot;
    private Block1 block1;
    private Block2 block2;
    private Block3 block3;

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
        executor=new Executor(game);
        game.setCurrentTurn(turn);
        player1=new Player("Mega");
        game.getPlayers().add(player1);

        //set of my worker in (1,1)
        Worker worker = new Worker(getMapSpot(map, new Point(1,1)), "Mega", 1, 1);
        updateMap(map, myWorkerPoint, worker);

        //set of one block in (0,1)
        endSpot = getMapSpot(map,new Point(0,1));
        block1 = new Block1(endSpot);
        updateMap(map, new Point(0,1), block1);

        //set of 2 blocks in (0,0)
        endSpot = getMapSpot(map,new Point(0,0));
        block1 = new Block1(endSpot);
        block2 = new Block2(block1);
        updateMap(map, new Point(0,0), block2);

        //set of 3 blocks in (1,0)
        endSpot = getMapSpot(map,new Point(1,0));
        block1 = new Block1(endSpot);
        block2 = new Block2(block1);
        block3 = new Block3(block2);
        updateMap(map, new Point(1,0), block3);
    }

    /**
     * this method check if Prometeus power is applied correctly
     * worker can build before and after moving if it doesnt move up
     * @param p is the point where i want to move
     */

    @ParameterizedTest(name = "{index} --> moving at point =''{0}''")
    @MethodSource("adjacentPointProvider")
    void movement(Point p) {
        ArrayList<Action> action;

        //first buildAction
        action = prometheusPower.build(map, myWorkerPoint, new Point(1,2) , turn,1);
        assertFalse(action.isEmpty());
        executor.performAction(action);

        //moving after a build in every adjacent Spot where i dont have to go up --> this allow me to build once again
        if((getHeight(getMapSpot(map,p))<=(getHeight(getMapSpot(map, myWorkerPoint))))){
            action = prometheusPower.movement(map, myWorkerPoint, p, turn);
            assertFalse(action.isEmpty());
            executor.performAction(action);

            //this  second build is allowed
            for ( Point adjacentPoint : adjacentPointProvider(p)){
                if(standardBuild(map,myWorkerPoint,adjacentPoint,turn,getHeight(getMapSpot(map,adjacentPoint)))){
                    action = prometheusPower.build(map,p,adjacentPoint,turn,getHeight(getMapSpot(map,adjacentPoint)));
                    assertFalse(action.isEmpty());
                }
            }

        }else {
            //i ve already build --> i cant move up
            action = prometheusPower.movement(map, myWorkerPoint, p, turn);
            assertTrue(action.isEmpty());
        }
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

    /**
     * this method
     * @return a stream of all the adjacent Point to the WorkerPoint
     */
    static Stream<Point> adjacentPointProvider() {
        ArrayList<Point> points = new ArrayList<Point>();
        int i;
        for(int j=0; j<5; j++){
            for (i=0; i<5; i++){
                if(isAdjacent(new Point(i,j), myWorkerPoint)){
                    points.add(new Point(i,j));
                }
            }
        }
        return points.stream();
    }
}