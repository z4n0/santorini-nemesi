package it.polimi.ingsw.nemesi;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

//@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@DisplayName("handler Test")
class HandlerTest {
    private Handler instance;

    @BeforeEach
    public void preparer() {
        StandardInitializer init = new StandardInitializer();
        Game game = init.getNewGame(2);

        Controller controller = new Controller();

        this.instance = new Handler();

        controller.setCurrentGame(game);

        instance.setController(controller);

        instance.addPlayer("Mega");
        instance.addPlayer("Dropbox");
    }

    @Test
    @DisplayName("isReady test")
    void isReadyTest(){
        boolean prova = instance.isReady();
        assertTrue(prova);
    }


}