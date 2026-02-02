package it.polimi.ingsw.nemesi.cards;

import it.polimi.ingsw.nemesi.rules.ArtemisPower;

public class ArtemisCard extends Card{

    /**
     *This is the constructor of the class
     * @param id this is the id of the card
     */
    public ArtemisCard(int id) {
        super(id);
        setPower(new ArtemisPower());
    }
}
