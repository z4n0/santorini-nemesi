package it.polimi.ingsw.nemesi;

import org.junit.Assert;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FetcherTest {
    /**
     * Fetcher to test
     */
    Fetcher fetcher = new Fetcher();

    /**
     * Fetch:
     * 1. Case that an user enter with the same username
     * 2. Classic case that an user enter and insert the number of players and another player enter
     */
    @Test
    @DisplayName("Fetcher test 1")
    void testFetch1() {
        Handler handler1 = fetcher.fetch("P1");

        Handler handlerUser = fetcher.fetch("P1");

        assertNull(handlerUser);

        if(handler1.getController()==null){
            handler1 = fetcher.fetch("P1", 2);
        }

        Handler handler2 = fetcher.fetch("P2");

        assertEquals(handler1, handler2);
    }

    /**
     * Fetch:
     * 1. Case when two player enter with the same number of player
     * 2. Case when two player enter with a different number of player
     */
    @Test
    @DisplayName("Fetcher test 2")
    void testFetch2() {
        Handler handler1 = fetcher.fetch("P1", 2);
        Handler handler2 = fetcher.fetch("P2", 2);

        assertEquals(handler1, handler2);

        Handler handler3 = fetcher.fetch("P3", 2);
        Handler handler4 = fetcher.fetch("P4", 3);

        assertNotEquals(handler3, handler4);
    }
}