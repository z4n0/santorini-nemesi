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
import org.junit.jupiter.params.provider.MethodSource;

import java.awt.*;
import java.util.ArrayList;
import java.util.stream.Stream;

import static it.polimi.ingsw.nemesi.utilities.MapUtility.*;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Demeter Test")
class DemeterPowerTest {

    private Spot[][] map;
    private Turn turn;
    private DemeterPower demeterPower = new DemeterPower();
    private Game game ;
    private StandardInitializer initializer = new StandardInitializer();
    private Executor executor;
    private Player player1;
    private Player player2;
    private static Point myBuilderPoint = new Point(1,1);


    /**
     * this method prepare a game with one player and a decorated map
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
        Worker worker = new Worker(getMapSpot(map, new Point(1,1)), "Mega", 1, 1);
        updateMap(map, myBuilderPoint, worker);
    }

    /**
     * this method check if Demeter power is applied correctly:
     * workers can build an additional time but not in the same Spot
     * @param buildingPoint is the point where i want to build
     */
    @ParameterizedTest(name = "{index} --> buildingPoint=''{0}''")
    @MethodSource("adjacentPointProvider")
    void build(Point buildingPoint) {

        //added a MovePhase to enable the BuildAction
        MovePhase phase0 = (new MovePhase());
        phase0.addAction((new MoveAction(new Point(2, 1), new Point(1, 1), false, getWID(map, new Point(1, 1)))));
        turn.addPhase(phase0);

        //first build
        ArrayList<Action> buildAction1 = demeterPower.build(map, new Point(1, 1), buildingPoint , turn,1);
        assertFalse(buildAction1.isEmpty());
        executor.performAction(buildAction1);

        //second build in the same Spot --> denied
        ArrayList<Action> buildActionDenied = demeterPower.build(map, new Point(1, 1), buildingPoint , turn,2);
        assertTrue(buildActionDenied.isEmpty());

        if(standardBuild(map,myBuilderPoint,buildingPoint,turn,getHeight(getMapSpot(map,buildingPoint)))){
            //second Build not in the same spot --> allowed
            buildingPoint  = (Point) buildingPoint.clone();
            buildingPoint.translate(0,1);

            ArrayList<Action> buildAction2 = demeterPower.build(map, new Point(1, 1), buildingPoint, turn,getHeight(getMapSpot(map,buildingPoint)));
            assertFalse(buildAction2.isEmpty());
            executor.performAction(buildAction2);

            //third build-->denied
            ArrayList<Action> buildAction3 = demeterPower.build(map, new Point(1, 1), new Point(1,0) , turn,1);
            assertTrue(buildAction3.isEmpty());
        }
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
                if(isAdjacent(new Point(i,j), myBuilderPoint)){
                    points.add(new Point(i,j));
                }
            }
        }
        return points.stream();
    }
}