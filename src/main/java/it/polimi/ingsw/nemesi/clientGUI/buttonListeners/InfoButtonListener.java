package it.polimi.ingsw.nemesi.clientGUI.buttonListeners;

import it.polimi.ingsw.nemesi.clientGUI.ViewController;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.control.Hyperlink;
import javafx.scene.layout.StackPane;

/**
 * Info button Action Listener
 *
 * Handle onAction of show Info Button on cards
 */
public class InfoButtonListener extends ButtonListener implements EventHandler<ActionEvent> {
    ViewController viewController;
    StackPane card;
    int id;
    String style;

    public InfoButtonListener(ViewController viewController, Object lock, StackPane cardPane, int cardId) {
        super(lock);
        this.viewController = viewController;
        this.card = cardPane;
        id=cardId;
        style = card.getStyle();
    }

    @Override
    public void handle(ActionEvent e) {
        //get card
        Hyperlink hyperlink = (Hyperlink) card.lookup("#cl"+id);
        //if active card
        if (hyperlink.isVisible()){
            //rotate card and show info
            viewController.rotateCard(card,id);
        }
        else {
            //rotate card and set old style
            viewController.cunterRotateCard(card, id,style);
        }
    }
}
