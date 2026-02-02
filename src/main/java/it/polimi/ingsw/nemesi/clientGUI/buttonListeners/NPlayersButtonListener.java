package it.polimi.ingsw.nemesi.clientGUI.buttonListeners;

import it.polimi.ingsw.nemesi.clientGUI.ViewController;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;


/**
 * Number of player button Action Listener
 *
 * Handle onAction of number of player buttons
 */
public class NPlayersButtonListener extends ButtonListener implements EventHandler<ActionEvent> {
    ViewController viewController;
    private Object lock;
    int n;

    public NPlayersButtonListener(ViewController viewController, Object lock,int n) {
        super(lock);
        this.viewController = viewController;
        this.n = n;
    }

    @Override
    public void handle(ActionEvent e) {
        // set # of players
        viewController.setNplayers(n);

        awake();

    }
}
