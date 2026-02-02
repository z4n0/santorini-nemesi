package it.polimi.ingsw.nemesi.actions;

import it.polimi.ingsw.nemesi.Game;
import it.polimi.ingsw.nemesi.spot.*;
import it.polimi.ingsw.nemesi.turn.BuildPhase;

import java.awt.*;

import static it.polimi.ingsw.nemesi.utilities.MapUtility.*;

public class BuildAction implements Action{
    /**
     * This is the building point
     */
    private final Point destination;

    /**
     * Is the block to build
     */
    private final int blockId;

    /**
     * True if the turn could finish
     */
    private final boolean endTurn;

    /**
     * This is the id of the worker who did the action
     */
    private final int workerID;

    /**
     * This is the id of the class
     */
    private final int id=1;

    /**
     * This is the construction of the class
     * @param destination this is the building point
     * @param blockId this is the id of the block to build
     * @param endTurn true if the turn could finish
     * @param workerID is the id of the worker
     */
    public BuildAction(Point destination, int blockId, boolean endTurn, int workerID) {
        this.destination = destination;
        this.blockId = blockId;
        this.endTurn = endTurn;
        this.workerID = workerID;
    }

    /**
     * @return the building point
     */
    public Point getDestination(){
        return destination;
    }

    /**
     * @return the id of the build block
     */
    public int getBlockId(){
        return blockId;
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

        if (!(o instanceof BuildAction)) {
            return false;
        }

        return destination.equals(((BuildAction) o).destination) && blockId==((BuildAction) o).blockId && endTurn==((BuildAction) o).endTurn && workerID==((BuildAction) o).workerID;

    }

    /**
     * @return the id of the class
     */
    @Override
    public int getId() {
        return id;
    }

    /**
     * This is the performer of the action
     * @param game is the game to handle
     * @return true if the action is correctly performed
     */
    @Override
    public boolean perform(Game game) {
        Spot dest = getMapSpot(game.getMap(),destination);
        if(!isFree(getMapSpot(game.getMap(),destination))){
            Worker temp = (Worker) dest;
            dest = dest.getUnder();//worker removed from decoration
            if(blockId==1) dest = new Block1(dest);
            if(blockId==2) dest = new Block2(dest);
            if(blockId==3) dest = new Block3(dest);
            if(blockId==4) dest = new Dome(dest);
            dest = new Worker(dest,temp.getOwner(),temp.getColor(), temp.getWorkerID()); //repositioning of the worker
            updateMap(game.getMap(),destination,dest);
        }
        else {
            updateMap(game.getMap(),destination,getDecoratedBlockTypeByID(blockId,game));

        }

        //Update left blocks
        updateLeftBlock(blockId,game);
        //Create the phase and add the action
        game.getCurrentTurn().getPhases().add(new BuildPhase());
        int currentPhasesSize = game.getCurrentTurn().getPhases().size();
        game.getCurrentTurn().getPhases().get(currentPhasesSize-1).addAction(this);

        game.getCurrentTurn().setEndTurn(endTurn);
        return true;
    }
    
    private void updateLeftBlock(int blockId, Game game){
        int remainingBlocks=game.getLeftBlock(blockId);
        if(remainingBlocks>0)
            game.setLeftBlocks(blockId,remainingBlocks-1);
    }

    /**
     * This method decorate the spot with the right block
     * @param blockId is the block to place
     * @param game is the game to handle
     * @return the destinationSpot decorated by the chosenBlock
     */

    private Spot getDecoratedBlockTypeByID(int blockId, Game game){
        if(blockId==1)
            return new Block1(getMapSpot(game.getMap(),destination));
        if(blockId==2)
            return new Block2(getMapSpot(game.getMap(),destination));
        if(blockId==3)
            return new Block3(getMapSpot(game.getMap(),destination));
        if(blockId==4)
            return new Dome(getMapSpot(game.getMap(),destination));
        return null;
    }

    /**
     * @return the worker ID
     */
    @Override
    public int getWorkerID() {
        return workerID;
    }
}
