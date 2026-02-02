package it.polimi.ingsw.nemesi.rules;

import it.polimi.ingsw.nemesi.actions.Action;
import it.polimi.ingsw.nemesi.actions.MoveAction;
import it.polimi.ingsw.nemesi.spot.Spot;
import it.polimi.ingsw.nemesi.turn.Turn;

import java.awt.*;
import java.util.ArrayList;

import static it.polimi.ingsw.nemesi.utilities.MapUtility.*;

public class ArtemisPower implements Power{
    /**
     * There are the standard rules, the same for every non power
     */
    private final StandardRules standardRules;

    /**
     * This is the constructor for the class that initialize the standard rules
     */
    public ArtemisPower() {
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
        ArrayList<Action> possibleActions=new ArrayList<>();
        if (canMoveArtemis(turn)) {
            if (standardMove(map, startPoint, endPoint, turn)) {
                if(workerIsTheSame(map, startPoint, turn)) {
                    if(isDifferentToThePrevious(endPoint, turn)) {
                        possibleActions.add(new MoveAction(startPoint, endPoint, false, getWID(map, startPoint)));
                    }
                }
            }
        }
        return possibleActions;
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
        return standardRules.build(map, builderPoint, buildingPoint, turn, blockId);
    }

    /**
     * This method check if the artemis card can move
     * @param turn is the current turn
     * @return true if Artemis can move, otherwise false
     */
    private boolean canMoveArtemis(Turn turn){
        if(turn.getPhases().size()==0){//If there is no actions
            return true;
        }
        if(turn.getPhases().size()==1){//If there is an action check if it is a moving action
            return turn.getPhases().get(0).getId()==1;
        }
        return false;
    }

    /**
     * Check if the destination point of the current action is different from the starting point of the previous movement
     * (If he doesn't move back to the initial position)
     * If there is a previous movement
     * @param destination is the destination point of the movement action
     * @param turn is the current turn
     * @return true if the destination point is different from the start point of the previous movement, otherwise false
     */
    private boolean isDifferentToThePrevious(Point destination, Turn turn){
        if(turn.getPhases().size()!=0){
            if(turn.getPhases().get(0).getActions().get(0) instanceof MoveAction){
                MoveAction action =(MoveAction) turn.getPhases().get(0).getActions().get(0);
                if(action.getOrigin().equals(destination)){
                    return false;
                }
            }else {
                return false;
            }
        }
        return true;
    }
}
