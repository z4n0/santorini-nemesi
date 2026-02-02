package it.polimi.ingsw.nemesi.messages;

import java.awt.*;
import java.io.Serializable;

public class GameClient extends Message implements Serializable {
    /**
     * Is the ID of the message
     */
    private static final int ID = 4;

    /**
     * Is the worker who is doing the action
     */
    private final Point point1;

    /**
     * Is the point of the destination of the action
     */
    private final Point point2;

    /**
     * Is the ID of the block
     */
    private final Integer IDBlock;

    /**
     * True if the player wont to end the turn
     */
    private final boolean endTurn;

    /**
     * True if the player want to undo the previous action
     */
    private final boolean undo;

    /**
     * Is the constructor of the class
     * @param username is the owner of the message
     * @param point1 is the worker who is doing the action
     * @param point2 is the point of the destination of the action
     * @param IDBlock is the ID of the block
     * @param endTurn true if the player wont to end the turn
     * @param undo true if the player want to undo the previous action
     */
    public GameClient(String username, Point point1, Point point2, Integer IDBlock, boolean endTurn, boolean undo) {
        super(ID, username);
        this.point1 = point1;
        this.point2 = point2;
        this.IDBlock = IDBlock;
        this.endTurn = endTurn;
        this.undo = undo;
    }

    //ClassGetters
    @Override
    public Point getPoint1() {
        return point1;
    }
    @Override
    public Point getPoint2() {
        return point2;
    }
    @Override
    public Integer getIDBlock() {
        return IDBlock;
    }
    @Override
    public boolean getEndTurn(){
        return endTurn;
    }
    @Override
    public boolean getUndo(){
        return undo;
    }
}
