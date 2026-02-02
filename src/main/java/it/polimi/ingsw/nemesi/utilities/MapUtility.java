package it.polimi.ingsw.nemesi.utilities;

import it.polimi.ingsw.nemesi.actions.Action;
import it.polimi.ingsw.nemesi.spot.*;
import it.polimi.ingsw.nemesi.turn.Phase;
import it.polimi.ingsw.nemesi.turn.Turn;

import java.awt.*;
import java.util.ArrayList;

public class MapUtility {

    /**
     * This is the core of the move action checking
     * @param map is the game map
     * @param startPoint is the worker point
     * @param endPoint is the destination point
     * @param turn is the current turn
     * @return true if everything is verified, otherwise false
     */
    public static boolean standardMove(Spot[][] map, Point startPoint, Point endPoint, Turn turn){
        if(!isFree(getMapSpot(map, startPoint))) {
            //Check if the worker in the starting point is the worker of the person who is playing
            if (checkOwnership(map, startPoint, turn)) {
                //Check if the startPoint is different from the endPoint and if they are adjacent
                if (isDifferent(startPoint, endPoint) && isAdjacent(startPoint, endPoint)) {
                    //Check if in the endPoint there isn't another worker
                    if (isFree(getMapSpot(map, endPoint))) {
                        //Check if I'm not trying to go up to much and not on a dome
                        if (getHeight(getMapSpot(map, endPoint)) <= (getHeight(getMapSpot(map, startPoint))+1) && !isDome(map, endPoint)) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    /**
     * This is the core of the building action checking
     * @param map is the game map
     * @param builderPoint is the worker point
     * @param buildingPoint is the point where to build
     * @param turn is the current turn
     * @param blockId is the ID of the block to build in that spot
     * @return true if everything is verified, otherwise false
     */
    public static boolean standardBuild(Spot[][] map, Point builderPoint, Point buildingPoint, Turn turn, int blockId){
        if(!isFree(getMapSpot(map, builderPoint))) {
            //if im trying to build with the same workers which has previously moved
            if (isItMyMovingBuilder(map, builderPoint, turn)) {
                //if the worker belongs to the player of the turn
                if (checkOwnership(map, builderPoint, turn)) {
                    if (isDifferent(builderPoint, buildingPoint) && isAdjacent(builderPoint, buildingPoint)) {
                        //Check if in the buildingPoint there isn't another worker and it isn't a dome
                        if (isFree(getMapSpot(map, buildingPoint)) && !isDome(map, buildingPoint)) {
                            if (blockId == (getHeight(getMapSpot(map, buildingPoint)) + 1)) {
                                 return true;
                            }
                        }
                    }
                }
            }
        }
        return false;
    }

    /**
     * Check if a spot in the map is free from workers
     * @param s is the spot to check
     * @return true if the spot is free from workers, otherwise false
     */
    public static boolean isFree(Spot s){
        //return true if a spot is free (There isn't a Worker here)
        return s.getId()!=-1;
    }

    /**
     * This method receive in input the dimension of a map and return an empty map
     * @param h is the height of the map
     * @param w is the width
     * @return the empty map
     */
    public static Spot[][] getEmptyMap(int h, int w){
        Spot[][] map = new Spot[h][w];
        for (int i=0;i<map.length;i++){
            for (int j=0;j<map[i].length;j++){
                map[i][j]=new Ground();
            }
        }
        return map;
    }

    /**
     * Return a map with all buldings till level z - MAX 3
     * @param z level
     * @return the map
     */
    public static Spot[][] getMapWithLevel(int z){
        Spot[][] map = new Spot[5][5];
        for (int i=0;i<map.length;i++){
            for (int j=0;j<map[i].length;j++){
                map[i][j]=new Ground();
                switch (z){
                    case 3:{
                        map[i][j]=new Block1(map[i][j]);
                        map[i][j]=new Block2(map[i][j]);
                        map[i][j]=new Block3(map[i][j]);
                        break;
                    }
                    case 2:{
                        map[i][j]=new Block1(map[i][j]);
                        map[i][j]=new Block2(map[i][j]);
                        break;
                    }
                    case 1:{
                        map[i][j]=new Block1(map[i][j]);
                        break;
                    }
                }
            }
        }
        return map;
    }

    /**
     * Check if the point is inside the map
     * @param p is the point to check
     * @param map is the map in with check the point
     * @return true if the point is inside the map
     */
    public static boolean inMap(Point p,Spot[][] map){
        return (p.getX()<map.length && p.getX()>=0 && p.getY()<map[0].length && p.getY()>=0);
    }

    /**
     * Update a point in the map
     * @param map is the map to update
     * @param modifiedPoint is the point modified
     * @param updatedSpot is the updated spot of the map
     */
    public static void updateMap(Spot[][] map, Point modifiedPoint, Spot updatedSpot){
        map[modifiedPoint.x][modifiedPoint.y]=updatedSpot;
    }

    /**
     * Return a Spot of the map
     * @param map is the map of the game
     * @param p is the point to retrun
     * @return the point spot
     */
    public static Spot getMapSpot(Spot[][] map, Point p){
        return map[p.x][p.y];
    }

    /**
     * Return the height of the point
     * @param spot is the spot to check
     * @return the height of the point
     */
    public static int getHeight(Spot spot){
        if(!isFree(spot)){
            return spot.getUnder().getId();
        }
        return spot.getId();
    }

    /**
     * Check is two point are adjacent
     * @param p1 is the first point to check
     * @param p2 is the second point to check
     * @return true if the two points are adjacent
     */
    public static boolean isAdjacent(Point p1,Point p2){
        return Math.abs(p1.x - p2.x) <= 1 && Math.abs(p1.y - p2.y) <= 1 && !(p1.equals(p2));
    }

    /**
     * Check if in a point in the map there is a dome
     * @param map is the game map
     * @param point is the point to check
     * @return true if in the point there is a dome, otherwise false
     */
    public static boolean isDome(Spot[][] map, Point point){
        return getMapSpot(map, point).getId() == 4;
    }

    /**
     * Check if two points are different
     * @param p1 is the first point to check
     * @param p2 is the second point to check
     * @return true if the points are different, otherwise false
     */
    public static boolean isDifferent(Point p1,Point p2){
        return !p1.equals(p2);
    }

    /**
     * This method remove a worker from the map
     * @param map is the game map
     * @param point is the point where the worker is placed
     */
    public static void removeWorker(Spot[][] map, Point point){
        Spot updatedSpot = getMapSpot(map, point).getUnder();
        updateMap(map, point, updatedSpot);
    }

    /**
     * Check if the point is in the perimeter of the map
     * @param map is the game map
     * @param p is the point to check
     * @return true if the point is in the perimeter of the map
     */
    public static boolean isPerimetric(Spot[][] map, Point p){
        return (p.getX()==0 || p.getX()==4 || p.getY()==0 || p.getY()==4);
    }

    /**
     * Return the worker id
     * @param map is the game map
     * @param p is the point to check
     * @return the id of the worker in the point
     */
    public static int getWID(Spot[][] map, Point p){
        return ((Worker)(getMapSpot(map,p))).getWorkerID();
    }

    /**
     * This method check if the worker in the starting point is the worker of the person who is playing
     * @param map is the game map
     * @param point is the point of the worker
     * @param turn is the current turn
     * @return true if the worker in the point is owned by the playing player
     */
    public static boolean checkOwnership(Spot[][] map, Point point, Turn turn){
        return (((getMapSpot(map, point)).getOwner()).equals(turn.getOwner()));
    }

    /**
     * Check if the worker is the same of the previous one
     * @param map is the map of the game
     * @param point is the point where the worker is
     * @param turn is the current turn
     * @return true if the worker is the same
     */
    public static boolean workerIsTheSame(Spot[][] map, Point point, Turn turn){
        if(turn.getPhases().size()==0){
            return true;
        }else if(turn.getPhases().get(0).getActions().get(0).getWorkerID()==getWID(map, point)){
            return true;
        }
        return false;
    }

    /**
     * Check if a worked moved
     * @param phases is the list of phase in which search for a movement
     * @return true if the worker moved, otherwise false
     */
    public static boolean moved(ArrayList<Phase> phases){
        for (Phase p : phases)
            if (p.getId()==1){
                return true;
            }
        return false;
    }

    /**
     * Check is a worker already build
     * @param phases is the list of phase in which search for a build
     * @return true if the worker build, otherwise false
     */
    public static boolean alreadyBuild(ArrayList<Phase> phases){
        return phases.get(phases.size() - 1).getId() == 2;
    }

    /**
     * Check if the the builder who I want to do another action is the same of the one who move
     * @param map is the map to check
     * @param builderPoint is the worker point
     * @param turn is the turn to check
     * @return true if the builder is the same
     */
    public static boolean isItMyMovingBuilder(Spot[][] map, Point builderPoint, Turn turn){
        if(turn.getPhases().size()!=0){
            ArrayList<Action> actions = turn.getPhases().get(0).getActions();
            if(actions.size()>1 && actions.get(actions.size()-1).getId()!=3){
                return getWID(map, builderPoint) == actions.get(actions.size()-1).getWorkerID();
            }else if(actions.size()>1 && actions.get(actions.size()-1).getId()==3) {
                int i = actions.size()-1;
                while (actions.get(i).getId()==3){
                    i--;
                }
                return getWID(map, builderPoint) == actions.get(i).getWorkerID();
            }else {
                return getWID(map, builderPoint) == actions.get(0).getWorkerID();
            }
        }
        return true;
    }

    /**
     * Return the direction of two points
     * @param startPoint is the starting point
     * @param endPoint is the finish point
     * @return the direction of two points
     */
    public static Point getDirection(Point startPoint, Point endPoint){
        Point point = new Point(0,0);
        int x = 0;
        int y = 0;
        if(isDifferent(startPoint, endPoint)){
            if(startPoint.getX()-endPoint.getX()==0){
                //horizontal
                if(startPoint.getY()-endPoint.getY()<0){
                    //Ring
                    y=1;
                }else if (startPoint.getY()-endPoint.getY()>0){
                    //Right
                    y=-1;
                }
            }else if(startPoint.getY()-endPoint.getY()==0){
                if(startPoint.getX()-endPoint.getX()<0){
                    //Down
                    x=1;
                }else if(startPoint.getX()-endPoint.getX()>0){
                    //Up
                    x=-1;
                }
            }else if(startPoint.getX()-endPoint.getX()!=0 && startPoint.getY()-endPoint.getY()!=0){
                //Diagonal
                if (startPoint.getX()-endPoint.getX()<0 && startPoint.getY()-endPoint.getY()<0){
                    //Major diagonal down
                    x=1;
                    y=1;
                }else if(startPoint.getX()-endPoint.getX()>0 && startPoint.getY()-endPoint.getY()>0){
                    //Major diagonal up
                    x=-1;
                    y=-1;
                }else if(startPoint.getX()-endPoint.getX()<0 && startPoint.getY()-endPoint.getY()>0){
                    //Minor diagonal down
                    x=1;
                    y=-1;
                }else if(startPoint.getX()-endPoint.getX()>0 && startPoint.getY()-endPoint.getY()<0){
                    //Minor diagonal up
                    x=-1;
                    y=1;
                }
            }
            point = new Point(x, y);
        }
        return point;
    }
}
