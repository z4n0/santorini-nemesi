package it.polimi.ingsw.nemesi.actions;

import it.polimi.ingsw.nemesi.Game;
import it.polimi.ingsw.nemesi.StandardInitializer;
import it.polimi.ingsw.nemesi.limitations.AthenaLimitation;
import it.polimi.ingsw.nemesi.turn.MovePhase;
import it.polimi.ingsw.nemesi.turn.Turn;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ApplyLimitationTest {
    /**
     * This is the game to test
     */
    Game game;

    /**
     * This is the initializer for the game
     */
    final StandardInitializer initializer = new StandardInitializer();

    /**
     * Prepare the game for the test
     */
    @BeforeEach
    void preparer(){
        game = initializer.getNewGame(2);
        game.addTurn(new Turn(0));
        game.addTurn(new Turn(1));
        game.addTurn(new Turn(2));
        game.setCurrentTurn(game.getTurns().get(0));
        game.getCurrentTurn().setOwner("Mega");
        game.getCurrentTurn().addPhase(new MovePhase());
    }
    /**
     * This test if the perform perform correctly
     */
    @Test
    void perform() {
        Action action = new ApplyLimitation(new AthenaLimitation(), "Mega");
        action.perform(game);
        //Check if the perform is correct
        assertEquals(1, game.getTurns().get(1).getLimitations().size());
        assertEquals(0, game.getTurns().get(0).getLimitations().size());
        assertEquals(0, game.getTurns().get(2).getLimitations().size());
        if (game.getTurns().get(1).getLimitations().size()==1){
            assertTrue(game.getTurns().get(1).getLimitations().get(0) instanceof AthenaLimitation);
        }
    }
}