package it.polimi.ingsw.nemesi;

import it.polimi.ingsw.nemesi.cards.Card;
import it.polimi.ingsw.nemesi.messages.ChooseCardClient;
import it.polimi.ingsw.nemesi.messages.ChooseColorAndPlaceWorkersClient;
import it.polimi.ingsw.nemesi.messages.GameClient;
import org.junit.jupiter.api.*;

import java.awt.*;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class CompleteTestServer {
    /**
     * This is the fetcher user to fetch a player with a game
     */
    static Fetcher fetcher = new Fetcher();

    /**
     * This is the handler, the core of the server and every match
     */
    static Handler handler;

    /**
     * This is the position of the challenger
     */
    static int challenger;

    /**
     * This is the position of the first player
     */
    int firstPlayer;

    /**
     * Prepare the handler using the fetcher, tested in his own test
     */
    @BeforeAll
    static void preparer(){
        handler = fetcher.fetch("P1", 2);
        handler = fetcher.fetch("P2");
        challenger = handler.getController().getCurrentGame().getChallenger();
    }

    /**
     * Test if the challenger is the correct one
     */
    @Test
    @Order(1)
    void challenger(){
        if(challenger==0){
            assertEquals("P1", handler.getController().getPlayerName(challenger));
        }
        if (challenger==1){
            assertEquals("P2", handler.getController().getPlayerName(challenger));
        }
    }

    /**
     * Test when the challenger choose the 2 cards for him and the opponent
     */
    @Test
    @Order(2)
    void chooseCardsChallenger(){
        handler.isReady();
        //When the handler is ready he expected a answer
        String challengerName = handler.getController().getPlayerName(challenger);
        ArrayList<Integer> chosenCards= new ArrayList<>();
        //Check when the card chosen are not correct
        chosenCards.add(44);
        chosenCards.add(233);
        handler.setAnswer(new ChooseCardClient(challengerName, chosenCards, null));
        assertNull(handler.getController().getChosenCards());
        chosenCards.clear();
        //Check the correct action
        chosenCards= new ArrayList<>();
        chosenCards.add(2);
        chosenCards.add(10);
        handler.setAnswer(new ChooseCardClient(challengerName, chosenCards, null));
        //Check if the cards in the game are the same as the cards chosen by the player
        assertEquals(chosenCards, getIdsFromCards(handler.getController().getChosenCards()));
    }

    /**
     * Test when the opponent chose a card and the challenger receive the remaining one
     */
    @Test
    @Order(3)
    void chooseCardsCPlayer(){
        String player = handler.getController().getPlayerName((challenger+1)%handler.getController().getNplayers());
        ArrayList<Integer> chosenCards= new ArrayList<>();
        //Check when the chosen cards is not correct
        chosenCards.add(6);
        handler.setAnswer(new ChooseCardClient(player, chosenCards, null));
        assertNull(handler.getController().getPlayer(player).getCard());
        chosenCards.clear();
        //Check the correct option
        chosenCards.add(2);
        handler.setAnswer(new ChooseCardClient(player, chosenCards, null));
        //Check if the player who chose the card has the chard chosen by him
        assertEquals(2 , handler.getController().getPlayer(player).getCard().getId());
        //Check if the challenger has the remaining card
        assertEquals(10, handler.getController().getPlayer(handler.getController().getPlayerName(challenger)).getCard().getId());
    }

    @Test
    @Order(4)
    void chooseFirstPlayer(){
        handler.setAnswer(new ChooseCardClient(handler.getController().getPlayerName(challenger), null, "P1"));
        firstPlayer = handler.getController().getFirstPlayer();
        assertEquals("P1", handler.getController().getPlayerName(firstPlayer));
    }

    /**
     * Test when the fist player choose the color and place his workers
     */
    @Test
    @Order(5)
    void placeWorkers1(){
        String player = handler.getController().getPlayerName(firstPlayer);
        handler.setAnswer(new ChooseColorAndPlaceWorkersClient(player, 1, new Point(1,2), new Point(3, 4)));
        //Test if the workers are placed in the correct place
        assertEquals(-1, handler.getMessage().getMap()[1][2].getId());
        assertEquals(-1, handler.getMessage().getMap()[3][4].getId());

        //Check if the workers are owned by the correct person with the correct color
        if(handler.getMessage().getMap()[1][2].getOwner()!=null){
            assertEquals(player, handler.getMessage().getMap()[1][2].getOwner());
            assertEquals(1, handler.getMessage().getMap()[1][2].getColor());
        }else{
            fail();
        }
        if (handler.getMessage().getMap()[3][4]!=null){
            assertEquals(player, handler.getMessage().getMap()[3][4].getOwner());
            assertEquals(1, handler.getMessage().getMap()[3][4].getColor());
        }else{
            fail();
        }
    }

    /**
     * Test when the second player choose the color and place his workers
     */
    @Test
    @Order(6)
    void placeWorkers2(){
        String player = handler.getController().getPlayerName((firstPlayer+1)%handler.getController().getNplayers());

        //Try if the player choose an already used color
        handler.setAnswer(new ChooseColorAndPlaceWorkersClient(player, 1, new Point(0,0), new Point(4, 4)));
        assertNotEquals(-1, handler.getMessage().getMap()[0][0].getId());
        assertNotEquals(-1, handler.getMessage().getMap()[4][4].getId());

        handler.setAnswer(new ChooseColorAndPlaceWorkersClient(player, 2, new Point(0,0), new Point(4, 4)));
        //Test if the workers are placed in the correct place
        assertEquals(-1, handler.getMessage().getMap()[0][0].getId());
        assertEquals(-1, handler.getMessage().getMap()[4][4].getId());

        //Check if the workers are owned by the correct person with the correct color
        if(handler.getMessage().getMap()[0][0].getOwner()!=null){
            assertEquals(player, handler.getMessage().getMap()[0][0].getOwner());
            assertEquals(2, handler.getMessage().getMap()[0][0].getColor());
        }else{
            fail();
        }
        if (handler.getMessage().getMap()[4][4]!=null){
            assertEquals(player, handler.getMessage().getMap()[4][4].getOwner());
            assertEquals(2, handler.getMessage().getMap()[4][4].getColor());
        }else{
            fail();
        }
    }

    //Now the game is started

    /**
     * Test if the first player actions are correct
     */
    @Test
    @Order(7)
    void anActionOfTheFirstPlayer(){
        String player = handler.getController().getPlayerName(firstPlayer);
        handler.setAnswer(new GameClient(player, new Point(1,2), new Point(1,3), null, false, false));
        //Check if the movement is okay
        assertNotEquals(-1, handler.getMessage().getMap()[1][2].getId());
        assertEquals(-1, handler.getMessage().getMap()[1][3].getId());

        handler.setAnswer(new GameClient(player, new Point(1,3), new Point(2,3), 1, false, false));
        //Check if the building is okay
        assertEquals(1, handler.getMessage().getMap()[2][3].getId());

        handler.setAnswer(new GameClient(player, null, null, 0, true, false));
        assertNotEquals(player, handler.getController().getCurrentTurn().getOwner());
    }

    /**
     * Test if the second player action is correct
     */
     @Test
     @Order(8)
     void anActionOfTheSecondPlayer(){
         String player = handler.getController().getPlayerName((firstPlayer+1)%handler.getController().getNplayers());
         handler.setAnswer(new GameClient(player, new Point(0,0), new Point(1,1), null, false, false));
         //Check if the movement is okay
         assertNotEquals(-1, handler.getMessage().getMap()[0][0].getId());
         assertEquals(-1, handler.getMessage().getMap()[1][1].getId());

         handler.setAnswer(new GameClient(player, new Point(1,1), new Point(2,2), 1, false, false));
         //Check if the building is okay
         assertEquals(1, handler.getMessage().getMap()[2][2].getId());

         handler.setAnswer(new GameClient(player, null, null, 0, true, false));
         assertNotEquals(player, handler.getController().getCurrentTurn().getOwner());
     }

    /**
     * Private method of the handler that we must user in the test
     */
    private ArrayList<Integer> getIdsFromCards(ArrayList<Card> cards){
        ArrayList<Integer> indexes = new ArrayList<>();
        for (Card c :cards){
            indexes.add(c.getId());
        }
        return indexes;
    }
}
