package it.polimi.ingsw.nemesi.limitations;

import it.polimi.ingsw.nemesi.*;
import it.polimi.ingsw.nemesi.rules.StandardRules;
import it.polimi.ingsw.nemesi.spot.Block1;
import it.polimi.ingsw.nemesi.spot.Block2;
import it.polimi.ingsw.nemesi.spot.Spot;
import it.polimi.ingsw.nemesi.spot.Worker;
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

@DisplayName("Hypnus limitation Test")
class HypnusLimitationTest {
    private HypnusLimitation hypnusLimitation = new HypnusLimitation();
    private StandardRules standardRules = new StandardRules();
    private Spot[][] map;
    private Turn turn;
    private Game game ;
    private StandardInitializer initializer = new StandardInitializer();
    private Player player;
    private static Point firstWorkerPoint = new Point(1,1);
    private Point secondWorkerPoint = new Point(3,4);
    private Worker worker;
    private Controller controller = new Controller();



    @BeforeEach
    void preparer(){
        game = initializer.getNewGame(2);
        controller.setCurrentGame(game);
        map = game.getMap();
        turn = new Turn(1);
        turn.setOwner("Mega");
        game.addTurn(turn);
        game.setCurrentTurn(turn);
        player=new Player("Mega");
        game.getPlayers().add(player);

        //set of my worker in (1,1) higher than all the other workers
        Spot spot = new Block1(getMapSpot(map,firstWorkerPoint));
        spot = new Block2(spot);
        worker = new Worker(spot, "Mega", 1, 1);
        player.setWorker1(firstWorkerPoint);
        updateMap(map, firstWorkerPoint , worker);


        //set of my other worker in (3,4)
        worker = new Worker(getMapSpot(map, secondWorkerPoint ), "Mega", 1, 1);
        player.setWorker2(secondWorkerPoint);
        updateMap(map, secondWorkerPoint, worker);

    }

    @ParameterizedTest
    @DisplayName("Hypnus limitation Test")
    @MethodSource("adjacentPointProvider")
    void movementLimit(Point p) {
        //if hypnus limitation is applied to player
        player.addLimitation(hypnusLimitation);

        //the higher worker cannot move
        assertFalse(controller.moveTo("Mega", firstWorkerPoint, p));
    }

    static Stream<Point> adjacentPointProvider() {
        ArrayList<Point> points = new ArrayList<Point>();
        for(int j=0; j<5; j++){
            for (int i=0; i<5; i++){
                if(isAdjacent(new Point(i,j), firstWorkerPoint)){
                    points.add(new Point(i,j));
                }
            }
        }
        return points.stream();
    }

    @Test
    void buildLimitTest(){
        assertFalse(hypnusLimitation.buildLimit(map,  new Point(2,1), new Point(2,1)));
    }

    @Test
    void victoryLimitTest(){
        assertFalse(hypnusLimitation.victoryLimit(map, new Point(2,1)));
    }

    @Test
    void isPermanentTest(){
        assertTrue(hypnusLimitation.isPermanent());
    }
}