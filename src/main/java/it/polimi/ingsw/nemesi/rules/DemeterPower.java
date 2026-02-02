package it.polimi.ingsw.nemesi.rules;

import it.polimi.ingsw.nemesi.actions.Action;
import it.polimi.ingsw.nemesi.actions.BuildAction;
import it.polimi.ingsw.nemesi.spot.Spot;
import it.polimi.ingsw.nemesi.turn.Turn;

import java.awt.*;
import java.util.ArrayList;

import static it.polimi.ingsw.nemesi.utilities.MapUtility.*;
import static it.polimi.ingsw.nemesi.utilities.MapUtility.getWID;

public class DemeterPower implements Power{
    /**
     * There are the standard rules, the same for every non power
     */
    private final StandardRules standardRules;

    /**
     * This is the constructor for the class that initialize the standard rules
     */
    public DemeterPower() {
        this.standardRules = new StandardRules();
    }

    /**
     * This method check if the movement is allowable
     * @param map is the game map
     * @param startPoint is the worker point
     * @param endPoint is the destination point
     * @param turn is the current turn
     * @return the ArrayList of the action of the power, empty if the movement is not correct
     */
    @Override
    public ArrayList<Action> movement(Spot[][] map, Point startPoint, Point endPoint, Turn turn) {
        return standardRules.movement(map, startPoint, endPoint, turn);
    }

    /**
     * This method check if a worker is in the position to win
     * @param map is the game map
     * @param point is the worker position
     * @param turn is the current turn
     * @return true if the player has win, otherwise false
     */
    @Override
    public boolean victoryCondition(Spot[][] map, Point point, Turn turn) {
        return standardRules.victoryCondition(map, point, turn);
    }

    /**
     * This method check if the building action is allowable
     * @param map is the game map
     * @param builderPoint is the worker point
     * @param buildingPoint is the point where to build
     * @param turn is the current turn
     * @param blockId is the ID of the block to build in that spot
     * @return the ArrayList of the action of the power, empty if the building action is not correct
     */
    @Override
    public ArrayList<Action> build(Spot[][] map, Point builderPoint, Point buildingPoint, Turn turn, int blockId) {
        ArrayList<Action> possibleActions=new ArrayList<>();
        if(demetrerCanBuild(turn)) {
            if (standardBuild(map, builderPoint, buildingPoint, turn, blockId)) {
                if (isDifferentToThePrevious(buildingPoint, turn)) {
                    possibleActions.add(new BuildAction(buildingPoint, blockId, true, getWID(map, builderPoint)));
                }
            }
        }
        return possibleActions;
    }

    /**
     * Check if demeter can build
     * @param turn is the current turn
     * @return true if he can build, otherwise false
     */
    private boolean demetrerCanBuild(Turn turn){
        if(moved(turn.getPhases())){
            if(turn.getPhases().size()==1){
                return true;
            }
            else if(turn.getPhases().size()==2){
                return turn.getPhases().get(turn.getPhases().size()-1).getId()==2;
            }
        }
        return false;
    }

    /**
     * Check if the building point of the current action is different of the building point of the previous action
     * (If he doesn't build in the previous position)
     * If there is a previous building action
     * @param destination is the building point
     * @param turn is the current turn
     * @return true if the building point is different from the building point of the previous building, otherwise false
     */
    private boolean isDifferentToThePrevious(Point destination, Turn turn){
        if(turn.getPhases().size()>=2){
            if(turn.getPhases().get(1).getActions().get(0) instanceof BuildAction){
                BuildAction action =(BuildAction) turn.getPhases().get(1).getActions().get(0);
                if(action.getDestination().equals(destination)){
                    return false;
                }
            }else {
                return false;
            }
        }
        return true;
    }

}

