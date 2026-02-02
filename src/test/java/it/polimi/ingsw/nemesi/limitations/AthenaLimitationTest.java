package it.polimi.ingsw.nemesi.limitations;

import it.polimi.ingsw.nemesi.*;
import it.polimi.ingsw.nemesi.cards.AthenaCard;
import it.polimi.ingsw.nemesi.spot.*;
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

@DisplayName("Athena Limitation Test")
class AthenaLimitationTest {
    private AthenaLimitation athenaLimitation = new AthenaLimitation();
    private Spot[][] map;
    private Turn myTurn;
    private Game game ;
    private StandardInitializer initializer = new StandardInitializer();
    private Player player;
    private Point workerPoint = new Point(1,1);
    private Controller controller = new Controller();


    @BeforeEach
    void preparer(){
        game = initializer.getNewGame(2);
        controller.setCurrentGame(game);
        map = game.getMap();
        myTurn = new Turn(0);
        myTurn.setOwner("Mega");
        game.addTurn(myTurn);

        game.setCurrentTurn(myTurn);
        player=new Player("Mega");
        game.getPlayers().add(player);
        game.getPlayers().get(0).setCard(new AthenaCard(1));

        //set of my worker in (1,1)
        Worker worker = new Worker(getMapSpot(map, new Point(1,1)), "Mega", 1, 1);
        updateMap(map, workerPoint, worker);

        //set of a block of height = 1 in (0,0)
        Spot spot = new Block1(getMapSpot(map,new Point(0,0)));
        updateMap(map,new Point(0,0),spot);

        //set of a block of height = 1 in (2,1)
        spot = new Block1(getMapSpot(map,new Point(2,1)));
        updateMap(map,new Point(2,1),spot);
    }

    @ParameterizedTest
    @DisplayName("Hera limitation Test")
    @MethodSource("adjacentPointProvider")
    void movementLimit(Point p) {
        //if athena limitation is applied to player
        player.addLimitation(athenaLimitation);

        if(getHeight(getMapSpot(map,p))==getHeight(getMapSpot(map, workerPoint))+1)
        {
            //he cannot move up
            assertFalse(controller.moveTo("Mega", workerPoint, p));

        }else {
            assertTrue(controller.moveTo("Mega", workerPoint, p));
        }

    }

    static Stream<Point> adjacentPointProvider() {
        ArrayList<Point> points = new ArrayList<Point>();
        Point workerPoint = new Point(1,1);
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

    @Test
    void buildLimitTest(){
        assertFalse(athenaLimitation.buildLimit(map,  new Point(2,1), new Point(2,1)));
    }

    @Test
    void victoryLimitTest(){
        assertFalse(athenaLimitation.victoryLimit(map, new Point(2,1)));
    }

    @Test
    void isPermanentTest(){
        assertFalse(athenaLimitation.isPermanent());
    }
}