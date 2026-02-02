package it.polimi.ingsw.nemesi.cards;

import it.polimi.ingsw.nemesi.rules.DemeterPower;

public class DemeterCard extends Card{

    /**
     *This is the constructor of the class
     * @param id this is the id of the card
     */
    public DemeterCard(int id) {
        super(id);
        setPower(new DemeterPower());
    }

}
