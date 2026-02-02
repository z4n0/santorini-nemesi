package it.polimi.ingsw.nemesi.messages;

import it.polimi.ingsw.nemesi.cards.Card;
import it.polimi.ingsw.nemesi.spot.Spot;

import java.awt.*;
import java.io.Serializable;
import java.util.ArrayList;

public abstract class Message implements Serializable{
    /**
     * This is the ID of the class
     */
    private final int ID;

    /**
     * Is the owner of the message
     */
    private final String username;

    /**
     * Is the constructor of the class
     * @param ID is the ID of the message
     * @param username is the owner of the message
     */
    public Message(int ID, String username) {
        this.ID = ID;
        this.username = username;
    }

    //For all the classes
    public int getID() {
        return ID;
    }
    public String getUsername(){
        return username;
    }

    //For every Server Classes
    public String getMessage(){
        return null;
    }

    //StartServer
    public boolean getChooseNOfPlayer(){
        return false;
    }
    public boolean getIsUsernameValid(){
        return false;
    }

    //StartClient
    public int getNPlayer(){
        return 0;
    }

    //ChooseCardClient
    public ArrayList<Integer> getCards(){
        return null;
    }
    public String getFirstPlayer(){
        return null;
    }

    //ChoseCardServer
    public int getNCardToChoose(){
        return 0;
    }
    public boolean getChooseTheFirst(){
        return false;
    }
    public ArrayList<String> getUsernames(){
        return null;
    }
    //public ArrayList<Card> getCards(); it still exists in ChooseCardClient

    //ChooseColorAndPlaceWorkersClient
    public int getColor(){
        return 0;
    }
    //public Point getPoint1(); it still exists in GameClient
    //public Point getPoint2(); is still exists in GameClient


    //ChooseColorAndPlaceWorkersServer
    public ArrayList<Integer> getColors(){
        return null;
    }
    //public ArrayList<String> getUsernames(); it still exists in ChooseCardServer
    //public ArrayList<Integer> getCards(); it still exists in ChooseCardClient
    //public abstract Spot[][] getMap(); it still exists in GameServer

    //GameClient
    public Point getPoint1(){
        return null;
    }
    public Point getPoint2(){
        return null;
    }
    public Integer getIDBlock(){
        return null;
    }
    public boolean getEndTurn(){
        return false;
    }
    public boolean getUndo(){
        return false;
    }

    //GameServer
    public Spot[][] getMap(){
        return null;
    }
    public boolean getCanDo(){
        return false;
    }
    public boolean getHasWin(){
        return false;
    }
    public ArrayList<Integer> getLeftBlocks(){
        return null;
    }
    public boolean getHasLost(){
        return false;
    }
    public String getLoser(){
        return null;
    }
    //public ArrayList<String> getUsernames(); it still exists in ChooseCardServer
    //public ArrayList<Integer> getCards(); it still exists in ChooseCardClient


    //ConnectionLost
}
