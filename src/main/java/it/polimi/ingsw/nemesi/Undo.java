package it.polimi.ingsw.nemesi;

import it.polimi.ingsw.nemesi.actions.Action;
import it.polimi.ingsw.nemesi.actions.ApplyLimitation;
import it.polimi.ingsw.nemesi.actions.BuildAction;
import it.polimi.ingsw.nemesi.actions.MoveAction;
import it.polimi.ingsw.nemesi.spot.Spot;
import it.polimi.ingsw.nemesi.spot.Worker;
import it.polimi.ingsw.nemesi.turn.Phase;

import java.awt.*;
import java.util.ArrayList;
import java.util.Collections;

import static it.polimi.ingsw.nemesi.utilities.MapUtility.*;
import static it.polimi.ingsw.nemesi.utilities.MapUtility.updateMap;

/**
 * This is the performer of the undo action
 */
public class Undo {
    private boolean undoAction;

    /**
     * this method look at the action in the last phase and undo them
     * @param game is the game to menage
     */
    public void undoAction(Game game){

        int lastPhaseIndex=game.getCurrentTurn().getPhases().size();
        Phase lastPhase = game.getCurrentTurn().getPhases().get(lastPhaseIndex-1);
        ArrayList<Action> actionInReverseOrder= lastPhase.getActions();
        Collections.reverse(actionInReverseOrder);


        for(Action a : actionInReverseOrder){
                if(a.getId()==0){
                    MoveAction action=(MoveAction)a;
                    //swap the origin and the destination
                    moveUndo(game.getMap(),action.getDestination(),action.getOrigin(),game);
                }
                else if(a.getId()==1){
                    BuildAction action=(BuildAction)a;
                    buildUndo(game.getMap(),action.getDestination(),action.getBlockId(),game);
                }else if(a.getId()==3){
                    limitationUndo(game);
                }
        }

        game.getCurrentTurn().getPhases().remove(lastPhase); //Delete the turn phase
    }

    /**
     * this method undo a moveAction
     * @param map is the map in which to actuate the action
     * @param origin is the point to go back
     * @param destination is the point from undo the action
     * @param game is the game to revert
     */
    private void moveUndo(Spot[][] map, Point origin , Point destination,Game game){
        //Is a move action with origin an destination reversed
        Spot startSpot= getMapSpot(map,origin);
        Spot endSpot = getMapSpot(map,destination);
        if(!isFree(endSpot)){ //If there is a worker in the final spot
            Worker temp1 = (Worker) startSpot;
            Worker temp2 = (Worker) endSpot;
            startSpot = startSpot.getUnder();
            endSpot = endSpot.getUnder();
            startSpot = new Worker(startSpot, temp2.getOwner(), temp2.getColor(), temp2.getWorkerID());
            updateMap(map, origin, startSpot);
            endSpot = new Worker(endSpot, temp1.getOwner(), temp1.getColor(), temp2.getWorkerID());
            updateMap(map, destination, endSpot);
        }else {
            //default
            Worker temp = (Worker)startSpot; //copy of the worker
            startSpot= startSpot.getUnder(); //remove the worker from origin
            updateMap(map,origin,startSpot);
            endSpot = new Worker(endSpot,temp.getOwner(),temp.getColor(), temp.getWorkerID()); //add worker to destination
            updateMap(map,destination,endSpot);
        }

        //update the worker position
        updateWorkerInPlayer(game, (Worker) endSpot, destination);
        //i have to update also the other worker position
        if(!isFree(startSpot)){
            updateWorkerInPlayer(game, (Worker) startSpot, origin);
        }
    }

    /**
     * Update the worker position in player
     * @param game is the game to revert
     * @param worker is the worker to update
     * @param point is the point where the worker is located
     */
    private void updateWorkerInPlayer(Game game, Worker worker, Point point){
        Player player = game.getPlayer(worker.getOwner());
        if(worker.getWorkerID()==1){
            player.setWorker1(point);
        }else if(worker.getWorkerID()==2){
            player.setWorker2(point);
        }
    }

    /**
     * this method undo a BuildAction
     * @param map is the map in with actuate the action
     * @param buildingPoint is the building point to revert the action
     * @param blockID is the block that was built
     * @param game is the game to revert
     */
    private void buildUndo(Spot[][] map, Point buildingPoint, int blockID, Game game) {

        if (!isFree(getMapSpot(map, buildingPoint))) {
            //When I build under me
            Spot destinationSpot = getMapSpot(map, buildingPoint);
            Worker temp = (Worker) destinationSpot; //temporary copy of the worker
            Spot spotUnderWorker = destinationSpot.getUnder().getUnder();//worker removed from decoration && BuildedSpot removed
            Spot spotWithWorker = new Worker(spotUnderWorker, temp.getOwner(), temp.getColor(), temp.getWorkerID()); //repositioning of the worker
            updateMap(map, buildingPoint, spotWithWorker);

        } else {
            //Remove the last decoration to the decorated spot
            updateMap(map, buildingPoint, getMapSpot(map, buildingPoint).getUnder());
        }
        //Update the left blocks
        updateLeftBlock(blockID,game);
    }

    /**
     * This method undo the limitation action
     * @param game is the game to undo
     */
    private void limitationUndo(Game game){
        for(int i=game.getCurrentTurn().getId()+1; i<(game.getCurrentTurn().getId()+game.getNPlayers()); i++){
            int limitationSize = game.getTurns().get(i).getLimitations().size();
            game.getTurns().get(i).getLimitations().remove(limitationSize-1);
        }
    }

    /**
     * this method takes the blockId and Update its leftNumber in game
     * @param blockId is the block used
     * @param game is the game to update
     */
    private void updateLeftBlock(int blockId, Game game){
        int remainingBlocks = game.getLeftBlock(blockId);
        game.setLeftBlocks(blockId,remainingBlocks+1);
    }

    /**
     * When an action of undo happens the relative variable become true
     */
    public void undoActionDone(){
        this.undoAction = true;
    }

    /**
     * When the undo action finish, this variable become false
     */
    public void undoActionFinished(){
        this.undoAction = false;
    }

    /**
     * @return the variable to check if the action is an undo action
     */
    public boolean getUndoAction(){
        return undoAction;
    }
}

