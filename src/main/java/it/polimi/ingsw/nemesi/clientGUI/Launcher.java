package it.polimi.ingsw.nemesi.clientGUI;

import javafx.application.Application;
import javafx.collections.ObservableList;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * GUI Launcher
 */
public class Launcher extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        //load font
        Font.loadFont(getClass().getResourceAsStream("/fonts/LillyBelle.ttf"), 14);

        //new ViewController
        ViewController viewController = new ViewController(System.getProperty("user.language"));

        //Load main graphics components from fxml
        FXMLLoader loader = new FXMLLoader();
        loader.setLocation(getClass().getResource("/back.fxml"));
        VBox vbox = (VBox) loader.load();

        FXMLLoader userloader = new FXMLLoader();
        userloader.setLocation(getClass().getResource("/username.fxml"));
        VBox vbox1 = (VBox) userloader.load();

        // Put all inside a stackpane
        StackPane stackPane = new StackPane();

        ObservableList components = stackPane.getChildren();

        components.addAll(vbox,vbox1);

        // Add stackpane to scene
        Scene scene = new Scene(stackPane);

        //Load first elements of viewcontroller
        viewController.load(scene,stackPane);

        //Create and start ClientThread as Deamon
        ClientThread uiThread = new ClientThread(viewController);
        Thread ut = new Thread(uiThread);
        ut.setDaemon(true);
        ut.start();

        //Stage settings
        stage.setScene(scene);
        stage.setMaxHeight(810.0);
        stage.setMaxWidth(1100.0);
        stage.getIcons().add(new Image(getClass().getResourceAsStream("/images/icon.png")));
        scene.setFill(new Color(0.043, 0.114, 0.210,1));
        stage.setTitle("Santorini - Nemesi Edition");
        stage.setResizable(false);

        //show stage
        stage.show();


    }

    public static void main(String[] args) {
        launch();
    }

}