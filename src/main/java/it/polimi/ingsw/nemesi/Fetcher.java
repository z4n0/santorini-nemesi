package it.polimi.ingsw.nemesi;

import java.util.ArrayList;

/**
 * Fetcher allows to keep trace of all games we need to manage
 */
public class Fetcher {
    /**
     * The list of games that are waiting for one or more players
     */
    private ArrayList<Handler> waitingForPlayers;

    /**
     * The list of User Identifiers currently used
     */
    private ArrayList<String> userIds;

    public Fetcher() {
        waitingForPlayers = new ArrayList<Handler>();
        userIds = new ArrayList<String>();
    }

    /**
     * This method check if a username is already used or not
     * @param userToCheck is the username to check
     * @return true if the username if valid, otherwise false
     */
    private boolean isFree(String userToCheck){
        for (String id : userIds){
            if (id.equals(userToCheck))return false;
        }
        return true;
    }

    /**
     * Fetch a player with an handler
     * @param userId is the username of the player to fetch
     * @return the handler of his game
     */
    public synchronized Handler fetch(String userId){

        if(userId == null) return null;

        while (userIds.remove(null)) {
            System.out.println("Null deleted");
        }

        if (!isFree(userId))return null;

        userIds.add(userId);

        //If there are waiting handler it returns the first one
        if (waitingForPlayers.size()>0){
            Handler handler = assignPlayerToWaitingGame(0,userId);
            return handler;
        }else {//Otherwise return a new handler
            return new Handler();
        }
    }

    /**
     * Fetch a player with the handler of his own size
     * @param userId is the username of the player who want to play
     * @param n is the number of player you want in the game
     * @return the handler of his game
     */
    public synchronized Handler fetch(String userId, int n){
        Handler handler = new Handler();
        if (waitingForPlayers.size()>0) {
            for (int i = 0; i< waitingForPlayers.size();i++){
                if (waitingForPlayers.get(i).getNPlayers()==n){
                   handler = assignPlayerToWaitingGame(i, userId);
                }else{
                    handler = createANewHandler(userId, n);
                }
            }
        }else{
            handler = createANewHandler(userId, n);
        }
        return handler;
    }

    /**
     *  Create a new Handler
     * @param userId is the username of the player who is playing
     * @param n is the number of player in the game
     * @return the handler just created
     */
    private Handler createANewHandler(String userId, int n){
        Handler handler = new Handler();
        Initializer initializer =new StandardInitializer();
        Game game = initializer.getNewGame(n);
        Controller  controller= new Controller();
        controller.setCurrentGame(game);
        handler.setController(controller);
        handler.addPlayer(userId);
        waitingForPlayers.add(handler);
        return handler;
    }

    /**
     * Add a new player in a starting game
     * @param index is the position of the fame in the list
     * @param userId is the username of the player who want to be added
     * @return the handler of the game
     */
    private Handler assignPlayerToWaitingGame(int index, String userId){
        Handler assigned = waitingForPlayers.get(index);
        assigned.addPlayer(userId);
        if (assigned.getLeftPlayers()==0){
            waitingForPlayers.remove(index);
        }
        return assigned;
    }

    /**
     * Remove an userID when a game is finished
     * @param string is the userId to remove
     */
    public void removeUserID(String string){
        userIds.remove(string);
    }
}
