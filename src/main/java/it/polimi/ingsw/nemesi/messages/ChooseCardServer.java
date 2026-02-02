package it.polimi.ingsw.nemesi.messages;

import it.polimi.ingsw.nemesi.cards.Card;

import java.io.Serializable;
import java.util.ArrayList;

public class ChooseCardServer extends Message implements Serializable{
    /**
     * Is the ID of the message
     */
    private static final int ID = 2;

    /**
     * Is the list of allowable cards
     */
    private final ArrayList<Integer> cardsIndexes;

    /**
     * Is the number of cards to choose
     */
    private final int NCardToChoose;

    /**
     * True if the player have to choose the first player
     */
    private final boolean chooseTheFirst;

    /**
     * Is the list of the players in the game
     */
    private final ArrayList<String> usernames;

    /**
     * Is the constructor of the class
     * @param username is the username of the player
     * @param cards is the list of allowable cards
     * @param NCardToChoose is the number of cards to choose
     * @param chooseTheFirst true if the player have to choose the first player
     * @param usernames is the list of the players in the game
     */
    public ChooseCardServer(String username, ArrayList<Integer> cards, int NCardToChoose, boolean chooseTheFirst, ArrayList<String> usernames) {
        super(ID, username);
        this.cardsIndexes = cards;
        this.NCardToChoose = NCardToChoose;
        this.chooseTheFirst = chooseTheFirst;
        this.usernames = usernames;
    }
    //ClassGetters
    @Override
    public ArrayList<Integer> getCards() {
        return cardsIndexes;
    }
    @Override
    public int getNCardToChoose() {
        return NCardToChoose;
    }
    @Override
    public boolean getChooseTheFirst() {
        return chooseTheFirst;
    }
    @Override
    public ArrayList<String> getUsernames() {
        return usernames;
    }
}
