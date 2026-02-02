package it.polimi.ingsw.nemesi.actions;

import it.polimi.ingsw.nemesi.Game;
import it.polimi.ingsw.nemesi.Player;
import it.polimi.ingsw.nemesi.spot.Spot;
import it.polimi.ingsw.nemesi.spot.Worker;
import it.polimi.ingsw.nemesi.turn.MovePhase;
import it.polimi.ingsw.nemesi.turn.Turn;

import java.awt.*;

import static it.polimi.ingsw.nemesi.utilities.MapUtility.*;

public class MoveAction implements Action{
    /**
     * Is the start point where the worker is placed
     */
    private final Point origin;

    /**
     * Is the destination where the worker want to move
     */
    private final Point destination;

    /**
     * True if the turn could finish
     */
    private final boolean endTurn;

    /**
     * Is the id of the worker to move
     */
    private final int workerID;

    /**
     * Is the id of the action
     */
    private final int id=0;

    /**
     * This is the construction of the class
     * @param origin is the start point where the worker is placed
     * @param destination is the destination point  where the worker want to move
     * @param endTurn true if the turn could finish
     * @param workerID is the id of the worker to move
     */
    public MoveAction(Point origin, Point destination, boolean endTurn, int workerID) {
        this.origin = origin;
        this.destination = destination;
        this.endTurn = endTurn;
        this.workerID = workerID;
    }

    /**
     * @return the origin of the movement
     */
    public Point getOrigin() {
        return origin;
    }

    /**
     * @return the destination of the movement
     */
    public Point getDestination() {
        return destination;
    }

    /**
     * Is the override of the equals method
     * @param o is the object to check
     * @return true if the object is the same of this one
     */
    @Override
    public boolean equals(Object o) {

        // If the object is compared with itself then return true
        if (o == this) {
            return true;
        }

        if (!(o instanceof MoveAction)) {
            return false;
        }

        MoveAction action = (MoveAction) o;
        return origin.equals((action).origin) && destination.equals((action).destination) && endTurn == (action).endTurn && workerID == (action).workerID;

    }

    /**
     * @return the id of the class
     */
    @Override
    public int getId() {
        return id;
    }

    /**
     * this method execute the moveAction, update the map the worker position and the endturn status
     * @param game is the game to handle
     * @return true if the action is correctly performed
     */
    @Override
    public boolean perform(Game game) {
        Spot startSpot= getMapSpot(game.getMap(),origin);
        Spot endSpot = getMapSpot(game.getMap(),destination);
        if(!isFree(endSpot)){ //If there is a worker in the final spot
            Worker temp1 = (Worker) startSpot;
            Worker temp2 = (Worker) endSpot;
            startSpot = startSpot.getUnder();
            endSpot = endSpot.getUnder();
            startSpot = new Worker(startSpot, temp2.getOwner(), temp2.getColor(), temp2.getWorkerID());
            updateMap(game.getMap(), origin, startSpot);
            endSpot = new Worker(endSpot, temp1.getOwner(), temp1.getColor(), temp1.getWorkerID());
            updateMap(game.getMap(), destination, endSpot);
        }else {
            //default movement
            Worker temp = (Worker)startSpot; //copy of the worker
            startSpot= startSpot.getUnder(); //remove the worker from origin
            updateMap(game.getMap(),origin,startSpot);
            endSpot = new Worker(endSpot,temp.getOwner(),temp.getColor(), temp.getWorkerID()); //add worker to destination
            updateMap(game.getMap(),destination,endSpot);
        }

        //Update position of workers in players
        updateWorkerInPlayer(game, (Worker) endSpot, destination);

        //
        if(!isFree(startSpot)){
            updateWorkerInPlayer(game, (Worker) startSpot, origin);
        }

        //search for a move phase in the turn
        // If it exists i add it to the action, otherwise a create a new move phase and i add the move action

        //If there is a build
        if(game.getCurrentTurn().getPhases().size()>0 && game.getCurrentTurn().getPhases().get(game.getCurrentTurn().getPhases().size()-1).getId()==1){
            if(endSpot.getOwner().equals(game.getCurrentTurn().getOwner()) && !workerMovedInThePreviousMovementIsNotMine(game.getCurrentTurn())){//This means that the player is doing a second movement
                game.getCurrentTurn().getPhases().add(new MovePhase());
                int currentPhasesSize = game.getCurrentTurn().getPhases().size();
                game.getCurrentTurn().getPhases().get(currentPhasesSize-1).addAction(this);
            }else{ //This means that the worker in the previous phase is not mine
                int currentPhasesSize = game.getCurrentTurn().getPhases().size();
                game.getCurrentTurn().getPhases().get(currentPhasesSize-1).addAction(this); //add the action to the phase
            }
        }else if(game.getCurrentTurn().getPhases().size()==0 || game.getCurrentTurn().getPhases().get(game.getCurrentTurn().getPhases().size()-1).getId()==2){//Add the move phase and add the action
            game.getCurrentTurn().getPhases().add(new MovePhase());
            int currentPhasesSize = game.getCurrentTurn().getPhases().size();
            game.getCurrentTurn().getPhases().get(currentPhasesSize-1).addAction(this);
        }

        //Set the end turn
        game.getCurrentTurn().setEndTurn(endTurn);
        return true;
    }

    /**
     * @return the worker ID
     */
    @Override
    public int getWorkerID() {
        return workerID;
    }

    /**
     * Update the worker position in the player
     * @param game is the game to handle
     * @param worker is the worker to update
     * @param point is the point where the worker is placed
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
     * Check if the worker in the move phase is not mine
     * @param turn is the turn in with check the move phase
     * @return true if it is not mine
     */
    private boolean workerMovedInThePreviousMovementIsNotMine(Turn turn){
        //If in the previous origin there is something, this is not my worker
        MoveAction action = (MoveAction)turn.getPhases().get(0).getActions().get(0);
        return action.getOrigin().equals(destination); //This means that the player is not mine
    }
}
