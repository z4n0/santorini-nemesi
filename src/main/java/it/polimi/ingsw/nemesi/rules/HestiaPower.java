package it.polimi.ingsw.nemesi.rules;

import it.polimi.ingsw.nemesi.actions.Action;
import it.polimi.ingsw.nemesi.actions.BuildAction;
import it.polimi.ingsw.nemesi.spot.Spot;
import it.polimi.ingsw.nemesi.turn.Turn;

import java.awt.*;
import java.util.ArrayList;

import static it.polimi.ingsw.nemesi.utilities.MapUtility.*;
import static it.polimi.ingsw.nemesi.utilities.MapUtility.getWID;

public class HestiaPower implements Power{
    /**
     * There are the standard rules, the same for every non power
     */
    private final StandardRules standardRules;

    /**
     * This is the constructor for the class that initialize the standard rules
     */
    public HestiaPower() {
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
        if(HestiaCanBuild(turn)) {
            if (standardBuild(map, builderPoint, buildingPoint, turn, blockId)) {
                if (turn.getPhases().size() == 2) {
                    //Check if he has already build and if he don't want to build in a perimetric space
                    if (turn.getPhases().get(1).getId() == 2 && !isPerimetric(map, buildingPoint)) {
                        possibleActions.add(new BuildAction(buildingPoint, blockId, true, getWID(map, builderPoint)));
                    }
                } else {
                    possibleActions.add(new BuildAction(buildingPoint, blockId, true, getWID(map, builderPoint)));
                }
            }
        }
        return possibleActions;
    }

    /**
     * Check if hestia can build
     * @param turn is the current turn
     * @return true if she can build, otherwise false
     */
    private boolean HestiaCanBuild(Turn turn){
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
}
