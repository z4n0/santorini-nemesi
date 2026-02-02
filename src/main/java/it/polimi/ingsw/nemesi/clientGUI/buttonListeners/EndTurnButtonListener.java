package it.polimi.ingsw.nemesi.clientGUI.buttonListeners;

import it.polimi.ingsw.nemesi.clientGUI.ViewController;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;

/**
 * End turn button Action Listener
 *
 * Handle onAction of End Turn Button
 */
public class EndTurnButtonListener  extends ButtonListener implements EventHandler<ActionEvent> {
    ViewController viewController;

    public EndTurnButtonListener(ViewController viewController, Object lock) {
        super(lock);
        this.viewController = viewController;

    }

    @Override
    public void handle(ActionEvent e) {
        //set action properties
        viewController.getCurrentAction().setEndTurn(true);

        awake();

    }
}