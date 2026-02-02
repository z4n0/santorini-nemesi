package it.polimi.ingsw.nemesi.cards;


import it.polimi.ingsw.nemesi.limitations.HeraLimitation;
import it.polimi.ingsw.nemesi.rules.HeraPower;

public class HeraCard extends Card{

    /**
     *This is the constructor of the class
     * @param id this is the id of the card
     */
    public HeraCard(int id) {
        super(id);
        setPower(new HeraPower());
        addLimitation(new HeraLimitation());
    }

}
