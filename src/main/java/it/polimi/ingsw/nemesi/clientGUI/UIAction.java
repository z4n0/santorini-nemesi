package it.polimi.ingsw.nemesi.clientGUI;

import java.awt.*;
import java.util.ArrayList;
import java.util.Objects;

/**
 * Contains all info of the action that the user performed with the GUI
 */
public class UIAction {
    private ArrayList<Point> points;
    private Integer IDBlock;
    private boolean endTurn;
    private boolean undo;

    public UIAction() {
        points=new ArrayList<>();
    }

    public ArrayList<Point> getPoints() {
        return points;
    }

    public Integer getIDBlock() {
        return IDBlock;
    }

    public void setIDBlock(Integer IDBlock) {
        this.IDBlock = IDBlock;
    }

    public boolean isEndTurn() {
        return endTurn;
    }

    public void setEndTurn(boolean endTurn) {
        this.endTurn = endTurn;
    }

    public boolean isUndo() {
        return undo;
    }

    public void setUndo(boolean undo) {
        this.undo = undo;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        UIAction action = (UIAction) o;
        return endTurn == action.endTurn &&
                undo == action.undo &&
                (Objects.equals(points, action.points) ||
                Objects.equals(points.get(0), action.points.get(0)) &&
                Objects.equals(points.get(1), action.points.get(1)))&&
                Objects.equals(IDBlock, action.IDBlock);
    }
}
