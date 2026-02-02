package it.polimi.ingsw.nemesi.cards;

import it.polimi.ingsw.nemesi.rules.TritonPower;

public class TritonCard extends Card{

    /**
     *This is the constructor of the class
     * @param id this is the id of the card
     */
    public TritonCard(int id) {
        super(id);
        setPower(new TritonPower());
    }

}
