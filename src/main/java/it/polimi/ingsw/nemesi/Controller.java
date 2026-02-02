package it.polimi.ingsw.nemesi;

import it.polimi.ingsw.nemesi.actions.Action;
import it.polimi.ingsw.nemesi.cards.Card;
import it.polimi.ingsw.nemesi.limitations.Limitation;
import it.polimi.ingsw.nemesi.spot.Spot;
import it.polimi.ingsw.nemesi.turn.Turn;
import it.polimi.ingsw.nemesi.spot.Worker;
import it.polimi.ingsw.nemesi.utilities.MapUtility;

import java.awt.*;
import java.util.ArrayList;
import java.util.Arrays;

import static it.polimi.ingsw.nemesi.utilities.MapUtility.*;

public class Controller {
    /**
     * This is the current game, the model that contains every information to play
     */
    private Game currentGame;
    /**
     * This is the executor that perform the correct actions received after the check
     */
    private Executor executor;
    /**
     * This is the class that handle the undo action
     */
    private Undo undo;

    public Controller() {

    }

    /**
     * Return the current game
     * @return currentGame
     */
    public Game getCurrentGame() {
        return currentGame;
    }

    /**
     * Set the current game and the relative executor of the game
     * @param currentGame is the game controlled by this controller
     */
    public void setCurrentGame(Game currentGame) {
        this.currentGame = currentGame;
        this.executor = new Executor(this.currentGame);
        this.undo = new Undo();
    }

    /**
     * This method check if the player can do a movement at the start of every action
     * @param username is the username of the player to check
     * @return true if he can move, false if he can't move
     */
    public boolean canDoAMovement(String username){
        //Match the correct player
        Player player = getCurrentGame().getPlayer(username);

        Point worker1 = player.getWorker1(); //Worker player 1
        Point worker2 = player.getWorker2(); //Worker player 2

        //For each cell of the map check if the player can do a action, if he can't in every cells it returns false
        //As soon as he find a possible action, the method returns true
        for(int i = 0; i < 5; i++) {
            for (int j = 0; j < 5; j++) {
                if(currentGame.getCurrentTurn().getPhases().size()==0 || getMyActionWorkerId()==1){ //Check if he just moved only a worker
                    if(elaborateCheckAction(player, worker1, new Point(i,j))){
                        return true;
                    }
                }
                if(currentGame.getCurrentTurn().getPhases().size()==0 || getMyActionWorkerId()==2){ //Check if he just moved only a worker
                    if (elaborateCheckAction(player, worker2, new Point(i,j))){
                        return true;
                    }
                }

            }
        }

        //If the player can't do anything and he can't finish the turn, he lost, so here the workers are removed from the map.
        if(!currentGame.getCurrentTurn().isEndTurn()){
            if(!(currentGame.getNPlayers()==2)){
                removeWorkers(worker1, worker2);
            }
        }
        return false;
    }

    /**
     * This method receive the information from the method canDoAMovement and check if he can move or build.
     * @param player is the playing player
     * @param worker is the point where is located the worker
     * @param point is the point where do the action...
     * @return true if he can move or build, false in the opposite case
     */
    private boolean elaborateCheckAction(Player player, Point worker, Point point){
        if(isAdjacent(worker, point)){
            //Try the movement
            if(checkAction(player, 0, worker, point)){
                return true;
            }
            //Try the building for each blocks
            for (int k = 1; k<4; k++){
                if(checkAction(player, k, worker, point)){
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Check the action passed by elaborateCheckAction and call the relative power of limitation of the player to check if it is allowable
     * @param player is the player who is playing
     * @param idBlock if the id of the block to build, 0 if it wants to move
     * @param origin the start point
     * @param destination the destination of the action to check
     * @return true if the action is possible, false if it isn't possible
     */
    private boolean checkAction(Player player, int idBlock, Point origin, Point destination){
        if(idBlock == 0){ //It means that is a movement
            if (moveLimitation(player, origin, destination)){//Check the limitation
                return false;
            }
            //Check the power
            ArrayList<Action> actions = player.getCard().getPower().movement(currentGame.getMap(), origin, destination, currentGame.getCurrentTurn());
            //Returns true if there is an action in the actions returned by the power
            return !actions.isEmpty();
        }else { //It means that is a building action
            if(!blockCheck(idBlock)){ //Check if block is available
                return false;
            }
            if (buildLimitation(player, origin, destination)){//Check the limitation
                return false;
            }
            //Check the power
            ArrayList<Action> actions = player.getCard().getPower().build(currentGame.getMap(), origin, destination, currentGame.getCurrentTurn(), idBlock);
            //Returns true if there is an action in the actions returned by the power
            return !actions.isEmpty();
        }
    }

    /**
     * This method get the id of the worker that a player is bonded to use
     * @return the id (1 or 2) of the worker
     */
    private int getMyActionWorkerId(){
        ArrayList<Action> actions = currentGame.getCurrentTurn().getPhases().get(0).getActions();
        //The last action in a phase is always the player action or if there is a limitation, i have to search the first non limitation action
        if(actions.size()>1 && actions.get(actions.size()-1).getId()==3){
            int i = actions.size()-1;
            while (actions.get(i).getId()==3){
                i--;
            }
            return actions.get(i).getWorkerID();
        }
        return actions.get(actions.size()-1).getWorkerID();
    }

    /**
     * Check if the moving action can be done, and in the positive case, the action will be performed by the executor
     * @param username is the playing player username
     * @param origin is the builder worker point
     * @param destination is the moving point
     * @return true if the action was right and has been performed, otherwise false
     */
    public boolean moveTo(String username, Point origin, Point destination){
        //Match the correct player
        Player player = getCurrentGame().getPlayer(username);

        //Check the moving limitations, if the player is limited, return immediately false
        if(moveLimitation(player, origin, destination)){
            return false;
        }

        //Check in the power if he can move there
        ArrayList<Action> actions = player.getCard().getPower().movement(currentGame.getMap(), origin, destination, currentGame.getCurrentTurn());

        //If there are action that can be performed, are performed by the executor
        if(!actions.isEmpty()){
            executor.performAction(actions);
            return true;
        }
        return false;
    }

    /**
     * Check if the building action can be done, and in the positive case, the action will be performed by the executor
     * @param username is the playing player username
     * @param idBlock is the if of the block to build
     * @param builder is the builder worker point
     * @param destination is the building point
     * @return true if the action was right and has been performed, otherwise false
     */
    public boolean buildTo(String username, int idBlock, Point builder, Point destination){
        //Match the correct player
        Player player = getCurrentGame().getPlayer(username);

        //Check if block is available
        if(!blockCheck(idBlock)){
            return false;
        }

        //Check the building limitations, if the player is limited, return immediately false
        if(buildLimitation(player, builder, destination)){
            return false;
        }

        //Call the power
        ArrayList<Action> actions = player.getCard().getPower().build(currentGame.getMap(), builder, destination, currentGame.getCurrentTurn(), idBlock);

        //If there are action that can be performed, are performed by the executor
        if(!actions.isEmpty()){
            executor.performAction(actions);
            return true;
        }
        //If the action can't be done
        return false;
    }

    /**
     * Check if the player has win as soon as he has move
     * @param username is the playing player username
     * @param builder is the point of the builder to check
     * @return true if the player win, otherwise false
     */
    public boolean hasWin(String username, Point builder){
        //Match the correct player
        Player player = getCurrentGame().getPlayer(username);

        //Check the limitation to the player (permanent) if he is limited, return immediately false
        for (Limitation limitation : player.getLimitations()){
            if(limitation.victoryLimit(currentGame.getMap(), builder)){
                return false;
            }
        }

        //Check the limitation to the player's turn if he is limited, return immediately false
        for (Limitation limitation : currentGame.getCurrentTurn().getLimitations()){
            if(limitation.victoryLimit(currentGame.getMap(), builder)){
                return false;
            }
        }

        //Check if the player hasWin
        return player.getCard().getPower().victoryCondition(currentGame.getMap(), builder, currentGame.getCurrentTurn());
    }

    /**
     * Check if there is a limitation in the moving action
     * @param player is the player who is playing
     * @param origin is the worker point
     * @param destination is the moving point
     * @return true if the player is limited (can't do the action), otherwise false
     */
    private boolean moveLimitation(Player player, Point origin, Point destination){
        //Check the limitation to the player (permanent) if he is limited, return immediately false
        for (Limitation limitation : player.getLimitations()){
            if(limitation.movementLimit(currentGame.getMap(), origin, destination)){
                return true;
            }
        }

        //Check the limitation to the player's turn if he is limited, return immediately false
        for (Limitation limitation : currentGame.getCurrentTurn().getLimitations()){
            if(limitation.movementLimit(currentGame.getMap(), origin, destination)){
                return true;
            }
        }
        return false;
    }

    /**
     * Check if there is a limitation in the building action
     * @param player is the player who is playing
     * @param origin is the worker point
     * @param destination is the building point
     * @return true if the player is limited (can't do the action), otherwise false
     */
    private boolean buildLimitation(Player player, Point origin, Point destination){
        //Check the limitation to the player (permanent) if he is limited, return immediately false
        for (Limitation limitation : player.getLimitations()){
            if(limitation.buildLimit(currentGame.getMap(), origin, destination)){
                return true;
            }
        }

        //Check the limitation to the player's turn if he is limited, return immediately false
        for (Limitation limitation : currentGame.getCurrentTurn().getLimitations()){
            if(limitation.buildLimit(currentGame.getMap(), origin, destination)){
                return true;
            }
        }
        return false;
    }

    /**
     * Add a player to the game
     * @param userId is the username of the player to add to the game
     * @return true if the player is added correctly, otherwise false
     */
    public boolean addPlayer(String userId){
        Player p = new Player(userId);
        if (currentGame.getPlayersLeft()>0) {
            currentGame.getPlayers().add(p);
            return true;
        }else {
            return false;
        }
    }

    /**
     * @return the value of the boolean variable endTrun
     */
    public boolean endTurn(){
        return getCurrentTurn().isEndTurn();
    }

    /**
     * @return the current turn
     */
    public Turn getCurrentTurn(){
        return currentGame.getCurrentTurn();
    }

    /**
     * Add n turns according of the numeber of players in the game
     */
    public void addInitialTurns(){
        for(int i = 0; i<getNplayers(); i++){
            currentGame.addTurn(new Turn(i));
        }
    }

    /**
     * Add a new turn at the and of the turns when a player finish his own turn
     */
    public void addTurn(){
        currentGame.addTurn(new Turn(getCurrentTurn().getId()+getNplayers()));
    }

    /**
     * Set the current turn in game, that is the next one
     */
    public void setCurrentTurn(){
        currentGame.setCurrentTurn(currentGame.getTurns().get(getCurrentTurn().getId()+1));
    }

    /**
     * Set the first current turn that is the first turn in the ArrayList of turns
     */
    public void setFirstCurrentTurn(){
        currentGame.setCurrentTurn(currentGame.getTurns().get(0));
    }

    /**
     * Set the name to the turn of the next player who have to play
     * @param username of the next playing player
     */
    public void addNextTurnName(String username){
        currentGame.getTurns().get(getCurrentTurn().getId()+1).setOwner(username);
    }

    /**
     * Add the name of the first playing player to his turn
     * @param username the username of the first player
     */
    public void addFirstPlayerTurnName(String username){
        currentGame.getTurns().get(0).setOwner(username);
    }

    /**
     * @return the position of the challenger in the Players ArrayList
     */
    public int getChallenger(){
        return currentGame.getChallenger();
    }

    /**
     * When receive the position of a player, returns the player name in that position
     * @param i is the position of the player wanted
     * @return the player name
     */
    public String getPlayerName(int i) {
        return this.currentGame.getPlayers().get(i).getUserId();
    }

    /**
     * @return the index of all the card in the deck
     */
    public ArrayList<Integer> getAllCardsIndex() {
        ArrayList<Integer> indexes = new ArrayList<>();
        for (Card card : currentGame.getDeck()){
            indexes.add(card.getId());
        }
        return indexes;
    }

    /**
     * @return all the card in the deck
     */
    public ArrayList<Card> getAllCards() {
        return currentGame.getDeck();
    }

    /**
     * @return the number of the players in the game
     */
    public int getNplayers() {
        return currentGame.getNPlayers();
    }

    /**
     * @return the ArrayList of all the player names in the game
     */
    public ArrayList<String> getPlayerNames() {
        ArrayList<String> names = new ArrayList<>();
        for (Player p : currentGame.getPlayers()){
            names.add(p.getUserId());
        }
        return names;
    }

    /**
     * @return the ArrayList of the chosenCards
     */
    public ArrayList<Card> getChosenCards(){
        return currentGame.getChosenCards();
    }

    /**
     * Setter of the chosenCards
     * @param cards ArrayList of card to set
     */
    public void setChosenCards(ArrayList<Card> cards){
        currentGame.setChosenCards(cards);
    }

    /**
     * Check if the cards in the arraylist are available in the deck
     * @param cards the list of cards to check
     * @return true if the cards are all in the deck, otherwise false
     */
    public boolean areCardsAvailable(ArrayList<Card> cards){
        for(Card card : cards){
            if (!currentGame.getDeck().contains(card)){
                return false;
            }
        }
        return true;
    }

    /**
     * Check if the card is in the chosen cards
     * @param cards the list of cards to check
     * @return true if the card is available, otherwise false
     */
    public boolean areCardsInChosenCards(ArrayList<Card> cards){
        for(Card card : cards){
            if (!currentGame.getChosenCards().contains(card)){
                return false;
            }
        }
        return true;
    }

    /**
     * @return the ArrayList of the avaiable colors
     */
    public ArrayList<Integer> getAvailableColors(){
        return currentGame.getAvailableColors();
    }

    /**
     * @return the current map of the game
     */
    public Spot[][] getMap(){
        return currentGame.getMap();
    }

    /**
     * @return the ArrayList of the left Blocks
     */
    public ArrayList<Integer> getLeftBlock(){
        return currentGame.getLeftBlocks();
    }

    /**
     * Setter of the first player position
     * @param i the index of the first player postion
     */
    public void setFirstPlayer(int i){
        currentGame.setFirstPlayer(i);
    }

    /**
     * @return the position of the first plaeyr
     */
    public int getFirstPlayer(){
        return currentGame.getFirstPlayer();
    }

    /**
     * @param username the username of the player
     * @return the position of the player
     */
    public int getPlayerPosition(String username){
        return currentGame.getPlayerPosition(username);
    }

    /**
     * @param username is the username of the player
     * @return the username's Player class
     */
    public Player getPlayer(String username){
        return currentGame.getPlayer(username);
    }

    /**
     * This method set a card to the player how choose that card
     * @param card card chosen
     * @param username username of the player
     */
    public void setCardToAPlayer(Card card, String username){
        for(Player player : currentGame.getPlayers()){
            if(player.getUserId().equals(username))player.setCard(card);
        }
    }

    /**
     * @return the arraylist of card index of the player, in the order of the player ArrayList
     */
    public ArrayList<Integer> getPlayerCardInOrder(){
        ArrayList<Integer> cards = new ArrayList<>();
        for (Player player: currentGame.getPlayers()){
            cards.add(player.getCard().getId());
        }
        return cards;
    }

    /**
     * Remove a card from the ArrayList of ChosenCards
     * @param card is the card that must to be removed
     */
    public void pullCardFromChosenCards(Card card){
        int i = 0;
        for(Card cardSelect : currentGame.getChosenCards()){
            if(cardSelect.equals(card)){
                currentGame.pullCardFromChosenCards(i);
                break;
            }
            i++;
        }
    }

    /**
     * This method set permanent limitations to the player/players in the game, not to the person who call the method
     * @param limitation is the limitation to be set to the player/players
     * @param username is the username of the player who impose his limitation
     */
    public void setPermanentLimitation(Limitation limitation, String username){
        for(Player player: currentGame.getPlayers()){
            if (!player.getUserId().equals(username)){
                player.addLimitation(limitation);
            }
        }
    }

    /**
     * This method remove a color in the list of chosen color
     * @param colorToRemove is the color to remove
     */
    public void removeColor(Integer colorToRemove){
        int i = 0;
        for(Integer color : currentGame.getAvailableColors()){
            if(color.equals(colorToRemove)){
                currentGame.removeColor(i);
                break;
            }
            i++;
        }
    }

    /**
     * Check if the spot in the map is free from players
     * @param p is the point to check
     * @return true if the spot is free from workers, otherwise false
     */
    public boolean isFreeFromWorker(Point p){
        return isFree(getMapSpot(currentGame.getMap(), p));
    }

    /**
     * Check if the two point passed are in the map
     * @param point1 first point to check
     * @param point2 second point to check
     * @return true if both are in the map, otherwise false
     */
    public boolean inMap(Point point1, Point point2){
        return MapUtility.inMap(point1, currentGame.getMap()) && MapUtility.inMap(point2, currentGame.getMap());
    }

    /**
     * @return the class undo
     */
    public Undo getUndo(){
        return undo;
    }

    /**
     * Check if the block is available or not
     */
    private boolean blockCheck(int idBlock){
        if(idBlock>=1 && idBlock <=5){
            return getCurrentGame().getLeftBlock(idBlock)>0;
        }
        return false;
    }

    /**
     * This method set a worker in his spot where the player put it in
     * @param p is the point where place the worker
     * @param color is the color chosen by the player
     * @param username username of the player who placed the worker
     * @param id is the id of the worker (1 or 2)
     */
    public void setWorker(Point p, int color, String username, int id){
        Spot worker= new Worker(getMapSpot(currentGame.getMap(),p),username,color, id);
        updateMap(currentGame.getMap(),p,worker);
    }

    /**
     * Remove the workers form the map when the player lost the game
     * @param worker1 his first worker to remove
     * @param worker2 his second worker to remove
     */
    public void removeWorkers(Point worker1, Point worker2){
        removeWorker(getMap(), worker1);
        removeWorker(getMap(), worker2);
    }

    /**
     * Remove a player form the game when he lost
     * @param username the player to remove
     */
    public void removePlayer(String username){
        //Reduce the number of the playing players
        currentGame.setNplayers(currentGame.getNPlayers()-1);
        //Remove the player from the player list
        currentGame.getPlayers().remove(getPlayerPosition(username));
    }

    /**
     * This method prepare the personal map for the loser, whit his workers already in the map
     * @param loser is the username of the loser
     * @return the new personalized map
     */
    public Spot[][] handleMapForLoser(String loser){
        //Create a new map
        Spot[][] newMap = Arrays.stream(currentGame.getMap()).map(Spot[]::clone).toArray(Spot[][]::new);
        //Match the player by the username
        Player player = getPlayer(loser);
        //Create the two workers and update the new map
        Worker worker1 = new Worker(getMapSpot(newMap, player.getWorker1()), loser, player.getColor(), 1);
        updateMap(newMap, getPlayer(loser).getWorker1(), worker1);
        Worker worker2 = new Worker(getMapSpot(newMap, getPlayer(loser).getWorker2()), loser, player.getColor(), 2);
        updateMap(newMap, getPlayer(loser).getWorker2(), worker2);
        return newMap;
    }
}
