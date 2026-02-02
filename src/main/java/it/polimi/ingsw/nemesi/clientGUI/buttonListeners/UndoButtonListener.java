package it.polimi.ingsw.nemesi.clientGUI.buttonListeners;

import it.polimi.ingsw.nemesi.clientGUI.ViewController;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;

/**
 * Handle onAction of Undo Button
 */
public class UndoButtonListener  extends ButtonListener implements EventHandler<ActionEvent> {
    ViewController viewController;



    public UndoButtonListener(ViewController viewController, Object lock) {
        super(lock);
        this.viewController = viewController;
    }

    @Override
    public void handle(ActionEvent e) {
        //Set current Action as Undo Action
        viewController.getCurrentAction().setUndo(true);

        awake();

    }
}