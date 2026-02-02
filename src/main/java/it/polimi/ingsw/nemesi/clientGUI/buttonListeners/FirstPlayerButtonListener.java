package it.polimi.ingsw.nemesi.clientGUI.buttonListeners;

import it.polimi.ingsw.nemesi.clientGUI.ViewController;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;

/**
 * First Player button Action Listener
 *
 * Handle onAction of player names Buttons
 */
public class FirstPlayerButtonListener  extends ButtonListener implements EventHandler<ActionEvent> {
    ViewController viewController;
    int n;

    public FirstPlayerButtonListener(ViewController viewController, Object lock,int n) {
        super(lock);
        this.viewController = viewController;
        this.n = n;
    }

    @Override
    public void handle(ActionEvent e) {
        // set first player index
        viewController.setFirstPlayer(n);

        awake();

    }
}