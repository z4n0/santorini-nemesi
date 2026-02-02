package it.polimi.ingsw.nemesi.cards;

import it.polimi.ingsw.nemesi.rules.ZeusPower;

public class ZeusCard extends Card{

    /**
     *This is the constructor of the class
     * @param id this is the id of the card
     */
    public ZeusCard(int id) {
        super(id);
        setPower(new ZeusPower());
    }

}
