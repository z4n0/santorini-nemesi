package it.polimi.ingsw.nemesi.cards;

import it.polimi.ingsw.nemesi.rules.PanPower;

public class PanCard extends Card{

    /**
     *This is the constructor of the class
     * @param id this is the id of the card
     */
    public PanCard(int id) {
        super(id);
        setPower(new PanPower());
    }

}
