package it.polimi.ingsw.nemesi.limitations;

import it.polimi.ingsw.nemesi.spot.Spot;
import it.polimi.ingsw.nemesi.turn.Turn;

import java.awt.*;

public interface Limitation {
    /**
     * Check the limitation in the movement
     * @param map is the game map
     * @param startPoint is the worker point
     * @param endPoint is the destination point
     * @return true if the movement is limited (He can't move)
     */
    boolean movementLimit(Spot[][] map, Point startPoint, Point endPoint);

    /**
     * Check the limitation in the build
     * @param map is the game map
     * @param startPoint is the worker point
     * @param endPoint is the building point
     * @return true if the worker is limited
     */
    boolean buildLimit(Spot[][] map, Point startPoint, Point endPoint);

    /**
     * Check the limitation in the victory
     * @param map is the game map
     * @param position is the worker position
     * @return true if the worker is limited (He can't win)
     */
    boolean victoryLimit(Spot[][] map, Point position);

    /**
     * @return true if the limitation is permanent
     */
    boolean isPermanent();
}
