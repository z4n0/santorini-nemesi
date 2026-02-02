package it.polimi.ingsw.nemesi;

import it.polimi.ingsw.nemesi.messages.ConnectionLost;
import it.polimi.ingsw.nemesi.messages.Message;
import it.polimi.ingsw.nemesi.messages.StartServer;

import java.io.*;
import java.net.Socket;

public class ServerThread implements Runnable{
    /**
     * This is the socket for the connection to the client
     */
    private Socket socket;

    /**
     * This is the owner of the thread (every client have his own ServerThread
     */
    private String owner;

    /**
     * This is the fetcher to match the player to a starting game, or for create a new game
     * Is is only one for all the fame
     */
    private Fetcher fetcher;

    /**
     * Handle the game and it is a bridge between the serverThreads of all players and the game, using the controller
     */
    private Handler handler;

    /**
     * Is that is present now in all the threads
     */
    private Message currentMessage;

    /**
     * It is the input stream of the socket
     */
    ObjectInputStream ois;

    /**
     * It is the output stream of the socket
     */
    ObjectOutputStream oos;

    /**
     * This is the constructor of the class
     * @param socket is the connection socket
     * @param fetcher is the fetcher that is one for all the server
     */
    public ServerThread(Socket socket, Fetcher fetcher) {
        System.out.println("Client connected");
        this.socket = socket;
        this.fetcher = fetcher;
        this.handler = null;
        this.currentMessage = null;
        this.owner = null;
        try {
            oos = new ObjectOutputStream(socket.getOutputStream());
            InputStream ins =socket.getInputStream();
            ois = new ObjectInputStream(ins);
        }catch (IOException e){
            e.printStackTrace();
        }
    }

    /**
     * This is the typical thread's methods
     */
    @Override
    public void run() {
        try {
            while(handler==null && currentMessage==null){
                owner = askUserId(owner);
                handler =fetcher.fetch(owner);
            }


            // no waiting game was present
            if(currentMessage==null) {
                System.out.println("Welcome "+owner);
                if (handler.getController() == null) {
                    int n = 0;
                    while (n == 0 && currentMessage == null) {
                        n = askNPlayers();
                    }
                    if(currentMessage==null) {
                        handler = fetcher.fetch(owner, n);
                        sendMessage(new StartServer(owner, false, true));
                    }
                } else {
                    sendMessage(new StartServer(owner, false, true));
                }
            }

            if(currentMessage==null){
                isHandlerReady();
                System.out.println("Game started thread: " + owner);
            }


            if(currentMessage==null) {
                //Typical infinite cycle of the thread
                while (true) {
                    //This check if there is a new message for the Handler, "doing the get"
                    getHandlerMessage();

                    if(currentMessage.getHasLost() && !currentMessage.getHasWin()){
                        if(currentMessage.getLoser().equals(owner)){
                            currentMessage = handler.getMessageForTheLoser();
                            System.out.println("");
                        }
                    }

                    //Send the current message to his client
                    sendMessage(currentMessage);

                    //Check if someone has win
                    if (currentMessage.getHasWin() || currentMessage.getID() == 5) { //If someone has win, the thread closes
                        break;
                    }

                    //If the owner is a loser, the thread closes
                    if (currentMessage.getHasLost()) {
                        if (currentMessage.getLoser().equals(owner)) {
                            break;
                        }
                    }

                    if (currentMessage.getUsername().equals(owner)) {//The message is directed to me, so I act accordingly
                        Thread.sleep(10);
                        synchronized (handler.getLock()) {
                            System.out.println("Thread: "+owner+" is playing");
                            Message recMessage = receiveMessage();
                            handler.getLock().notifyAll();
                            sendHandlerAMessage(recMessage);
                            handler.getLock().notifyAll();
                        }
                    } else {//the message is't for me, so i send the message and i return back
                        synchronized (handler.getLock()) {
                            while ((currentMessage.equals(handler.getMessage()))) {
                                System.out.println("Thread: " + owner + " in wait");
                                handler.getLock().wait();
                            }
                            System.out.println("Thread: " + owner + " no longer in wait");
                        }
                    }
                }
            }
        }catch (InterruptedException e) {
            e.printStackTrace();
        }
        finally {
            close();
        }
        fetcher.removeUserID(owner);
        System.out.println("Thread: " + owner+ " closed");
    }

    /**
     *This method ask the userId to the client
     * @param oldUser is the user insert in the previously (null if it is the first time)
     * @return the userId
     */
    private String askUserId(String oldUser){
        //  REQUEST of user ID. if oldUser == null first request
        Message userIdRequest;
        userIdRequest = new StartServer(oldUser, false, false);
        sendMessage(userIdRequest);
        Message received = receiveMessage();
        return received.getUsername();
    }

    /**
     *This method request the number of player
     * @return the number of player
     */
    private int askNPlayers(){
        //  REQUEST n players
        Message request = new StartServer(owner,true,true);
        sendMessage(request);
        Message received = receiveMessage();
        if(currentMessage==null) {
            if (received.getID() == 1) {
                int n = received.getNPlayer(); //This is the number of player received
                if (n == 2 || n == 3) return n;
            }
        }
        return 0;
    }

    /**
     *This method wait the Handler until the game reach the number of player and it can start
     * When it is notify the thread unlock and the came can start
     */
    private void isHandlerReady() throws InterruptedException{
        synchronized (handler.getLock()) {
            while (!handler.isReady()) {
                System.out.println("Waiting for player...");
                handler.getLock().wait();
            }
            handler.getLock().notifyAll();
        }
    }

    /**
     * This method send the message to the Handler in answer to the message received
     * @param message is the message to send to the Handler
     */
    private void sendHandlerAMessage(Message message){
        handler.setAnswer(message);
    }

    /**
     * This method receive the message from the Handler checking if the message is a newone, and store it
     * in the attribute currentMessage.
     */

    private void getHandlerMessage(){

        this.currentMessage = handler.getMessage();

    }

    /**
     * This method send the message to the client whatever the message is
     * @param message is the message to send to the Client
     */
    private void sendMessage(Message message){

        try {
            oos.reset();
            oos.writeObject(message);
            oos.flush();
        }
        catch (Exception e) {
            if(handler==null) {
                currentMessage = new ConnectionLost(owner);
            }else if(handler.getController()==null){
                currentMessage = new ConnectionLost(owner);
            }
            else{
                handler.connectionProblem(owner);
            }
        }
    }

    /**
     * This method receive the message from the client, whatever the message is
     * @return the message received form the Client
     */
    private Message receiveMessage(){//Receive a message, whatever the message is

        try {
            Message message = (Message) ois.readObject();
            return message;
        }
        catch (IOException | ClassNotFoundException e){
            if(handler==null) {
                currentMessage = new ConnectionLost(owner);
            }else if(handler.getController()==null){
                currentMessage = new ConnectionLost(owner);
            }
            else{
                handler.connectionProblem(owner);
            }
        }
        return currentMessage;
    }

    /**
     * This method close the socket, the ois and the oos
     */
    public void close(){
        try {
            fetcher.removeUserID(owner);
            socket.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
