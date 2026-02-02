package it.polimi.ingsw.nemesi.rules;

import it.polimi.ingsw.nemesi.*;
import it.polimi.ingsw.nemesi.actions.Action;
import it.polimi.ingsw.nemesi.cards.AthenaCard;
import it.polimi.ingsw.nemesi.spot.Block1;
import it.polimi.ingsw.nemesi.spot.Block2;
import it.polimi.ingsw.nemesi.spot.Spot;
import it.polimi.ingsw.nemesi.spot.Worker;
import it.polimi.ingsw.nemesi.turn.MovePhase;
import it.polimi.ingsw.nemesi.turn.Turn;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.awt.*;
import java.util.ArrayList;
import java.util.Random;
import java.util.stream.Stream;

import static it.polimi.ingsw.nemesi.utilities.MapUtility.*;
import static org.junit.jupiter.api.Assertions.*;

class AthenaPowerTest {

    private Spot[][] map;
    private Turn myTurn;
    private Turn opponentTurn;
    private AthenaPower athenaPower = new AthenaPower();
    private Game game ;
    private StandardInitializer initializer = new StandardInitializer();
    private Executor executor;
    private Player player1;
    private Player player2;
    private static Point workerPoint = new Point(1,1);
    private Point opponentWorkerPoint = new Point(2,0);
    private Controller controller = new Controller();
    private Random rand = new Random();

    /**
     * this method prepare a game with two players and a decorated map
     */
    @BeforeEach
    void preparer(){
        game = initializer.getNewGame(2);
        controller.setCurrentGame(game);
        map = game.getMap();
        myTurn = new Turn(0);
        myTurn.setOwner("Mega");
        game.addTurn(myTurn);

        opponentTurn = new Turn(1);
        opponentTurn.setOwner("notMega");
        game.addTurn(opponentTurn);

        executor=new Executor(game);

        game.setCurrentTurn(myTurn);
        player1=new Player("Mega");
        player2=new Player("notMega");
        game.getPlayers().add(player1);
        game.getPlayers().get(0).setCard(new AthenaCard(1));
        game.getPlayers().add(player2);
        game.getPlayers().get(1).setCard(new AthenaCard(2));

        //set of my worker in (1,1)
        Worker worker = new Worker(getMapSpot(map, new Point(1,1)), "Mega", 1, 1);
        updateMap(map, workerPoint, worker);

        //set of the Opponent worker in (2,0)
        Worker worker2 = new Worker(getMapSpot(map,opponentWorkerPoint),"notMega",2,2);
        updateMap(map, opponentWorkerPoint, worker2);

        //set of a block of height = 1 in (0,0)
        Spot spot = new Block1(getMapSpot(map,new Point(0,0)));
        updateMap(map,new Point(0,0),spot);

        //set of a block of height = 1 in (2,1)
        spot = new Block1(getMapSpot(map,new Point(2,1)));
        updateMap(map,new Point(2,1),spot);
    }


    /**
     * this method check if Athena limitation is applied correctly
     * if one of my worker goes up in my turn the opponent worker cannot move up in its turn
     * @param p takes all the values of the adjacent Points of my worker
     *
     */
    @ParameterizedTest
    @DisplayName("Athena Power Test")
    @MethodSource("AdjacentPointProvider")
    void movement(Point p) {

        ArrayList<Action> real;

        //if i move up in my turn the opponent worker cannot move up in his turn
        if(getHeight(getMapSpot(map,p))==getHeight(getMapSpot(map, workerPoint))+1)
        {
            real = athenaPower.movement(map, workerPoint, p , myTurn);
            assertFalse(real.isEmpty());
            executor.performAction(real);
            game.getCurrentTurn().setEndTurn(true);


            game.setCurrentTurn(opponentTurn);
            //now the opponent worker cannot move up
            Point casualAdjacentPoint = adjacentPointProvider(opponentWorkerPoint).get(rand.nextInt(5));
            if(getHeight(getMapSpot(map,casualAdjacentPoint)) == getHeight(getMapSpot(map, opponentWorkerPoint))+1){
                //if im moving up--> action denied moveTo return false
                assertFalse(controller.moveTo("notMega", opponentWorkerPoint, casualAdjacentPoint));
            }
            else {
                assertTrue(controller.moveTo("notMega", opponentWorkerPoint, casualAdjacentPoint));
            }
        }

    }

    /**
     * @return a stream of all the adjacent Point to the WorkerPoint
     */

     static Stream<Point> AdjacentPointProvider() {
        ArrayList<Point> points = new ArrayList<Point>();
        int i;
        for(int j=0; j<5; j++){
            for (i=0; i<5; i++){
                if(isAdjacent(new Point(i,j), workerPoint)){
                    points.add(new Point(i,j));
                }
            }
        }
        return points.stream();
    }

    /**
     * @param p is the Point whom adjacent Point i want to retrieve
     * @return an ArrayList of all the adjacent Point of p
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