package it.polimi.ingsw.nemesi;

import it.polimi.ingsw.nemesi.cards.Card;
import it.polimi.ingsw.nemesi.spot.Spot;
import it.polimi.ingsw.nemesi.turn.Turn;

import java.util.ArrayList;

public class Game {
    /**
     * This is the position of the challenger in the players arraylist
     */
    private int challenger;

    /**
     * This is the position of the first player in the players arraylist
     */
    private int firstPlayer;

    /**
     * This is the list of left blocks
     */
    private ArrayList<Integer> leftBlocks;

    /**
     * This is the current playing turn of the game
     */
    private Turn currentTurn;

    /**
     * This is the list of all the turn of the game, accessible in every moment
     */
    private ArrayList<Turn> turns;

    /**
     * This is the map of the game
     */
    private Spot[][] map;

    /**
     * These are the list of the card chosen by the challenger
     */
    private ArrayList<Card> chosenCards;

    /**
     * This is the list of all the card in the game that the challenger can choose
     */
    private ArrayList<Card> deck;

    /**
     * This is the list of the players in the game, in order of login
     */
    private ArrayList<Player> players;

    /**
     * This is the list of available colors
     */
    private ArrayList<Integer> availableColors;

    /**
     * This is the number of the players in the match
     */
    private int nplayers;

    /**
     * This is the construction of the Game
     * @param nplayers is the number of the players who play the game
     */
    public Game(int nplayers){
        this.nplayers = nplayers;
        this.leftBlocks = new ArrayList<>();
        this.availableColors = new ArrayList<>();
        leftBlocks.add(0,0);
        this.players = new ArrayList<>();
        this.turns = new ArrayList<>();
        this.currentTurn = null;
    }

    /**
     * @return the value of variable challenger, that represent the position in the ArrayList players
     */
    public int getChallenger() {
        return challenger;
    }

    /**
     * Set the position of the challenger in the arraylist of players
     * @param challenger is the position of the challenger in the arraylist of players
     */
    public void setChallenger(int challenger) {
        this.challenger = challenger;
    }

    /**
     * @return the value of variable firstPlayer, that represent the position in the ArrayList players
     */
    public int getFirstPlayer() {
        return firstPlayer;
    }

    /**
     * Set the position of the first player in the arraylist of players
     * @param firstPlayer is the position of the challenger in the arraylist of players
     */
    public void setFirstPlayer(int firstPlayer) {
        this.firstPlayer = firstPlayer;
    }

    /**
     * Return the left block remaining by type
     * @param type is the type you want
     * @return the left block remaining of the chosen type
     */
    public int getLeftBlock(int type) {
        return leftBlocks.get(type);
    }

    /**
     * @return the arraylist of the left blocks
     */
    public ArrayList<Integer> getLeftBlocks(){
        return leftBlocks;
    }

    /**
     * Initialize the leftBlocks arraylist
     * @param type is the type of block
     * @param left is the number of blocks allowable in the game
     */
    public void initLeftBlocks(int type, int left){
        this.leftBlocks.add(type,left);
    }

    /**
     * Set the leftBlocks arraylist
     * @param type is the type of block
     * @param left is the updated number of remaining blocks of that block
     */
    public void setLeftBlocks(int type,int left) {
        if (type<leftBlocks.size())
            this.leftBlocks.set(type,left);
    }

    /**
     * @return the playing current turn
     */
    public Turn getCurrentTurn() {
        return currentTurn;
    }

    /**
     * Set the current playing turn
     * @param currentTurn is the current turn
     */
    public void setCurrentTurn(Turn currentTurn) {
        this.currentTurn = currentTurn;
    }

    /**
     * @return all the list of turns
     */
    public ArrayList<Turn> getTurns() {
        return turns;
    }

    /**
     * Add a turn to the list of turns
     * @param turn is the turn to add to the arraylist of turns
     */
    public void addTurn(Turn turn){
        this.turns.add(turn);
    }

    /**
     * @return the game map
     */
    public Spot[][] getMap() {
        return map;
    }

    /**
     * Set the game map
     * @param map is the map to set, usually an empty map
     */
    public void setMap(Spot[][] map) {
        this.map = map;
    }

    /**
     * @return the list of cards chosen by the challenger
     */
    public ArrayList<Card> getChosenCards() {
        return chosenCards;
    }

    /**
     * Set the list of the cards chosen by che challenger
     * @param chosenCards is the list of cards chosen by the challenger
     */
    public void setChosenCards(ArrayList<Card> chosenCards) {
        this.chosenCards = chosenCards;
    }

    /**
     * @return the deck of the game that is the list of cards allowable in the game
     */
    public ArrayList<Card> getDeck() {
        return deck;
    }

    /**
     * Set the list of the cards in the deck
     * @param deck is the list to set
     */
    public void setDeck(ArrayList<Card> deck) {
        this.deck = deck;
    }

    /**
     * Set the list of the available colors in the game
     * @param colors is the list of colors to set
     */
    public void setAvailableColors(ArrayList<Integer> colors){
        this.availableColors = colors;
    }

    /**
     * Remove the color in the index passed
     * @param i is the index of the color to remove
     */
    public void removeColor(int i){
        this.availableColors.remove(i);
    }

    /**
     * @return the arraylist of the available colors
     */
    public ArrayList<Integer> getAvailableColors(){
        return availableColors;
    }

    /**
     * @return the arraylist of the player in the game
     */
    public ArrayList<Player> getPlayers(){
        return players;
    }

    /**
     * @return the number of player in the game
     */
    public int getNPlayers(){
        return nplayers;
    }

    /**
     * Set (update) the number of the player in the match
     * @param i is the number of player to set
     */
    public void setNplayers(int i){
        this.nplayers = i;
    }

    /**
     * @return the number of the left players until the start of the game
     */
    public int getPlayersLeft(){
        return  nplayers - players.size();
    }

    /**
     * Return the class player of the player wanted
     * @param username is the username of the player you want his class
     * @return the class of player
     */
    public Player getPlayer(String username) {
        for(Player player : players){
            if(player.getUserId().equals(username)) {
                return player;
            }
        }
        return null;
    }

    /**
     * Return the position of a player in the list of the players
     * @param username is the username of the player
     * @return the position of a player in the list of the players
     */
    public int getPlayerPosition(String username){
        int i=0;
        for(Player player : players){
            if(player.getUserId().equals(username))return i;
            i++;
        }
        return -100;
    }

    /**
     * Remove the card in the index passed
     * @param i is the index of the card to remove
     */
    public void pullCardFromChosenCards(int i){
        this.chosenCards.remove(i);
    }
}
