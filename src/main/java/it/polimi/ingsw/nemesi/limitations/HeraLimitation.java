package it.polimi.ingsw.nemesi.limitations;

import it.polimi.ingsw.nemesi.spot.Spot;

import java.awt.*;

import static it.polimi.ingsw.nemesi.utilities.MapUtility.isPerimetric;

public class HeraLimitation implements Limitation{
    private final boolean isPermanent = true;

    /**
     * Check the limitation in the movement
     * @param map is the game map
     * @param startPoint is the worker point
     * @param endPoint is the destination point
     * @return
     */
    @Override
    public boolean movementLimit(Spot[][] map, Point startPoint, Point endPoint) {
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

    /**Check the limitation of Hera
     *
     * @param map is the game map
     * @param position is the worker position
     * @return true if the victory is limited (He can't move)
     */
    @Override
    public boolean victoryLimit(Spot[][] map, Point position) {
        return (isPerimetric(map,position));
    }

    /**
     * @return true if the limitation is permanent
     */
    public boolean isPermanent() {
        return isPermanent;
    }

}
