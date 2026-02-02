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

@DisplayName("Hera Limitation Test")
class HeraLimitationTest {
    private Spot[][] map;
    private Point workerPoint = new Point(1, 1);
    private Spot spot;
    private HeraLimitation heraLimitation = new HeraLimitation();

    @BeforeEach
    void preparer(){
        map = getEmptyMap(5,5);

        //set of a block of height = 3 in (0,0)
        spot = new Block1(getMapSpot(map, new Point(0, 0)));
        spot = new Block2(spot);
        spot = new Block3(spot);
        updateMap(map, new Point(0, 0), spot);

        //set of a block of height = 3 in (2,1)
        spot = new Block1(getMapSpot(map, new Point(2, 1)));
        spot = new Block2(spot);
        spot = new Block3(spot);
        updateMap(map, new Point(2, 1), spot);
    }

    @Test
    void victoryLimitTest1(){
        spot = new Worker(getMapSpot(map, new Point(0,0)), "Mega", 1, 1);
        assertTrue(heraLimitation.victoryLimit(map, new Point(0,0)));
    }

    @Test
    void victoryLimitTest2(){
        spot = new Worker(getMapSpot(map, new Point(2,1)), "Mega", 1, 1);
        assertFalse(heraLimitation.victoryLimit(map, new Point(2,1)));
    }

    @Test
    void movementLimitTest(){
        assertFalse(heraLimitation.movementLimit(map,  new Point(2,1), new Point(2,1)));
    }

    @Test
    void buildLimitTest(){
        assertFalse(heraLimitation.buildLimit(map, new Point(2,1), new Point(2,1) ));
    }

    @Test
    void isPermanentTest(){
        assertTrue(heraLimitation.isPermanent());
    }
}