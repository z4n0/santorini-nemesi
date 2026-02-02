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
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.awt.*;
import java.util.ArrayList;
import java.util.stream.Stream;

import static it.polimi.ingsw.nemesi.utilities.MapUtility.getMapSpot;
import static it.polimi.ingsw.nemesi.utilities.MapUtility.updateMap;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@DisplayName("Pan power Test")
class PanPowerTest {

    private Spot[][] map;
    private Turn turn;
    private PanPower panPower = new PanPower();
    private Game game ;
    private StandardInitializer initializer = new StandardInitializer();
    private Executor executor;
    private Player player1;
    private Player player2;
    private Point firstWorkerPoint = new Point(1,1);
    private Point secondWorkerPoint = new Point(3,4);
    Worker worker;


    /**
     * this method prepare a game with one players and a decorated map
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

        //set of my worker in (1,1) at height 2
        Spot endSpot = getMapSpot(map,firstWorkerPoint);
        endSpot = new Block1(endSpot);
        endSpot =new Block2(endSpot);
        worker = new Worker(endSpot,"Mega",1,1);
        updateMap(map,firstWorkerPoint,worker);

        //set of my other worker in (3,4)
        worker = new Worker(getMapSpot(map, secondWorkerPoint ), "Mega", 1, 1);
        updateMap(map, secondWorkerPoint, worker);
    }


    @ParameterizedTest(name = "Win test {index} --> in Point =''{0}''")
    @MethodSource("pointProvider")
    @DisplayName(" Pan power test ")
    void victoryCondition(Point p) {

        ArrayList<Action> moveAction;
        //move down of at least 2 levels --> win
        moveAction = panPower.movement(map, firstWorkerPoint , p , turn);
        assertFalse(moveAction.isEmpty());
        executor.performAction(moveAction);

        assertTrue(panPower.victoryCondition(map,p,turn));

        turn.getPhases().clear();

        Spot endSpot1 = getMapSpot(map,secondWorkerPoint);
        endSpot1 = new Block1(endSpot1);
        worker = new Worker(endSpot1,"Mega",1,1);
        updateMap(map,secondWorkerPoint,worker);

        //move down from height 1 --> not win
        moveAction = panPower.movement(map, secondWorkerPoint , new Point(4,4) , turn);
        assertFalse(moveAction.isEmpty());
        executor.performAction(moveAction);

        assertFalse(panPower.victoryCondition(map,new Point(4,4),turn));
    }

    static Stream<Arguments> pointProvider() {
        return Stream.of(
                arguments(new Point(0,0)),
                arguments(new Point(1,0)),
                arguments(new Point(2,1)),
                arguments(new Point(2,2)),
                arguments(new Point(1,2)),
                arguments(new Point(0,2))
        );
    }
}