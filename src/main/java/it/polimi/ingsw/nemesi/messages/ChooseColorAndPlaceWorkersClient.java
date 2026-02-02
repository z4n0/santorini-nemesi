package it.polimi.ingsw.nemesi.messages;

import java.awt.*;
import java.io.Serializable;

public class ChooseColorAndPlaceWorkersClient extends Message implements Serializable {
    /**
     * Is the ID of the message
     */
    private static final int ID = 3;

    /**
     * Is the color chosen by the player
     */
    private final int color;

    /**
     * Is the point of the position of the first worker
     */
    private final Point point1;

    /**
     * Is the point of the position of the second worker
     */
    private final Point point2;

    /**
     * Is the constructor of the class
     * @param username is the owner of the message
     * @param color is the color chosen by the player
     * @param point1 is the point of the position of the first worker
     * @param point2 is the point of the position of the second worker
     */
    public ChooseColorAndPlaceWorkersClient(String username, int color, Point point1, Point point2) {
        super(ID, username);
        this.color = color;
        this.point1 = point1;
        this.point2 = point2;
    }

    //ClassGetters
    @Override
    public int getColor() {
        return color;
    }
    @Override
    public Point getPoint1() {
        return point1;
    }
    @Override
    public Point getPoint2(){
        return point2;
    }
}
