package it.polimi.ingsw.nemesi.clientGUI.buttonListeners;

import it.polimi.ingsw.nemesi.clientGUI.ViewController;
import javafx.event.ActionEvent;

import java.awt.*;


/**
 *
 * Handle onAction of every spot of map when placing workers
 */
public class PlaceWorkerButtonListener extends ButtonListener{
    private ViewController viewController;
    private int x;
    private int y;

    public PlaceWorkerButtonListener(Object lock, ViewController viewController, int x, int y) {
        super(lock);
        this.viewController = viewController;
        this.x=x;
        this.y=y;
    }

    @Override
    public void handle(ActionEvent actionEvent) {

        if (viewController.isFree(x,y)){

            viewController.disableMapLink(x,y);
            //update view
            viewController.showWorker(x,y,0);
            //set data
            viewController.getPoints().add(new Point(x,y));

            //if two workers placed
            if (viewController.getPoints().size()==2){
                viewController.disableAllMapLinks();
                awake();
            }
        }

    }

}
