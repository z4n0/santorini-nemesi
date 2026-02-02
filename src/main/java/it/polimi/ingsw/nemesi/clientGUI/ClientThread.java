package it.polimi.ingsw.nemesi.clientGUI;

import it.polimi.ingsw.nemesi.messages.*;

import java.awt.*;
import java.io.IOException;
import java.io.*;
import java.net.ConnectException;
import java.net.Socket;
import java.util.ArrayList;

/**
 * This is the thread that communicate with the socket of the server
 */
public class ClientThread extends Thread{
    /**
     * This is the socket connection
     */
    private Socket socket;

    /**
     * This is the connection port
     */
    public static int PORT = 30020;

    /**
     * Is the message recieved from the server to handle
     */
    private Message currentMessage;

    /**
     * Is the player username
     */
    private String owner;

    /**
     * Reminds me if I'm in the first part of the game
     */
    private boolean mapVisualization;

    /**
     * This is the input stream of the socket
     */
    ObjectInputStream ois;

    /**
     * This is the output stream of the socket
     */
    ObjectOutputStream oos;

    /**
     * This is the controller of the GUI
     */
    ViewController viewController;

    /**
     * This is the constructor of the client thread
     * @param viewController is the controller of the GUI
     */
    public ClientThread(ViewController viewController) {

        try {
            socket = new Socket("localhost", PORT);
            oos = new ObjectOutputStream(socket.getOutputStream());
            InputStream ins =socket.getInputStream();
            ois = new ObjectInputStream(ins);
            this.currentMessage = null;
            this.mapVisualization = false;
            this.viewController=viewController;
        }catch(ConnectException e){
            viewController.showWaitingScreen("Server offline", false);
            currentMessage = new ConnectionLost("asd");
        }catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * This is the typical run of the thread
     * Every method is a phase of the game, if there is an error you arrive directly to the last one that is the connection error
     */
    @Override
    public void run() {
        try {
            if(currentMessage == null) {
                askUsername();

                askNPlayer();

                viewController.showWaitingScreen("Waiting for players", true);
                receiveMessage();

                chooseCards();

                chooseColorAndPlaceWorkers();

                game();

                //The last message to handle
                ConnectionLost();
                close();
            }
        }catch (InterruptedException e) {
            e.printStackTrace();
        }
    }


    /**
     * This method handle the asking of the username
     * @throws InterruptedException is the exception of the view controller
     */
    private void askUsername() throws InterruptedException {
        receiveMessage();
        while (currentMessage.getID() == 1 && !currentMessage.getIsUsernameValid()) {
            String data = viewController.askUsername();
            sendMessage(new StartClient(data, 0));
            receiveMessage();
        }
        this.owner = currentMessage.getUsername();
    }

    /**
     * This handle the asking of the number of player
     * @throws InterruptedException is the exception of the view controller
     */
    private void askNPlayer() throws InterruptedException {
        while (currentMessage.getID() == 1 && currentMessage.getChooseNOfPlayer()) {
            int numPlayer = 0;
            while (!(numPlayer == 2 || numPlayer == 3)) {
                numPlayer = viewController.askNPlayers();
            }
            sendMessage(new StartClient(owner, numPlayer));
            receiveMessage();
        }
    }

    /**
     * This handle the choosing of the cards
     * @throws InterruptedException is the exception of the view controller
     */
    private void chooseCards() throws InterruptedException {
        while (currentMessage.getID()==2){
            if (currentMessage.getCards()!=null) {
                if (currentMessage.getUsername().equals(owner)) {
                    ArrayList<Integer> chosenCards = new ArrayList<>();
                    chosenCards = viewController.askCards(currentMessage.getCards(), currentMessage.getNCardToChoose());
                    sendMessage(new ChooseCardClient(owner, chosenCards, null));
                } else {
                    if (currentMessage.getNCardToChoose() > 1) {
                        viewController.showWaitingScreen(currentMessage.getUsername() + ", the challenger, is choosing the cards",true);
                    } else {
                        viewController.showWaitingScreen(currentMessage.getUsername() + " is choosing a card",true);
                    }
                }
            }
            if(currentMessage.getChooseTheFirst()){
                if(currentMessage.getUsername().equals(owner)){
                    String player = viewController.askFirstPlayer(currentMessage.getUsernames());
                    sendMessage(new ChooseCardClient(owner, null, player));
                }else{
                    viewController.showWaitingScreen("Choosing the first player",true);
                }
            }
            receiveMessage();
        }
    }

    /**
     * This handle the choosing of the color and the placing of the workers in the map
     * @throws InterruptedException is the exception of the view controller
     */
    private void chooseColorAndPlaceWorkers() throws InterruptedException {
        while (currentMessage.getID()==3){
            mapVisualization = true;
            if(currentMessage.getUsername().equals(owner)){
                int color = viewController.askColor(currentMessage.getColors());
                viewController.updateMapView(currentMessage.getMap(),currentMessage.getLeftBlocks());
                ArrayList<Point> workerPlaces = viewController.placeWorkers(currentMessage.getUsernames(),currentMessage.getCards());
                //Send the message
                sendMessage(new ChooseColorAndPlaceWorkersClient(owner, color, workerPlaces.get(0), workerPlaces.get(1)));
            }else {
                viewController.updateMapView(currentMessage.getMap(),currentMessage.getLeftBlocks());
                viewController.showMapHud(currentMessage.getUsernames(), currentMessage.getCards());
                viewController.setMessageOnMap("The player " + currentMessage.getUsername() + " is placing his workers");
            }
            receiveMessage();
        }
    }

    /**
     * This is the real game loop
     * @throws InterruptedException is the exception of the view controller
     */
    private void game() throws InterruptedException {
        while (currentMessage.getID() == 4){ //The game continue until the message id is different from 4
            if(!currentMessage.getHasWin()) {
                if(currentMessage.getHasLost()){
                    if(currentMessage.getLoser().equals(owner)){
                        viewController.updateMapView(currentMessage.getMap(),currentMessage.getLeftBlocks());
                        viewController.hideControls();
                        viewController.setMessageOnMap("You lost");
                        break;
                    }
                }
                if (currentMessage.getUsername().equals(owner)) {
                    viewController.updateMapView(currentMessage.getMap(),currentMessage.getLeftBlocks());
                    if(currentMessage.getHasLost()){
                        viewController.setMessageOnMap("The player " + currentMessage.getLoser() + " can't move, so he lost");
                        Thread.sleep(5000);
                    }
                    if(currentMessage.getCanDo()){
                        viewController.setMessageOnMap("It's your turn");
                    }else{
                        viewController.setMessageOnMap("Action not correct");
                    }
                    UIAction action = viewController.askAction();
                    if(action.isUndo()) {
                        sendMessage(new GameClient(owner, null, null, 0, false, true));
                    }else if(action.isEndTurn()){
                        sendMessage(new GameClient(owner, null, null, 0, true, false));
                    } else if(action.getIDBlock()==null){//This means that is a move
                        sendMessage(new GameClient(owner, action.getPoints().get(0), action.getPoints().get(1), action.getIDBlock(), action.isEndTurn(), action.isUndo()));
                    }else{//This means that is a build
                        sendMessage(new GameClient(owner, action.getPoints().get(0), action.getPoints().get(1), action.getIDBlock(), action.isEndTurn(), action.isUndo()));
                    }
                } else {
                    viewController.updateMapView(currentMessage.getMap(),currentMessage.getLeftBlocks());
                    if(currentMessage.getHasLost()){
                        viewController.setMessageOnMap("The player " + currentMessage.getLoser() + " can't move, so he lost");
                        Thread.sleep(5000);
                    }
                    viewController.setMessageOnMap(currentMessage.getUsername() + " is playing, please wait");
                    viewController.hideControls();
                }
                receiveMessage();
            }else{
                printWin();
                break;
            }
        }
    }

    /**
     * This handle the win
     */
    private void printWin(){
        if(currentMessage.getHasLost()){
            if (currentMessage.getLoser().equals(owner)){
                viewController.updateMapView(currentMessage.getMap(),currentMessage.getLeftBlocks());
                viewController.hideControls();
                viewController.setMessageOnMap("You lost because you can't move, the player " + currentMessage.getUsername() + "win the match");
            }else {
                viewController.updateMapView(currentMessage.getMap(),currentMessage.getLeftBlocks());
                viewController.hideControls();
                try {
                    for (int i=0; i<10; i++) {
                        viewController.setMessageOnMap("The player " + currentMessage.getLoser() + " lost");
                        Thread.sleep(2000);
                        viewController.setMessageOnMap("!!!!!!!!!!!!You win this match!!!!!!!!!!!!");
                        Thread.sleep(2000);
                    }
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }else {
            if (currentMessage.getUsername().equals(owner)) {
                viewController.updateMapView(currentMessage.getMap(),currentMessage.getLeftBlocks());
                viewController.hideControls();
                viewController.setMessageOnMap("!!!!!!!!!!!!You win this match!!!!!!!!!!!!");
            } else {
                viewController.updateMapView(currentMessage.getMap(),currentMessage.getLeftBlocks());
                viewController.hideControls();
                viewController.setMessageOnMap("The player " + currentMessage.getUsername() + " win the match");
            }
        }
    }

    /**
     * This handle the lost of the connection
     */
    private void ConnectionLost(){
        if (currentMessage.getID()==5){
            if(mapVisualization){
                if(currentMessage.getUsername() ==null || currentMessage.getUsername().equals(owner)){
                    viewController.hideControls();
                    viewController.setMessageOnMap("You lost connection, game finished...");
                }else {
                    viewController.hideControls();
                    viewController.setMessageOnMap("The player: " + currentMessage.getUsername() + " disconnected, game finished...");
                }
            }else{
                if(currentMessage.getUsername() == null || currentMessage.getUsername().equals(owner)){
                    viewController.showWaitingScreen("You lost connection, game finished...", false);
                }else {
                    viewController.showWaitingScreen("The player: " + currentMessage.getUsername() + " disconnected, game finished...", false);
                }
            }
        }
    }

    /**
     * This method send the message to the server whatever the message is
     * @param message is the message to send to the server
     */
    private void sendMessage(Message message){ //Send the message, whatever message is

        try {
            oos.reset();
            oos.writeObject(message);
            oos.flush();
        } catch (IOException e) {
            currentMessage = new ConnectionLost(owner);
        }

    }

    /**
     * This method receive the message from the server, whatever the message is and set it in current message
     */
    private void receiveMessage(){//Receive a message, whatever the message is

        try {
            Message message = (Message) ois.readObject();
            currentMessage = message;
        }catch (IOException | ClassNotFoundException e){
            currentMessage = new ConnectionLost(owner);
        }

    }

    /**
     * This method close the socket, the ois and the oos
     */
    private void close(){

        try {
            socket.close();
        } catch (IOException e) {
            e.printStackTrace();
        }

    }
}
