package it.polimi.ingsw.nemesi.limitations;

import it.polimi.ingsw.nemesi.spot.Spot;

import java.awt.*;
import java.util.ArrayList;

import static it.polimi.ingsw.nemesi.utilities.MapUtility.getHeight;
import static it.polimi.ingsw.nemesi.utilities.MapUtility.getMapSpot;

public class HypnusLimitation implements Limitation{
    private final boolean isPermanent = true;

    /**Check the limitation of Hypnus
     *
     * @param map is the game map
     * @param startPoint is the worker point
     * @param endPoint is the destination point
     * @return true if the movement is limited (He can't move)
     */
    @Override
    public boolean movementLimit(Spot[][] map, Point startPoint, Point endPoint) {
        //Scan the map
        ArrayList<Spot> workersSpot= searchForWorkersSpot(map);
        for (Spot p : workersSpot){
            if(getHeight(getMapSpot(map,startPoint)) <= getHeight(p) && !getMapSpot(map,startPoint).equals(p)) {
                return false;
            }
        }
        //If the worker is higher than everyone return false
        return true;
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

    /**This method scan the map and check all workers height
     *
     * @param map is the game map
     * @return the ArrayList of the spot with a worker inside
     */
    private ArrayList<Spot> searchForWorkersSpot(Spot[][] map){
        ArrayList<Spot> workersSpot= new ArrayList<Spot>();
        for (int i=0;i<map.length;i++){
            for (int j=0;j<map[i].length;j++){
                if(getMapSpot(map,new Point(i,j)).getId()==-1){
                    //== o != ?
                    workersSpot.add(getMapSpot(map,new Point(i,j)));
                }
            }
        }
        return workersSpot;
    }
}
