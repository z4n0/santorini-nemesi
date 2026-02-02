package it.polimi.ingsw.nemesi.cards;

import it.polimi.ingsw.nemesi.rules.PrometheusPower;

public class PrometheusCard extends Card{

    /**
     *This is the constructor of the class
     * @param id this is the id of the card
     */
    public PrometheusCard(int id) {
        super(id);
        setPower(new PrometheusPower());
    }

}
