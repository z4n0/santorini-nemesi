package it.polimi.ingsw.nemesi.clientGUI.buttonListeners;

import it.polimi.ingsw.nemesi.clientGUI.ViewController;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.control.TextField;

/**
 * Play button Action Listener
 *
 * Handle onAction of Play Button
 */
public class PlayButtonListener extends ButtonListener implements EventHandler<ActionEvent>{
    private TextField usernameTextField;
    private ViewController viewController;

    public PlayButtonListener(TextField usernameTextField, Object lock, ViewController viewController) {
        super(lock);
        this.usernameTextField = usernameTextField;
        this.viewController=viewController;
    }

    @Override
    public void handle(ActionEvent e) {
        //get input
        String username = usernameTextField.getText().trim();

        // If empty do nothing
        if (username.length() == 0){
            return;
        }

        //set username
        viewController.setUsername(username);

        awake();
    }

}