package it.polimi.ingsw.nemesi.limitations;

import it.polimi.ingsw.nemesi.spot.Spot;

import java.awt.*;

import static it.polimi.ingsw.nemesi.utilities.MapUtility.getHeight;
import static it.polimi.ingsw.nemesi.utilities.MapUtility.getMapSpot;

public class AthenaLimitation implements Limitation{
    private boolean isPermanent = false;

    /**Check the limitation of Athena
     *
     * @param map is the game map
     * @param startPoint is the worker point
     * @param endPoint is the destination point
     * @return true if the movement is limited (He can't move)
     */
    @Override
    public boolean movementLimit(Spot[][] map, Point startPoint, Point endPoint) {

        //If the move is to go up, he can't
        if(getHeight(getMapSpot(map, endPoint)) > (getHeight(getMapSpot(map, startPoint)))){
            return true;
        }
        return false;
    }

    /**
     * Check the limitation in the build
     * @param map is the game map
     * @param startPoint is the worker point
     * @param endPoint is the building point
     * @return true if the worker is limited
     */
    @Override
    public boolean buildLimit(Spot[][] map, Point startPoint, Point endPoint) {
        return false;
    }

    /**
     * Check the limitation in the victory
     * @param map is the game map
     * @param position is the worker position
     * @return true if the worker is limited (He can't win)
     */
    @Override
    public boolean victoryLimit(Spot[][] map, Point position) {
        return false;
    }

    /**
     * @return true if the limitation is permanent
     */
    public boolean isPermanent() {
        return isPermanent;
    }
}
