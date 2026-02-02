package it.polimi.ingsw.nemesi.cards;

import it.polimi.ingsw.nemesi.rules.ApolloPower;

public class ApolloCard extends Card {

    /**
     *This is the constructor of the class
     * @param id this is the id of the card
     */
    public ApolloCard(int id) {
        super(id);
        setPower(new ApolloPower());
    }
}
