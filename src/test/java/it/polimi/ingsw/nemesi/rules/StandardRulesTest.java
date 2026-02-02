package it.polimi.ingsw.nemesi.rules;

import it.polimi.ingsw.nemesi.Executor;
import it.polimi.ingsw.nemesi.Game;
import it.polimi.ingsw.nemesi.Player;
import it.polimi.ingsw.nemesi.StandardInitializer;
import it.polimi.ingsw.nemesi.actions.Action;
import it.polimi.ingsw.nemesi.actions.BuildAction;
import it.polimi.ingsw.nemesi.actions.MoveAction;
import it.polimi.ingsw.nemesi.spot.*;
import it.polimi.ingsw.nemesi.turn.MovePhase;
import it.polimi.ingsw.nemesi.turn.Turn;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.awt.*;
import java.util.ArrayList;
import java.util.stream.Stream;

import static it.polimi.ingsw.nemesi.utilities.MapUtility.*;
import static org.junit.jupiter.api.Assertions.*;

class StandardRulesTest {

    private Spot[][] map;
    private Turn turn;
    private StandardRules standardRules = new StandardRules();
    private Game game ;
    private StandardInitializer initializer = new StandardInitializer();
    private Executor executor;
    private Player player1;
    private Player player2;
    private Spot spot;
    private static Point myWorkerPoint = new Point(1,1);
    private Point towerPoint = new Point(2,1);
    private Point opponentWorkerPoint = new Point(1,2);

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
        executor=new Executor(game);
        game.setCurrentTurn(turn);
        player1=new Player("Mega");
        player2=new Player("notMega");
        game.getPlayers().add(player1);
        game.getPlayers().add(player2);

        //set of my worker in (1,1)
        Worker worker = new Worker(getMapSpot(map, myWorkerPoint), "Mega", 1, 1);
        updateMap(map, myWorkerPoint, worker);

        //set of the Opponent worker in (1,2)
        spot = getMapSpot(map, opponentWorkerPoint);
        Worker opponentWorker = new Worker(spot,"notMega",2,2);
        updateMap(map, opponentWorkerPoint, opponentWorker);

        //create a tower of height 3 in (2,1)
        Spot endSpot = getMapSpot(map,towerPoint);
        endSpot = new Block1(endSpot);
        endSpot =new Block2(endSpot);
        endSpot = new Block3(endSpot);
        updateMap(map,towerPoint,endSpot);
    }

    /**
     * this method check if the standard movement is applied correctly
     * @param adjacentPoint is the point where i want to move
     */
    @ParameterizedTest(name = "Move {index} --> in Point =''{0}''")
    @MethodSource("AdjacentPointProvider")
    @DisplayName(" Movement test ")
    void movement(Point adjacentPoint) {
        //i can move in every adjacent spot if there is not a worker
        if(isFree(getMapSpot(map,adjacentPoint))){
            //and the im moving if the Point i wanna move in is lower than the worker height or higher of one level at max
            if(getHeight(getMapSpot(map,adjacentPoint)) < getHeight(getMapSpot(map, myWorkerPoint))+1){

                ArrayList<Action> real = standardRules.movement(map, myWorkerPoint, adjacentPoint, turn);
                ArrayList<Action> expected = new ArrayList<Action>();
                expected.add(new MoveAction(myWorkerPoint, adjacentPoint, false, getWID(map, myWorkerPoint)));
                assertEquals(expected, real);

                ArrayList<Action> moveAction = standardRules.movement(map, myWorkerPoint, adjacentPoint , turn);
                assertFalse(moveAction.isEmpty());
            }
            else {
                ArrayList<Action> moveAction = standardRules.movement(map, myWorkerPoint, adjacentPoint , turn);
                assertTrue(moveAction.isEmpty());
            }
        }else {
            //if there is a worker i cannot move there
            ArrayList<Action> moveAction = standardRules.movement(map, myWorkerPoint, adjacentPoint , turn);
            assertTrue(moveAction.isEmpty());
        }
    }

    /**
     * this method check if the standard victory condition is applied correctly
     * win if a worker moves up at lvl 4
     */
    @Test
    @DisplayName(" Victory Condition test ")
    void victoryCondition() {
        ArrayList<Action> action;
        Point myWorkerPoint= new Point(2,2);

        //placed my worker at height 2
        Spot mySpot = getMapSpot(map, myWorkerPoint);
        mySpot = new Block1(mySpot);
        mySpot =new Block2(mySpot);
        Worker worker = new Worker(mySpot,"Mega",1,1);
        updateMap(map,myWorkerPoint,worker);

        //move up to tower at lvl 3
        action = standardRules.movement(map, myWorkerPoint ,towerPoint , turn);
        assertFalse(action.isEmpty());
        executor.performAction(action);

        assertTrue(standardRules.victoryCondition(map,towerPoint,turn));
    }

    /**
     * this method check if the standard build is applied correctly
     * @param adjacentPoint is the point where i want to build
     */

    @ParameterizedTest(name = "Build {index} --> in Point =''{0}''")
    @MethodSource("AdjacentPointProvider")
    @DisplayName(" Build test ")
    void build(Point adjacentPoint) {

        //created move phase to enable buildAction
        MovePhase phase = new MovePhase();
        phase.setActions(standardRules.movement(map, myWorkerPoint, new Point(1,0), turn));
        turn.addPhase(phase);

        //i can build in every adjacent spot if there is not a worker or height < 4
        if(isFree(getMapSpot(map,adjacentPoint)) && getHeight(getMapSpot(map,adjacentPoint))<4){
            ArrayList<Action> real = standardRules.build(map, myWorkerPoint, adjacentPoint, turn, getHeight(getMapSpot(map,adjacentPoint))+1);
            ArrayList<Action> expected = new ArrayList<Action>();
            expected.add(new BuildAction(adjacentPoint, getHeight(getMapSpot(map,adjacentPoint))+1, true, 1));
            assertEquals(expected, real);

            }
        else{
            //if theres a worker or height = 4 i cannot build there
            ArrayList<Action> buildAction = standardRules.build(map, myWorkerPoint, adjacentPoint , turn,getHeight(getMapSpot(map,adjacentPoint))+1);
            assertTrue(buildAction.isEmpty());
        }
    }

    /**
     * this method
     * @return a stream of all the adjacent Point to myWorker Point
     */
    static Stream<Point> AdjacentPointProvider() {
        ArrayList<Point> points = new ArrayList<Point>();
        for(int j=0; j<5; j++){
            for (int i=0; i<5; i++){
                if(isAdjacent(new Point(i,j), myWorkerPoint)){
                    points.add(new Point(i,j));
                }
            }
        }
        return points.stream();
    }
}