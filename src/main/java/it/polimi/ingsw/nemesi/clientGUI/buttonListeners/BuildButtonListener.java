package it.polimi.ingsw.nemesi.clientGUI.buttonListeners;

import it.polimi.ingsw.nemesi.clientGUI.UIAction;
import it.polimi.ingsw.nemesi.clientGUI.ViewController;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;

/**
 * Build button Action Listener
 *
 * Handle onAction of build and block choosing buttons
 */
public class BuildButtonListener  extends ButtonListener implements EventHandler<ActionEvent> {
    private ViewController viewController;
    private int type;

    /**
     *
     * @param viewController
     * @param lock
     * @param type
     * 0 build button
     * 1 block 1
     * 2 block 2
     * 3 block 3
     * 4 block 4 (Dome)
     */
    public BuildButtonListener(ViewController viewController, Object lock,int type) {
        super(lock);
        this.viewController = viewController;
        this.type =type;

    }


    @Override
    public void handle(ActionEvent e) {
        // Get current action
        UIAction action = viewController.getCurrentAction();

        // If build button pressed
        if (type==0) {
            //Update UI
            viewController.moveButtonPressed(false);
            //Create and save new Build Action with id block 0 (No block selected)
            viewController.setCurrentAction(new UIAction());
            viewController.getCurrentAction().setIDBlock(0);
        }else{
            //Set correct block type to current action
            action.setIDBlock(type);
            //Update UI
            viewController.selectedBlock(type);
            viewController.setMessageOnMap("choose the worker");
        }
    }
}