package it.polimi.ingsw.nemesi.rules;

import it.polimi.ingsw.nemesi.actions.Action;
import it.polimi.ingsw.nemesi.actions.BuildAction;
import it.polimi.ingsw.nemesi.actions.MoveAction;
import it.polimi.ingsw.nemesi.spot.Spot;
import it.polimi.ingsw.nemesi.turn.Turn;

import java.awt.*;
import java.util.ArrayList;

import static it.polimi.ingsw.nemesi.utilities.MapUtility.*;

public class PrometheusPower implements Power{
    /**
     * There are the standard rules, the same for every non power
     */
    private final StandardRules standardRules;

    /**
     * This is the constructor for the class that initialize the standard rules
     */
    public PrometheusPower() {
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
        if (canMovePrometheus(map, startPoint, endPoint, turn)) {
            if (standardMove(map, startPoint, endPoint, turn)) {
                possibleActions.add(new MoveAction(startPoint, endPoint, false, getWID(map, startPoint)));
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
        ArrayList<Action> possibleActions=new ArrayList<>();
        if(canBuildPrometheus(turn)) {
            if (standardBuild(map, builderPoint, buildingPoint, turn, blockId)) {
                if(turn.getPhases().size()==0){
                    possibleActions.add(new BuildAction(buildingPoint, blockId, false, getWID(map, builderPoint)));
                }else{
                    possibleActions.add(new BuildAction(buildingPoint, blockId, true, getWID(map, builderPoint)));
                }
            }
        }
        return possibleActions;
    }

    /**
     * Check if prometheus can build
     * @param turn is the current trun
     * @return true if he can build, otherwise false
     */
    private boolean canBuildPrometheus(Turn turn){
        if(turn.getPhases().size()==0){
            return true;
        }else if(turn.getPhases().size()==1 && turn.getPhases().get(0).getId()==1){
            return true;
        }else if(turn.getPhases().size()==2 && turn.getPhases().get(0).getId()==2){
            if(turn.getPhases().get(1).getId()==1 ){
                return true;
            }
        }
        return false;
    }

    /**
     * Check if prometheus can move
     * @param map is the game map
     * @param startPoint is the worker point
     * @param endPoint is the destination point
     * @param turn is the current turn
     * @return true if he can move, otherwise false
     */
    private boolean canMovePrometheus(Spot[][] map, Point startPoint, Point endPoint, Turn turn){
        if(turn.getPhases().size()==0){
            return true;
        }else if(turn.getPhases().size()==1 && turn.getPhases().get(0).getId()==2){
            if(!isGoingUp(map, startPoint, endPoint)){
                if(!isFree(getMapSpot(map, startPoint))){
                    if(isItMyMovingBuilder(map, startPoint, turn)){
                        return true;
                    }
                }
            }
        }
        return false;
    }

    /**
     * Check if the worker is trying to go up
     * @param map is the game map
     * @param startPoint is the working point
     * @param endPoint is the destination point
     * @return true is the worker is going up, otherwise false
     */
    private boolean isGoingUp(Spot[][] map, Point startPoint, Point endPoint){
        return getHeight(getMapSpot(map, endPoint)) > getHeight(getMapSpot(map, startPoint));
    }
}
