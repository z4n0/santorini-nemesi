package it.polimi.ingsw.nemesi.cards;

import it.polimi.ingsw.nemesi.limitations.HypnusLimitation;
import it.polimi.ingsw.nemesi.rules.HypnusPower;

public class HypnusCard extends Card{

    /**
     *This is the constructor of the class
     * @param id this is the id of the card
     */
    public HypnusCard(int id) {
        super(id);
        setPower(new HypnusPower());
        addLimitation(new HypnusLimitation());
    }

}
