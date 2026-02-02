package it.polimi.ingsw.nemesi.cards;


import it.polimi.ingsw.nemesi.limitations.AthenaLimitation;
import it.polimi.ingsw.nemesi.rules.AthenaPower;

public class AthenaCard extends Card {

    /**
     *This is the constructor of the class
     * @param id this is the id of the card
     */
    public AthenaCard(int id) {
        super(id);
        setPower(new AthenaPower());
        addLimitation(new AthenaLimitation());
    }

}
