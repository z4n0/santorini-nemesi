package it.polimi.ingsw.nemesi.rules;

import it.polimi.ingsw.nemesi.Executor;
import it.polimi.ingsw.nemesi.Game;
import it.polimi.ingsw.nemesi.Player;
import it.polimi.ingsw.nemesi.StandardInitializer;
import it.polimi.ingsw.nemesi.actions.Action;
import it.polimi.ingsw.nemesi.actions.MoveAction;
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

class TritonPowerTest {
    private Spot[][] map;
    private Turn turn;
    private TritonPower tritonPower = new TritonPower();
    private Game game ;
    private StandardInitializer initializer = new StandardInitializer();
    private Executor executor;
    private Player player1;
    private Player player2;
    private Spot spot;
    private static Point myWorkerPoint = new Point(1,1);
    private Point towerPoint = new Point(2,1);
    private Point opponentPoint = new Point(1,2);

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
        spot = getMapSpot(map,opponentPoint);
        Worker opponentWorker = new Worker(spot,"notMega",2,2);
        updateMap(map, opponentPoint, opponentWorker);

        //create a tower of height 3 in (2,1)
        Spot endSpot = getMapSpot(map,towerPoint);
        endSpot = new Block1(endSpot);
        endSpot =new Block2(endSpot);
        endSpot = new Block3(endSpot);
        updateMap(map,towerPoint,endSpot);
    }

    /**
     * this method check if Hestia power is applied correctly
     * worker move again if adjacent Point is perimetric
     * @param adjacentPoint is the point where i want to move
     */
    @ParameterizedTest(name = "Move {index} --> in Point =''{0}''")
    @MethodSource("adjacentPointProvider")
    @DisplayName(" Movement test ")
    void movement(Point adjacentPoint) {

        //i can move in every adjacent spot if there is not a worker
        if(standardMove(map, myWorkerPoint,adjacentPoint,turn)) {
            if (getHeight(getMapSpot(map, adjacentPoint)) <= getHeight(getMapSpot(map, myWorkerPoint)) + 1 && isPerimetric(map, adjacentPoint)) {
                ArrayList<Action> real = tritonPower.movement(map, myWorkerPoint, adjacentPoint, turn);
                ArrayList<Action> expected = new ArrayList<Action>();
                expected.add(new MoveAction(myWorkerPoint, adjacentPoint, false, getWID(map, myWorkerPoint)));
                assertEquals(expected, real);
                executor.performAction(real);

                //i can do a second move because im in a perimetric spot
                ArrayList<Action> moveAction = tritonPower.movement(map, adjacentPoint, adjacentPointProvider(adjacentPoint).get(0), turn);
                assertFalse(moveAction.isEmpty());
            }
        }
    }

    /**
     * this method
     * @return a stream of all the adjacent Point to the WorkerPoint
     */
    static Stream<Point> adjacentPointProvider() {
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