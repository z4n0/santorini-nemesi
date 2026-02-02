package it.polimi.ingsw.nemesi;

import it.polimi.ingsw.nemesi.cards.*;
import it.polimi.ingsw.nemesi.spot.Spot;
import it.polimi.ingsw.nemesi.utilities.MapUtility;

import java.util.ArrayList;

public class StandardInitializer implements Initializer{


    public StandardInitializer() {

    }

    /**
     * This method prepare the new game for the controller
     * @param nplayers is the number of the player in the game
     * @return the "ready to start" game
     */
    public Game getNewGame(int nplayers){
        Game game = new Game(nplayers);

        game.setChallenger((int)(Math.random()*game.getNPlayers()));

        game.initLeftBlocks(1,22);
        game.initLeftBlocks(2,18);
        game.initLeftBlocks(3,14);
        game.initLeftBlocks(4,18);

        ArrayList<Integer> colors =  new ArrayList<>();
        colors.add(1);
        colors.add(2);
        colors.add(3);

        game.setAvailableColors(colors);

        Spot[][] map = MapUtility.getEmptyMap(5,5);
        game.setMap(map);

        game.setDeck(getAllCards());


        return game;
    }

    /**
     * This method initialize all the cards
     * @return the arraylist of all the cards (The deck)
     */
    private ArrayList<Card> getAllCards(){
        ArrayList<Card> deck = new ArrayList<>();
        deck.add(new ApolloCard(1));
        deck.add(new ArtemisCard(2));
        deck.add(new AthenaCard(3));
        deck.add(new AtlasCard(4));
        deck.add(new DemeterCard(5));
        deck.add(new HephaestusCard(6));
        deck.add(new MinotaurCard(8));
        deck.add(new PanCard(9));
        deck.add(new PrometheusCard(10));
        deck.add(new HeraCard(20));
        deck.add(new HestiaCard(21));
        deck.add(new HypnusCard(22));
        deck.add(new TritonCard(29));
        deck.add(new ZeusCard(30));
        return deck;
    }
}
