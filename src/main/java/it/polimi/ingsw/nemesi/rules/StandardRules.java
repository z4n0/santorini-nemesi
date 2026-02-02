package it.polimi.ingsw.nemesi.rules;

import it.polimi.ingsw.nemesi.actions.Action;
import it.polimi.ingsw.nemesi.actions.BuildAction;
import it.polimi.ingsw.nemesi.actions.MoveAction;
import it.polimi.ingsw.nemesi.spot.Spot;
import it.polimi.ingsw.nemesi.turn.Turn;

import java.awt.*;
import java.util.ArrayList;

import static it.polimi.ingsw.nemesi.utilities.MapUtility.*;

public class StandardRules {

    /**
     * This method check if the movement is allowable
     * @param map is the game map
     * @param startPoint is the worker point
     * @param endPoint is the destination point
     * @param turn is the current turn
     * @return the ArrayList of the action of the power, empty if the movement is not correct
     */
    public ArrayList<Action> movement(Spot[][] map, Point startPoint, Point endPoint, Turn turn) {
        ArrayList<Action> possibleActions=new ArrayList<>();
        //Check if the player haven't already moved
        if (!moved(turn.getPhases())) {
            if(standardMove(map, startPoint, endPoint, turn)){
                possibleActions.add(new MoveAction(startPoint, endPoint, false, getWID(map, startPoint)));
            }
        }
        return possibleActions;
    }

    /**
     * This method check if a worker is in the position to win
     * @param map is the game map
     * @param position is the worker position
     * @param turn is the current turn
     * @return true if the player has win, otherwise false
     */
    public boolean victoryCondition(Spot[][] map, Point position, Turn turn) {
        return (!isFree(getMapSpot(map, position)) && getHeight(getMapSpot(map, position))==3);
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
    public ArrayList<Action> build(Spot[][] map, Point builderPoint, Point buildingPoint, Turn turn, int blockId) {
        ArrayList<Action> possibleActions=new ArrayList<>();
        //Check if the player have already moved and i've not already build during the turn
        if(moved(turn.getPhases()) && !alreadyBuild(turn.getPhases())) {
            //Calling the standard rules
            if(standardBuild(map, builderPoint, buildingPoint, turn, blockId)){
                possibleActions.add(new BuildAction(buildingPoint, blockId, true, getWID(map, builderPoint)));
            }
        }
        return possibleActions;
    }
}
