package it.polimi.ingsw.nemesi.messages;


import it.polimi.ingsw.nemesi.spot.Spot;

import java.awt.*;
import java.io.Serializable;
import java.util.ArrayList;

public class StartServer extends Message implements Serializable{
    /**
     * Is the ID of the message
     */
    private static final int ID = 1;

    /**
     * True if the player have to choose the number of the players, otherwise false
     */
    private final boolean chooseNOfPlayer;

    /**
     * True if the username is valid, otherwise false
     */
    private final boolean isUsernameValid;

    /**
     * Is the constructor of the class
     * @param username is the username of the player
     * @param chooseNOfPlayer true if the person have to chose the first player
     * @param isUsernameValid true if the username is valid
     */
    public StartServer(String username, boolean chooseNOfPlayer, boolean isUsernameValid) {
        super(ID, username);
        this.chooseNOfPlayer = chooseNOfPlayer;
        this.isUsernameValid = isUsernameValid;
    }

    //ClassGetters
    @Override
    public boolean getChooseNOfPlayer() {
        return chooseNOfPlayer;
    }
    @Override
    public boolean getIsUsernameValid() {
        return isUsernameValid;
    }
}
