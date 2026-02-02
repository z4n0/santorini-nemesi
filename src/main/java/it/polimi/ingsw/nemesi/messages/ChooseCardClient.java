package it.polimi.ingsw.nemesi.messages;

import it.polimi.ingsw.nemesi.cards.Card;

import java.io.Serializable;
import java.util.ArrayList;

public class ChooseCardClient extends Message implements Serializable {
    /**
     * Is the ID of the message
     */
    private static final int ID = 2;

    /**
     * Is the arraylist of cards chosen by the player
     */
    private final ArrayList<Integer> cards; //Are the chosen cards

    /**
     * Is the name of the first player
     */
    private final String firstPlayer;

    /**
     * This is the constructor of the class
     * @param username is the owner of the message
     * @param cards are the cards chosen by the player
     * @param firstPlayer is the username of the first player
     */
    public ChooseCardClient(String username, ArrayList<Integer> cards, String firstPlayer) {
        super(ID, username);
        this.cards = cards;
        this.firstPlayer = firstPlayer;
    }

    //ClassGetters
    @Override
    public ArrayList<Integer> getCards() {
        return cards;
    }
    @Override
    public String getFirstPlayer(){
        return firstPlayer;
    }
}
