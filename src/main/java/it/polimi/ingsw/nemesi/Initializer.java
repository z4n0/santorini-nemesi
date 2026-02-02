package it.polimi.ingsw.nemesi;

public interface Initializer {

    /**
     * This method prepare the new game for the controller
     * @param nplayers is the number of the player in the game
     * @return the "ready to start" game
     */
    Game getNewGame(int nplayers);
}
