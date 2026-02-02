package it.polimi.ingsw.nemesi.rules;

import it.polimi.ingsw.nemesi.Executor;
import it.polimi.ingsw.nemesi.Game;
import it.polimi.ingsw.nemesi.Player;
import it.polimi.ingsw.nemesi.StandardInitializer;
import it.polimi.ingsw.nemesi.actions.Action;
import it.polimi.ingsw.nemesi.actions.MoveAction;
import it.polimi.ingsw.nemesi.spot.*;
import it.polimi.ingsw.nemesi.turn.MovePhase;
import it.polimi.ingsw.nemesi.turn.Turn;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.awt.*;
import java.util.ArrayList;
import java.util.stream.Stream;

import static it.polimi.ingsw.nemesi.utilities.MapUtility.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@DisplayName("Atlas test")
class AtlasPowerTest {

    private Spot[][] map;
    private Turn turn;
    private AtlasPower atlasPower = new AtlasPower();
    private Game game ;
    private StandardInitializer initializer = new StandardInitializer();
    private Player player1;
    private Block1 block1;
    private Block2 block2;
    private Block3 block3;
    private static Point workerPoint = new Point(1,1);


    /**
     * this method prepare a game with a player and a decorated map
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

        //set of my worker
        Worker worker = new Worker(getMapSpot(map, new Point(1,1)), "Mega", 1, 1);
        updateMap(map, workerPoint, worker);

        //set of one block in (0,1)
        Spot endSpot = getMapSpot(map,new Point(0,1));
        block1 = new Block1(endSpot);
        updateMap(map, new Point(0,1), block1);

        //set of 2 blocks in (0,0)
        Spot endSpot2 = getMapSpot(map,new Point(0,0));
        block1 = new Block1(endSpot2);
        block2 = new Block2(block1);
        updateMap(map, new Point(0,0), block2);

        //set of 3 blocks in (1,0)
        Spot endSpot3 = getMapSpot(map,new Point(1,0));
        block1 = new Block1(endSpot3);
        block2 = new Block2(block1);
        block3 = new Block3(block2);
        updateMap(map, new Point(1,0), block3);
    }

    /**
     * this method check if Atlas power is applied correctly
     * the player should be able to build a Dome in every adjacent Point
     * @param buildingPoint is the point where i want to build
     */
    @ParameterizedTest(name = "{index} --> buildingPoint=''{0}''")
    @MethodSource("AdjacentPointProvider")
    void build(Point buildingPoint) {

        //added a MovePhase to enable the BuildAction
        MovePhase phase0 = (new MovePhase());
        phase0.addAction((new MoveAction(new Point(2, 1), new Point(1, 1), false, getWID(map, new Point(1, 1)))));
        turn.addPhase(phase0);

        //build a dome at different height
        ArrayList<Action> buildAction = atlasPower.build(map, new Point(1, 1), buildingPoint , turn,4);
        assertFalse(buildAction.isEmpty());
    }

    /**
     * this method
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
}