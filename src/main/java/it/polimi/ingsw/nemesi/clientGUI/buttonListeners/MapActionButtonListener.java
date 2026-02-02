package it.polimi.ingsw.nemesi.clientGUI.buttonListeners;

import it.polimi.ingsw.nemesi.clientGUI.UIAction;
import it.polimi.ingsw.nemesi.clientGUI.ViewController;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;

import java.awt.*;

/**
 *
 * Handle onAction of every map spot
 */
public class MapActionButtonListener  extends ButtonListener implements EventHandler<ActionEvent> {
    ViewController viewController;
    int x;
    int y;


    public MapActionButtonListener(ViewController viewController, Object lock,int x,int y) {
        super(lock);
        this.viewController = viewController;
        this.x = x;
        this.y = y;
    }

    @Override
    public void handle(ActionEvent e) {
        //Get current action
        UIAction action = viewController.getCurrentAction();

        //If it is a move action
        if (action.getIDBlock()==null){
            //If it is the first spot choosen
            if (action.getPoints().size()==0){
                //there must be a worker on the first spot choosen
                if (!viewController.thereIsAWorker(x,y)){return;}
                //add coords
                action.getPoints().add(new Point(x,y));

                viewController.setMessageOnMap("choose where to move");
            }
            //else It's the second spot choosen
            else {
                //set spot
                action.getPoints().add(new Point(x,y));
                awake();
            }
        }

        //else It's a build action
        else{
            if (action.getIDBlock()==0){
                viewController.setMessageOnMap("Select a block first");
            }else{
                if (action.getPoints().size()==0){
                    //there must be a worker on the first spot choosen
                    if (!viewController.thereIsAWorker(x,y)){return;}
                    action.getPoints().add(new Point(x,y));
                    viewController.setMessageOnMap("choose where to build");
                }else {
                    action.getPoints().add(new Point(x,y));
                    awake();
                }
            }
        }


    }
}