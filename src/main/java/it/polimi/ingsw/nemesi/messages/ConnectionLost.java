package it.polimi.ingsw.nemesi.messages;

import java.io.Serializable;

public class ConnectionLost extends Message implements Serializable {
    /**
     * Is the ID of the message
     */
    private static final int ID = 5;

    /**
     * This is the constructor of the class
     * @param username is the username of the client who lose the connection
     */
    public ConnectionLost(String username) {
        super(ID, username);
    }
}
