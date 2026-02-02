package it.polimi.ingsw.nemesi.clientGUI.buttonListeners;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;


public abstract class ButtonListener implements EventHandler<ActionEvent> {
    private Object lock;

    public ButtonListener(Object lock){
        this.lock = lock;
    }

    /**
     *  Awake the thread who was waiting for input
     */
    public void awake(){
        synchronized (lock) {
            lock.notifyAll();
        }
    }

}
