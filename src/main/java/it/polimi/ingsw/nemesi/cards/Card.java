package it.polimi.ingsw.nemesi.cards;

import it.polimi.ingsw.nemesi.rules.*;
import it.polimi.ingsw.nemesi.limitations.*;

import java.util.ArrayList;

public abstract class Card {
    /**
     * This is the id of the card
     */
    private int id;

    /**
     * This is the power of the card
     */
    private Power power;

    /**
     * This is the limitations of the card
     */
    private ArrayList<Limitation> limitations;

    /**
     * This is the constructor of the card
     * @param id this is the id of the card
     */
    public Card(int id) {
        this.id = id;
        limitations= new ArrayList<Limitation>();
    }

    /**
     * @return the id of the card
     */
    public int getId () {
        return id;
    }

    /**
     * Set the power of the card
     * @param power is the power to set
     */
    protected void setPower(Power power) {
        this.power = power;
    }

    /**
     * Set the limitations to the card
     * @param limitation is the limitation to set
     */
    protected void addLimitation(Limitation limitation){
        limitations.add(limitation);
    }

    /**
     * @return the power of the card
     */
    public Power getPower() {
        return power;
    }

    /**
     * @return the limitations of the card
     */
    public ArrayList<Limitation> getLimitations(){
        return limitations;
    }
}
