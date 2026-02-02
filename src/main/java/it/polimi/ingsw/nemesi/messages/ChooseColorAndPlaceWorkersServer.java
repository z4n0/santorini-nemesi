package it.polimi.ingsw.nemesi.messages;

import it.polimi.ingsw.nemesi.spot.Spot;

import java.io.Serializable;
import java.util.ArrayList;

public class ChooseColorAndPlaceWorkersServer extends Message implements Serializable {
    /**
     * Is the ID of the message
     */
    private static final int ID = 3;

    /**
     * Is a text message to include in the message
     */
    private final String message;

    /**
     * Is the list of colors available
     */
    private final ArrayList<Integer> colors;

    /**
     * Is the list of the players of the game
     */
    private final ArrayList<String> usernames;

    /**
     * Is the list of the players' cards
     */
    private final ArrayList<Integer> cards;

    /**
     * Is the game map
     */
    private final Spot[][] map;

    /**
     * Is the constructor of the class
     * @param username is the username of the player
     * @param message is a text message to include in the message
     * @param colors is the list of available colors
     * @param usernames is the list of players' usernames in the game
     * @param cards is the list of players' cards
     * @param map is the game map
     */
    public ChooseColorAndPlaceWorkersServer(String username, String message, ArrayList<Integer> colors, ArrayList<String> usernames, ArrayList<Integer> cards, Spot[][] map) {
        super(ID, username);
        this.message = message;
        this.colors = colors;
        this.usernames = usernames;
        this.cards = cards;
        this.map = map;
    }

    //ClassGetters
    @Override
    public String getMessage() {
        return message;
    }
    @Override
    public ArrayList<Integer> getColors() {
        return colors;
    }
    @Override
    public ArrayList<String> getUsernames(){
        return usernames;
    }
    @Override
    public ArrayList<Integer> getCards(){
        return cards;
    }
    @Override
    public Spot[][] getMap() {
        return map;
    }
}
