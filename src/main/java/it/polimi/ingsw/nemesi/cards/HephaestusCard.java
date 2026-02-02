package it.polimi.ingsw.nemesi.cards;

import it.polimi.ingsw.nemesi.rules.HephaestusPower;

public class HephaestusCard extends Card{

    /**
     *This is the constructor of the class
     * @param id this is the id of the card
     */
    public HephaestusCard(int id) {
        super(id);
        setPower(new HephaestusPower());
    }

}
