package it.polimi.ingsw.nemesi.clientGUI.buttonListeners;

import it.polimi.ingsw.nemesi.clientGUI.ViewController;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.layout.*;

/**
 * Card Action Listener
 *
 * Handle click on a Card when choosing cards
 */
public class CardButtonListener extends ButtonListener implements EventHandler<ActionEvent> {
    ViewController viewController;
    StackPane card;
    int id;
    //left cards to choose
    static int n;

    /**
     *
     * @param viewController
     * @param lock
     * @param n cards to choose
     * @param cardPane card view
     * @param cardId
     */
    public CardButtonListener(ViewController viewController, Object lock, int n, StackPane cardPane, int cardId) {
        super(lock);
        this.viewController = viewController;
        this.card = cardPane;
        id=cardId;
        this.n = n;
    }

    @Override
    public void handle(ActionEvent e) {
        //Update view for selected card
        card.setStyle(card.getStyle()+";-fx-border-color: red;-fx-border-radius: 5;-fx-border-width: 3");
        //Disable the card in order to prevent more click on the same card
        card.setDisable(true);
        //update left card to choose value
        n--;
        //add id to choosen cards
        viewController.getChoosenCards().add(id);

        //if there are no more cards to choose
        if (n==0){
            //update view
            viewController.hideAllCards();
            viewController.hideAll();
            //awake caller, data ready
            awake();
        }

    }
}
