package it.polimi.ingsw.nemesi.turn;

import it.polimi.ingsw.nemesi.actions.Action;
import it.polimi.ingsw.nemesi.actions.BuildAction;
import it.polimi.ingsw.nemesi.spot.Spot;
import it.polimi.ingsw.nemesi.spot.Worker;
import it.polimi.ingsw.nemesi.turn.Phase;

import java.util.ArrayList;

public class BuildPhase implements Phase {
    /**
     * This is the id of the build phase
     */
    private final int id;

    /**
     * This is the list of the actions in the phase
     */
    private ArrayList<Action> actions;

    /**
     * This is the constructor of the class
     */
    public BuildPhase() {
        this.id = 2;
        this.actions = new ArrayList<Action>();
    }

    /**
     * This method add an action to the list of actions
     * @param a is the action to add
     */
    public void addAction(Action a){
        this.actions.add(a);
    }

    /**
     * Setter of the actions
     * @param actions is the list of actions to set
     */
    @Override
    public void setActions(ArrayList<Action> actions) {
        this.actions = actions;
    }

    //Getters
    @Override
    public int getId() {
        return id;
    }
    @Override
    public ArrayList<Action> getActions() {
        return actions;
    }


}
