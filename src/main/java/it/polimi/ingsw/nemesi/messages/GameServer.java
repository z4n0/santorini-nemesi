package it.polimi.ingsw.nemesi.messages;

import it.polimi.ingsw.nemesi.spot.Spot;

import java.io.Serializable;
import java.util.ArrayList;

public class GameServer extends Message implements Serializable {
    /**
     * Is the ID of the message
     */
    private static final int ID = 4;

    /**
     * Is the map of the game
     */
    private final Spot[][] map;

    /**
     * Is a text message to include in the message
     */
    private final String message;

    /**
     * Is the list of the player's cards in order of the players
     */
    private final ArrayList<Integer> cards;

    /**
     * Is the list of the player's username
     */
    private final ArrayList<String> usernames;

    /**
     * True if the move is allowable
     */
    private final boolean canDo;

    /**
     * True if the person in the message win
     */
    private final boolean hasWin;

    /**
     * Is the list of blocks with the relative number of left blocks
     */
    private final ArrayList<Integer> leftBlocks;

    /**
     * True if some one has lost
     */
    private final boolean hasLost;

    /**
     * Is the username of the person who has lost
     */
    private final String loser;

    /**
     * Is the first constructor of the class
     * @param username is the username of the player
     * @param map is the map of the game
     * @param message is a text message to include in the message
     * @param cards is the list of the player's cards in order of the players
     * @param usernames is the list of the players' username
     * @param canDo true if the move is allowable
     * @param hasWin true if some one has lost
     * @param leftBlocks is the list of blocks with the relative number of left blocks
     */
    public GameServer(String username, Spot[][] map, String message, ArrayList<Integer> cards,  ArrayList<String> usernames, boolean canDo, boolean hasWin, ArrayList<Integer> leftBlocks) {
        super(ID, username);
        this.map = map;
        this.message = message;
        this.cards = cards;
        this.usernames = usernames;
        this.canDo = canDo;
        this.hasWin = hasWin;
        this.leftBlocks = leftBlocks;
        this.hasLost = false;
        this.loser = null;
    }

    /**
     * Is the second constructor of the class
     * @param username is the username of the player
     * @param map is the map of the game
     * @param message is a text message to include in the message
     * @param cards is the list of the player's cards in order of the players
     * @param usernames is the list of the player's username
     * @param canDo true if the move is allowable
     * @param hasWin true if some one has lost
     * @param leftBlocks is the list of blocks with the relative number of left blocks
     * @param hasLost true if some one has lost
     * @param loser is the username of the person who has lost
     */
    public GameServer(String username, Spot[][] map, String message, ArrayList<Integer> cards,  ArrayList<String> usernames, boolean canDo, boolean hasWin, ArrayList<Integer> leftBlocks, boolean hasLost, String loser) {
        super(ID, username);
        this.map = map;
        this.message = message;
        this.cards = cards;
        this.usernames = usernames;
        this.canDo = canDo;
        this.hasWin = hasWin;
        this.leftBlocks = leftBlocks;
        this.hasLost = hasLost;
        this.loser = loser;
    }

    //ClassGetters
    @Override
    public Spot[][] getMap() {
        return map;
    }
    @Override
    public String getMessage() {
        return message;
    }
    @Override
    public ArrayList<Integer> getCards(){
        return cards;
    }
    @Override
    public ArrayList<String> getUsernames(){
        return usernames;
    }
    @Override
    public boolean getCanDo() {
        return canDo;
    }
    @Override
    public boolean getHasWin() {
        return hasWin;
    }
    @Override
    public ArrayList<Integer> getLeftBlocks(){
        return leftBlocks;
    }
    @Override
    public boolean getHasLost(){
        return hasLost;
    }
    @Override
   public String getLoser(){
        return loser;
    }
}