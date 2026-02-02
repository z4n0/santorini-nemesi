package it.polimi.ingsw.nemesi.turn;

import it.polimi.ingsw.nemesi.actions.Action;

import java.util.ArrayList;

public class MovePhase implements Phase {
    /**
     * This is the id of the move phase
     */
    private final int id;

    /**
     * This is the list of the actions in the phase
     */
    private ArrayList<Action> actions;

    /**
     * This is the constructor of the class
     */
    public MovePhase() {
        this.id = 1;
        this.actions = new ArrayList<>();
    }

    /**
     * This method add an action to the list of actions
     * @param a is the action to add
     */
    public void addAction(Action a){
        this.actions.add(a);
    }

    /**
     * Setter pf the actions
     * @param actions is the list of actions to set
     */
    @Override
    public void setActions(ArrayList<Action> actions) {
        this.actions = actions;
    }

    @Override
    public int getId() {
        return id;
    }
    @Override
    public ArrayList<Action> getActions() {
        return actions;
    }
}
