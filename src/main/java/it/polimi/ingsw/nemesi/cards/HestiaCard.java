package it.polimi.ingsw.nemesi.cards;

import it.polimi.ingsw.nemesi.rules.HestiaPower;

public class HestiaCard extends Card{

    /**
     *This is the constructor of the class
     * @param id this is the id of the card
     */
    public HestiaCard(int id) {
        super(id);
        setPower(new HestiaPower());
    }

}
