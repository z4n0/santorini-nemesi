package it.polimi.ingsw.nemesi.turn;

import it.polimi.ingsw.nemesi.actions.Action;

import java.util.ArrayList;

public interface Phase {
    /**
     * This is the id of the phase
     */
    int getId();

    /**
     * @return the list of actions
     */
    ArrayList<Action> getActions();

    /**
     * Setter pf the actions
     * @param actions is the list of actions to set
     */
    void setActions(ArrayList<Action> actions);

    /**
     * This method add an action to the list of actions
     * @param a is the action to add
     */
    void addAction(Action a);
}
