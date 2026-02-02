package it.polimi.ingsw.nemesi.messages;

import java.io.Serializable;

public class StartClient extends Message implements Serializable{
    /**
     * Is the ID of the message
     */
    private static final int ID = 1;

    /**
     * Is the number of players
     */
    private final int NPlayer;

    /**
     * Is the constructor of the class
     * @param username is the owner of the message
     * @param NPlayer is the number of players
     */
    public StartClient(String username, int NPlayer) {
        super(ID, username);
        this.NPlayer = NPlayer;
    }

    //ClassGetters
    @Override
    public int getNPlayer() {
        return NPlayer;
    }
}
