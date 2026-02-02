package it.polimi.ingsw.nemesi.clientGUI.buttonListeners;

import it.polimi.ingsw.nemesi.clientGUI.UIAction;
import it.polimi.ingsw.nemesi.clientGUI.ViewController;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;


/**
 * Move button Action Listener
 *
 * Handle onAction of Move button
 */
public class MoveButtonListener  extends ButtonListener implements EventHandler<ActionEvent> {
    ViewController viewController;



    public MoveButtonListener(ViewController viewController, Object lock) {
        super(lock);
        this.viewController = viewController;
    }

    @Override
    public void handle(ActionEvent e) {
        //update UI
        viewController.moveButtonPressed(true);
        //clear selected block
        viewController.selectedBlock(0);
        //clear current action
        viewController.setCurrentAction(new UIAction());
    }
}