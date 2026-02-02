package it.polimi.ingsw.nemesi.actions;

import it.polimi.ingsw.nemesi.Game;

public interface Action {
    /**
     * @return the worker ID
     */
    int getWorkerID();

    /**
     * @return the id of the class
     */
    int getId();

    /**
     * This is the performer of the action
     * @param game is the game to handle
     * @return true if the action is performed correctly, otherwise false
     */
    boolean perform(Game game);
}
