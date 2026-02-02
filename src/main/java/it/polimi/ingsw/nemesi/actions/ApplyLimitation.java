package it.polimi.ingsw.nemesi.actions;

import it.polimi.ingsw.nemesi.Game;
import it.polimi.ingsw.nemesi.Player;
import it.polimi.ingsw.nemesi.limitations.*;

public class ApplyLimitation implements Action{
    /**
     * This is the limitation to apply
     */
    private final Limitation limit;

    /**
     * This is the username of the player who imposed the limitation
     */
    private final String userID;

    /**
     * This is the id of the class
     */
    private final int id=3;

    /**
     * This is the construction of the class
     * @param limit this is the limitation to impose
     * @param userID this is the username of the player who is imposing the limitation
     */
    public ApplyLimitation(Limitation limit, String userID) {
        this.limit = limit;
        this.userID = userID;
    }

    /**
     * This perform the limitation
     * @param game this is the game to handle
     * @return true if the limitation is imposed correctly
     */
    @Override
    public boolean perform(Game game) {
        for (int i=game.getCurrentTurn().getId()+1; i<(game.getCurrentTurn().getId()+game.getNPlayers()); i++ ){
            game.getTurns().get(i).addLimitation(limit);
        }
        game.getCurrentTurn().getPhases().get(game.getCurrentTurn().getPhases().size()-1).addAction(this);
        return true;
    }

    /**
     * @return the id of the class
     */
    public int getId() {
        return id;
    }

    /**
     * @return the worker ID
     */
    @Override
    public int getWorkerID() {
        return 0;
    }
}
