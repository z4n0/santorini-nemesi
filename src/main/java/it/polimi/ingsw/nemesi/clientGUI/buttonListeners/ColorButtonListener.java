package it.polimi.ingsw.nemesi.clientGUI.buttonListeners;

import it.polimi.ingsw.nemesi.clientGUI.ViewController;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;

/**
 * Color button Action Listener
 *
 * Handle onAction of color buttons
 */
public class ColorButtonListener  extends ButtonListener implements EventHandler<ActionEvent> {
    ViewController viewController;
    int n;

    public ColorButtonListener(ViewController viewController, Object lock,int n) {
        super(lock);
        this.viewController = viewController;
        this.n = n;
    }

    @Override
    public void handle(ActionEvent e) {
        //set color chooser
        viewController.setColor(n);

        //awake caller
        awake();

    }
}