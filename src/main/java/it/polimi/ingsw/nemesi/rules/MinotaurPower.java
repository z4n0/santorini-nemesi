package it.polimi.ingsw.nemesi.rules;

import it.polimi.ingsw.nemesi.actions.Action;
import it.polimi.ingsw.nemesi.actions.MoveAction;
import it.polimi.ingsw.nemesi.spot.Spot;
import it.polimi.ingsw.nemesi.turn.Turn;

import java.awt.*;
import java.util.ArrayList;

import static it.polimi.ingsw.nemesi.utilities.MapUtility.*;

public class MinotaurPower implements Power{
    /**
     * There are the standard rules, the same for every non power
     */
    private final StandardRules standardRules;

    /**
     * This is the constructor for the class that initialize the standard rules
     */
    public MinotaurPower() {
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
        if (!moved(turn.getPhases())) {
            if(!isFree(getMapSpot(map, startPoint))) {
                //Check if the worker in the starting point is the worker of the person who is playing
                if (checkOwnership(map, startPoint, turn)) {
                    //Check if the startPoint is different from the endPoint and if they are adjacent
                    if (isDifferent(startPoint, endPoint) && isAdjacent(startPoint, endPoint)) {
                        //Check if the worker in the point is not of the person who is playing this current turn
                        if (isNotMyWorker(map, endPoint, turn)) {
                            if(isFree(getMapSpot(map, endPoint))) { //If there is't a worker in the end point is a normal action
                                //Check if I'm not trying to go up to much and not on a dome
                                if (getHeight(getMapSpot(map, endPoint)) <= (getHeight(getMapSpot(map, startPoint)) + 1) && !isDome(map, endPoint)) {
                                    possibleActions.add(new MoveAction(startPoint, endPoint, false, getWID(map, startPoint)));
                                }
                            }else{//This means that I'm in the minotaur power
                                //Check if I'm not trying to go up to much
                                if(getHeight(getMapSpot(map, endPoint)) <= (getHeight(getMapSpot(map, startPoint)) + 1)){
                                    //Calculating the direction of the movement
                                    Point direction = getDirection(startPoint, endPoint);
                                    //This is the hypothetical arriving point for the opponent worker
                                    Point newPoint = new Point((int)(endPoint.getX()+direction.getX()), (int)(endPoint.getY()+direction.getY()));
                                    //Check if it is in the map
                                    if(inMap(newPoint, map)) {
                                        //Check if it is free from workers and there is not a dome
                                        if (isFree(getMapSpot(map, newPoint)) && !isDome(map, endPoint)) {
                                            possibleActions.add(new MoveAction(endPoint, newPoint, false, getWID(map, endPoint)));
                                            possibleActions.add(new MoveAction(startPoint, endPoint, false, getWID(map, startPoint)));
                                        }
                                    }
                                }
                            }
                        }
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
     * Check is the worker in the point is not a worker of the playing player
     * @param map is the game map
     * @param p is the worker position
     * @param turn is the current turn
     * @return true if the worker in the point is not a worker of the playing player
     */
    private boolean isNotMyWorker(Spot[][] map, Point p, Turn turn){
        if(!isFree(getMapSpot(map,p))){
            if(getMapSpot(map,p).getOwner().equals(turn.getOwner())){
                return false;
            }
        }
        return true;
    }
}
