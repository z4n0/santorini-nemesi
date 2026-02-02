package it.polimi.ingsw.nemesi;

import it.polimi.ingsw.nemesi.cards.Card;
import it.polimi.ingsw.nemesi.limitations.Limitation;

import java.awt.*;
import java.util.ArrayList;

public class Player {
    /**
     * This is the personal username of the player
     */
    private String userId;

    /**
     * This is the personal card of the player
     */
    private Card card;

    /**
     * This is the personal arraylist of the permanent limitations imposed
     */
    private ArrayList<Limitation> limitations;

    /**
     * This is the coordinate of his first worker
     */
    private Point worker1;

    /**
     * This is the coordinate of his second worker
     */
    private Point worker2;

    /**
     * This is the number of his own color
     */
    private int color;

    /**
     * This is the construction of the player
     * @param userId is the personal username of the player
     */
    public Player(String userId) {
        this.userId = userId;
        this.card = null;
        this.color = 0;
        this.limitations = new ArrayList<Limitation>();
    }

    /**
     * This is the setter of the player's chosen card
     * @param card is the card chosen by the player
     */
    public void setCard(Card card) {
        this.card = card;
    }

    /**
     * @return the personal card of the player
     */
    public Card getCard(){
        return card;
    }

    /**
     * This set the color chosen by the player
     * @param color is the chosen color
     */
    public void setColor(int color){
        this.color = color;
    }

    /**
     * @return the number of the player's color
     */
    public int getColor(){
        return color;
    }

    /**
     * @return the player's username
     */
    public String getUserId() {
        return userId;
    }

    /**
     * Add a permanent limitation to the arraylist of the limitations
     * @param limitation is the limitation to add to the arraylist
     */
    public void addLimitation(Limitation limitation){
        limitations.add(limitation);
    }

    /**
     * @return the arraylist of limitations
     */
    public ArrayList<Limitation> getLimitations(){
        return limitations;
    }

    /**
     * @return the coordinate of the first worker position
     */
    public Point getWorker1() {
        return worker1;
    }

    /**
     * Set the first worker position
     * @param worker1 are the coordinate of the first worker
     */
    public void setWorker1(Point worker1) {
        this.worker1 = worker1;
    }

    /**
     * @return the coordinate of the second worker position
     */
    public Point getWorker2() {
        return worker2;
    }

    /**
     * Set the second worker position
     * @param worker2 are the coordinate of the second worker
     */
    public void setWorker2(Point worker2) {
        this.worker2 = worker2;
    }
}
