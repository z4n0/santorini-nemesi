package it.polimi.ingsw.nemesi.cards;

import it.polimi.ingsw.nemesi.rules.MinotaurPower;

public class MinotaurCard extends Card{

    /**
     *This is the constructor of the class
     * @param id this is the id of the card
     */
    public MinotaurCard(int id) {
        super(id);
        setPower(new MinotaurPower());
    }

}
