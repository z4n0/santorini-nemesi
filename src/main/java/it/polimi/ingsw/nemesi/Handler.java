package it.polimi.ingsw.nemesi;

import it.polimi.ingsw.nemesi.cards.Card;
import it.polimi.ingsw.nemesi.limitations.Limitation;
import it.polimi.ingsw.nemesi.messages.*;

import java.awt.*;
import java.util.ArrayList;

public class Handler {
    /**
     * Is the controller for the game model
     */
    private Controller controller;

    /**
     * This is the message arrived from the playing client thread to handle
     */
    private Message currentMessage;

    /**
     * This is the answer for the current message
     */
    private Message currentAnswer;

    /**
     * This is the timer for the undo action
     */
    private long currentTimeMilliseconds;

    /**
     * This is the message when a player lost the connection and must notify all the other player
     */
    private Message connectionMessage;

    /**
     * This is the personal message for the loser
     */
    private Message messageForTheLoser;

    /**
     * This is the lock used by the thread in a game
     */
    private final Object lock1 = new Object();

    /**
     * This is the constructor of the class
     * @param controller is the controller for the game model
     */
    public void setController(Controller controller) {
        this.controller = controller;
        this.currentMessage = null;
        this.currentAnswer = null;
        this.connectionMessage = null;
    }

    /**
     * @return the lock used by the thread
     */
    public Object getLock(){
        return lock1;
    }

    /**
     * @return the controller of the game
     */
    public Controller getController() {
        return controller;
    }

    /**
     * This method add a player to a game using the controller
     * @param userId is the username of the player to add
     * @return true if it works, otherwise false
     */
    public boolean addPlayer(String userId){
        return controller.addPlayer(userId);
    }

    /**
     * @return the number of player in a game
     */
    public int getNPlayers(){
        return controller.getCurrentGame().getNPlayers();
    }

    /**
     * @return the number of the player that left before the start of the match
     */
    public int getLeftPlayers(){
        return controller.getCurrentGame().getPlayersLeft();
    }

    /**
     * It became true when the game is full of player
     * @return true if the game is ready to start, otherwise false
     */
    public synchronized boolean isReady() {
        boolean ready = controller.getCurrentGame().getPlayersLeft()==0;
        //The last one who call this method set the new currentMessage that will be send at the start of the game of the first
        if (ready && currentMessage == null) currentMessage = new ChooseCardServer(controller.getPlayerName(controller.getChallenger()),controller.getAllCardsIndex(),controller.getNplayers(),false,controller.getPlayerNames());
        return ready;
    }

    /**
     * @return the currentMessage in the Handler, is read by all the threads
     */
    public Message getMessage(){
        return currentMessage;
    }

    /**
     * When a thread get an answer from client, it set that answer here
     * @param answer is the answer received from the client
     */
    public void setAnswer(Message answer){
        this.currentAnswer = answer;
        handleAnswer(currentAnswer);
        if(currentMessage.getCanDo() && !controller.getUndo().getUndoAction()){ //If the move is allowable the timer for the undo starts
            currentTimeMilliseconds = System.currentTimeMillis();
        }
        controller.getUndo().undoActionFinished();
     }

    /**
     * This method is called if some thread have a connection problem with his own client
     * and it set the connectionMessage
     * @param username is the person who had a connection problem
     */
     public void connectionProblem(String username){
        this.connectionMessage = new ConnectionLost(username);
        currentMessage = connectionMessage;
     }

    /**
     * This method handle the various messages
     * @param msg is the message to handle
     */
    private void handleAnswer(Message msg){
        if(msg.getID()==2)handleMessage2(msg);
        if(msg.getID()==3)handleMessage3(msg);
        if(msg.getID()==4)handleMessage4(msg);
        if(connectionMessage!=null){ //If there is a connection problem I have to notify every player
            currentMessage = connectionMessage;
        }

    }

    /**
     * This method handle the message2, that is the moment of choosing cards and the choosing of the first player
     * @param msg is the message to handle
     */
    private void handleMessage2(Message msg){
        if (controller.getChosenCards()==null){ //If chosen cards is empty, it means that is the challenger that have chosen the cards
            if (msg.getCards()!= null && msg.getCards().size()==controller.getNplayers() && areDifferent(msg.getCards())){
                //Getting the chosen cards by the ID
                ArrayList<Card> chosenCards = getCardsFromId(msg.getCards());
                if (chosenCards.size()==controller.getNplayers() && controller.areCardsAvailable(chosenCards)){
                    controller.setChosenCards(chosenCards);
                    currentMessage = new ChooseCardServer(getNextPlayer(controller.getChallenger()),getIdsFromCards(controller.getChosenCards()),1,false,controller.getPlayerNames());
                }
            }
        }else if(controller.getChosenCards().size()==3){
            if(msg.getCards()!=null && msg.getCards().size()==1){
                //Getting the chosen cards by the ID
                ArrayList<Card> chosenCard = getCardsFromId(msg.getCards());
                if(chosenCard.size()==1 && controller.areCardsAvailable(chosenCard) && controller.areCardsInChosenCards(chosenCard)){
                    //I have to assign the chosen card to the player who chose it
                    controller.setCardToAPlayer(chosenCard.get(0), msg.getUsername());
                    //If the chosen card have a permanent limitation, it must be applied
                    if (chosenCard.get(0).getLimitations().size()!=0){
                        applyPermanentLimitations(chosenCard.get(0).getLimitations(), msg.getUsername());
                    }
                    //removing the choosing card from the chosenCards
                    controller.pullCardFromChosenCards(chosenCard.get(0));
                    //Send the message to the next player
                    currentMessage = new ChooseCardServer(getNextPlayer(controller.getPlayerPosition(msg.getUsername())), getIdsFromCards(controller.getChosenCards()), 1, false, controller.getPlayerNames());
                }
            }
        }else if(controller.getChosenCards().size()==2) {
            if (msg.getCards() != null && msg.getCards().size() == 1) {
                //Getting the chosen cards by the ID
                ArrayList<Card> chosenCard = getCardsFromId(msg.getCards());
                if (chosenCard.size() == 1 && controller.areCardsAvailable(chosenCard) && controller.areCardsInChosenCards(chosenCard)) {
                    //I have to assign the chosen card to the player who chose it
                    controller.setCardToAPlayer(chosenCard.get(0), msg.getUsername());
                    //If the chosen card have a permanent limitation, it must be applied
                    if (chosenCard.get(0).getLimitations().size()!=0){
                        applyPermanentLimitations(chosenCard.get(0).getLimitations(), msg.getUsername());
                    }
                    //removing the choosing card from the chosenCards
                    controller.pullCardFromChosenCards(chosenCard.get(0));
                    //Assigning the remaining card to the challenger
                    controller.setCardToAPlayer(controller.getChosenCards().get(0), controller.getPlayerName(controller.getChallenger()));
                    if (chosenCard.get(0).getLimitations().size()!=0){
                        applyPermanentLimitations(chosenCard.get(0).getLimitations(), controller.getPlayerName(controller.getChallenger()));
                    }
                    //This is the message to the challenger to choose the first player
                    currentMessage = new ChooseCardServer(controller.getPlayerName(controller.getChallenger()), null, 0 ,true, controller.getPlayerNames());
                }
            }
        }else if (msg.getCards()==null && msg.getFirstPlayer()!=null){
            //Set the first player as first in the player list
            if(controller.getPlayerNames().contains(msg.getFirstPlayer())){ //check if the player is in the list
                controller.setFirstPlayer(controller.getPlayerPosition(msg.getFirstPlayer()));
                //send the message to the first player to choose the color an place his workers
                currentMessage = new ChooseColorAndPlaceWorkersServer(controller.getPlayerNames().get(controller.getFirstPlayer()), "Choose your color and place your two workers", controller.getAvailableColors(), controller.getPlayerNames(), controller.getPlayerCardInOrder(), controller.getMap());
            }
        }
        //If there is an error in the previous "if" the current message remain the same and the command is resend to the player...
    }

    /**
     * This method handle the message3, that is the moment of choosing the color and placing the workers
     * @param msg is the message to handle
     */
    private void handleMessage3(Message msg){
        //If the last player sent me a message -->everybody has set their workers
        boolean isLastPlayer = msg.getUsername().equals(controller.getPlayerNames().get((controller.getFirstPlayer()+controller.getNplayers()-1)%controller.getNplayers()));
        //check Point & Color validity
         if(msg.getPoint1() != null && msg.getPoint2() != null && !(msg.getPoint1().equals(msg.getPoint2()))) {
             //Point must be in map
             if (controller.inMap(msg.getPoint1(), msg.getPoint2())) {
                 //Point must be free form workers
                 if (controller.isFreeFromWorker(msg.getPoint1()) && controller.isFreeFromWorker(msg.getPoint2())) {
                     //check color validity
                     if (msg.getColor() != 0 && (controller.getCurrentGame().getAvailableColors()).contains(msg.getColor())){
                         //remove chosenColor
                         controller.removeColor(msg.getColor());
                         //Set the color to the player
                         setColorToAPlayer(msg.getUsername(), msg.getColor());
                         //set Workers in the map
                         controller.setWorker(msg.getPoint1(), msg.getColor(), msg.getUsername(), 1);
                         controller.setWorker(msg.getPoint2(), msg.getColor(), msg.getUsername(), 2);
                         //set Workers to the player
                         setWorkerToAPlayer(msg.getUsername(), msg.getPoint1());
                         setWorkerToAPlayer(msg.getUsername(), msg.getPoint2());
                         if(!isLastPlayer){//If it's not the last player I have to send the message to the next one
                             currentMessage = new ChooseColorAndPlaceWorkersServer(getNextPlayer(controller.getPlayerPosition(msg.getUsername())), "Choose colors and place your workers", controller.getAvailableColors(), controller.getPlayerNames(), controller.getPlayerCardInOrder(), controller.getMap());
                         }
                         else {//I prepare everything for the start of the game
                             controller.addInitialTurns();
                             controller.addFirstPlayerTurnName(controller.getPlayerNames().get(controller.getFirstPlayer()));
                             controller.setFirstCurrentTurn();
                             if(controller.canDoAMovement(controller.getCurrentTurn().getOwner())){//Check if he can move
                                 currentMessage = new GameServer(controller.getPlayerNames().get(controller.getFirstPlayer()), controller.getMap(),"Game is ready to start", controller.getPlayerCardInOrder(), controller.getPlayerNames(),true,false, controller.getLeftBlock());
                             }else{
                                 handleNotCanDoAMovement();
                             }
                         }
                    }
                }
            }
        }
    }

    /**
     * This method handle the message4, that is the real game
     * @param msg is the message to handle
     */
    private void handleMessage4(Message msg){
        boolean canDo = false;
        boolean hasWin;
        //Check if the username in the message is the username of the player that is playing
        if (msg.getUsername().equals(controller.getCurrentTurn().getOwner())) {
            if(msg.getUndo()){//If the message is an undo message
                handleUndo(msg);
            }
            if(!msg.getEndTurn()) {
                //Check which kind of action it is
                if (msg.getPoint1() != null && msg.getPoint2() != null && msg.getIDBlock() == null) { //This means that the action is a moving action
                    //Check if the action is in the map
                    if (controller.inMap(msg.getPoint1(), msg.getPoint2())) {
                        canDo = controller.moveTo(msg.getUsername(), msg.getPoint1(), msg.getPoint2());
                    }
                    //Check if the move is allowable if the player has win
                    if (canDo) {
                        hasWin = controller.hasWin(msg.getUsername(), msg.getPoint2());
                        if (hasWin) { //If the player has win i prepare a message to notify everyone
                            currentMessage = new GameServer(msg.getUsername(), controller.getMap(), "You win!!!", controller.getPlayerCardInOrder(), controller.getPlayerNames(), true, true, controller.getLeftBlock());
                        } else {
                            doAnotherAction(msg);
                        }
                    } else {
                        //When an action is not allowable
                        currentMessage = new GameServer(msg.getUsername(), controller.getMap(), "You can't do this, try again", controller.getPlayerCardInOrder(), controller.getPlayerNames(), false, false, controller.getLeftBlock());
                    }
                } else if (msg.getIDBlock() != null && msg.getPoint1() != null && msg.getPoint2() != null) { //This means that the action is a building action
                    //This check if he can build
                    if (controller.inMap(msg.getPoint1(), msg.getPoint2())) {
                        canDo = controller.buildTo(msg.getUsername(), msg.getIDBlock(), msg.getPoint1(), msg.getPoint2());
                    }
                    if (canDo) {
                        doAnotherAction(msg);
                    } else {
                        //When an action is not allowable
                        currentMessage = new GameServer(msg.getUsername(), controller.getMap(), "You can't do this, try again", controller.getPlayerCardInOrder(), controller.getPlayerNames(), false, false, controller.getLeftBlock());
                    }
                }
            }else{//If the player hit the button "End turn"
                checkIfTurnIsFinished(msg);
            }
        }
    }

    /**
     * This method apply the permanent limitations to the opponents of the player how call the method
     * @param limitations the limitation to apply
     * @param username is the username of the player who impose his limitation
     */
    private void applyPermanentLimitations(ArrayList<Limitation> limitations, String username){
        for (Limitation limitation: limitations){
            if(limitation.isPermanent()){
                controller.setPermanentLimitation(limitation, username);
            }
        }
    }

    /**
     * Check if the player have finish his turn and if it is true, it prepare everything for the next turn,
     * else it send that he can't finish the turn
     * @param msg is the message to menage
     */
    private void checkIfTurnIsFinished(Message msg){
        if (controller.endTurn()) { //If he have finish to do actions
            controller.addTurn();
            controller.addNextTurnName(getNextPlayer(controller.getPlayerPosition(msg.getUsername())));
            controller.setCurrentTurn();
            if(controller.canDoAMovement(controller.getCurrentTurn().getOwner())){//Check if he can move
                currentMessage = new GameServer(getNextPlayer(controller.getPlayerPosition(msg.getUsername())), controller.getMap(), "It's your turn, please do your action", controller.getPlayerCardInOrder(), controller.getPlayerNames(), true, false, controller.getLeftBlock());
            } else {
                handleNotCanDoAMovement();
            }
        } else { //If the turn can't end, he must still play
            currentMessage = new GameServer(msg.getUsername(), controller.getMap(), "You can't end your turn", controller.getPlayerCardInOrder(), controller.getPlayerNames(), false, false, controller.getLeftBlock());
        }
    }

    /**
     * Check if the player can do another action
     * @param msg is the message to menage
     */
    private void doAnotherAction(Message msg){
        if(controller.canDoAMovement(controller.getCurrentTurn().getOwner()) || controller.getCurrentTurn().isEndTurn()){
            currentMessage = new GameServer(msg.getUsername(), controller.getMap(), "It's your turn, please do your action", controller.getPlayerCardInOrder(), controller.getPlayerNames(), true, false, controller.getLeftBlock());
        }else{
            handleNotCanDoAMovement();
        }
    }

    /**
     *This method handle when arrive the message with the undo command
     * @param msg is the message to menage
     */
    private void handleUndo(Message msg){
        //Check if there is an action to revert and the player is in time
        if(controller.getCurrentTurn().getPhases().size()!=0 && currentTimeMilliseconds+5000>System.currentTimeMillis()){
            //Performing the undo
            controller.getUndo().undoAction(controller.getCurrentGame());
            //Reset the timer
            currentTimeMilliseconds=-5001;
            controller.getUndo().undoActionDone();
            currentMessage = new GameServer(msg.getUsername(), controller.getMap(), "It's your turn, please do a movement", controller.getPlayerCardInOrder(), controller.getPlayerNames(), true, false, controller.getLeftBlock());
        }else{//Handle if he can't undo
            currentMessage = new GameServer(msg.getUsername(), controller.getMap(), "You can't do this, try again", controller.getPlayerCardInOrder(), controller.getPlayerNames(), false, false, controller.getLeftBlock());
        }
    }

    /**
     * This method handle when a player can't do anything more
     */
    private void handleNotCanDoAMovement(){
        if(controller.getNplayers()-1==1){//This means that the remaining player win
            currentMessage = new GameServer(getNextPlayer(controller.getPlayerPosition(controller.getCurrentTurn().getOwner())),controller.getMap(), null,controller.getPlayerCardInOrder(), controller.getPlayerNames(), true, true, controller.getLeftBlock(), true, controller.getCurrentTurn().getOwner());
        }else{//I send the normal message to the playing player with the name of the player who lost
            currentMessage = new GameServer(getNextPlayer(controller.getPlayerPosition(controller.getCurrentTurn().getOwner())), controller.getMap(), null,controller.getPlayerCardInOrder(), controller.getPlayerNames(), true, false, controller.getLeftBlock(), true, controller.getCurrentTurn().getOwner());
            setMessageForLoser(currentMessage);
            controller.addTurn();
            controller.addNextTurnName(getNextPlayer(controller.getPlayerPosition(controller.getCurrentTurn().getOwner())));
            controller.removePlayer(controller.getCurrentTurn().getOwner());
            controller.setCurrentTurn();
        }
    }

    /**
     *This method return the card when receive in input an arraylist of the relative indexes
     * @param indexes is the list of cards index
     * @return an ArrayList of Card
     */
    private ArrayList<Card> getCardsFromId(ArrayList<Integer> indexes){
        ArrayList<Card> chosenCards = new ArrayList<>();
        for (int i :indexes){
            for (Card c : controller.getAllCards()){
                if (c.getId()==i)chosenCards.add(c);
            }
        }
        return chosenCards;
    }

    /**
     * This method return the card indexes when receive in input an arraylist of cards
     * @param cards is the list of cards
     * @return an ArrayList of card index
     */
    private ArrayList<Integer> getIdsFromCards(ArrayList<Card> cards){
        ArrayList<Integer> indexes = new ArrayList<>();
        for (Card c :cards){
            indexes.add(c.getId());
        }
        return indexes;
    }

    /**
     * This method get in input the position of the current player and return the position of the next player
     * @param i is the position of the playing player
     * @return the username of the next player that has to play
     */
    private String getNextPlayer(int i){
        return controller.getPlayerName((i+1)%controller.getNplayers());
    }

    /**
     * This method check if the cards in the arraylist are different
     * @param cards is the list of the card to check
     * @return true if the cards are different, otherwise false
     */
    private boolean areDifferent(ArrayList<Integer> cards){
        for (int i = 0; i<cards.size(); i++){
            for (int j = i+1; j<cards.size(); j++){
                if (cards.get(i).equals(cards.get(j))){
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * This method set a worker to a player
     * @param username is the player
     * @param point is the point of the worker that has to be set
     */
    private void setWorkerToAPlayer(String username, Point point){
        Player player = controller.getPlayer(username);
        if (player.getWorker1()==null){
            player.setWorker1(point);
        }else {
            player.setWorker2(point);
        }
    }

    /**
     * This method set a color to a player
     * @param username is the username of the player
     * @param color is the color chosen by the player
     */
    private void setColorToAPlayer(String username, int color){
        Player player = controller.getPlayer(username);
        player.setColor(color);
    }

    /**
     * This method set the message for the loser where his workers are still there and not cancelled
     * This new message is saved in messageFotTheLoser
     * @param msg is the message to modify
     */
    private void setMessageForLoser(Message msg){
        this.messageForTheLoser = new GameServer(msg.getUsername(), getController().handleMapForLoser(msg.getLoser()), msg.getMessage(), msg.getCards(), msg.getUsernames(), msg.getCanDo(), msg.getHasWin(), msg.getLeftBlocks(), msg.getHasLost(), msg.getLoser());
    }

    /**
     * @return the message for the loser
     */
    public Message getMessageForTheLoser(){
        return messageForTheLoser;
    }
}
