package it.polimi.ingsw.nemesi;

import it.polimi.ingsw.nemesi.actions.Action;

import java.util.ArrayList;

public class Executor {
    /**
     * This is the game to in witch perform the actions recieved
     */
    private final Game game;

    /**
     * This is the construction of the method
     * @param game is the game to work on it
     */
    public Executor(Game game) {
        this.game = game;
    }

    /**
     * This method received an arraylist of actions and perform it
     * @param actions is the list of action to perform
     */
    public void performAction(ArrayList<Action> actions){
        for(Action a:actions){
            a.perform(game);
        }
    }

}
