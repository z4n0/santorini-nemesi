package it.polimi.ingsw.nemesi.clientGUI;

import it.polimi.ingsw.nemesi.clientGUI.buttonListeners.MoveButtonListener;
import it.polimi.ingsw.nemesi.clientGUI.buttonListeners.PlaceWorkerButtonListener;
import it.polimi.ingsw.nemesi.spot.Spot;
import it.polimi.ingsw.nemesi.spot.Worker;
import it.polimi.ingsw.nemesi.utilities.MapUtility;
import javafx.collections.ObservableList;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;

import org.junit.Test;
import org.testfx.framework.junit.ApplicationTest;

import java.awt.*;
import java.util.ArrayList;

import static org.junit.Assert.*;

/**
 * GUI main test class
 */
public class LauncherTest extends ApplicationTest {
    private Scene scene;
    private ViewController viewController;

    /**
     * Setup all graphics element needed
     * @param stage
     * @throws Exception
     */
    @Override
    public void start(Stage stage) throws Exception {
        //load font
        Font.loadFont(getClass().getResourceAsStream("/fonts/LillyBelle.ttf"), 14);

        //new ViewController
        viewController = new ViewController(System.getProperty("user.language"));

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
        scene = new Scene(stackPane);

        //Load first elements of viewcontroller
        viewController.load(scene,stackPane);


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


    /**
     * Test insert username view
     * @throws InterruptedException
     */
    @Test
    public void testUsernameInput () throws InterruptedException {
        String userName = "matteo";
        (new Thread() {
            public void run() {
                try {
                    Thread.sleep(300);
                    Button play = (Button) scene.lookup("#playButton");
                    TextField tx = (TextField) scene.lookup("#usernameTextField");

                    clickOn(tx);
                    tx.setText(userName);
                    clickOn(play);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }).start();

        assertEquals(userName,viewController.askUsername());

    }

    /**
     * Test # players choosing view and check consistency
     * @throws InterruptedException
     */
    @Test
    public void testNPlayersInput () throws InterruptedException {
        for (int i=2; i<=3;i++) {

            int finalI = i;
            (new Thread() {
                public void run() {
                    try {
                        Thread.sleep(300);
                        Button two = (Button) scene.lookup("#twoplayersButton");
                        Button three = (Button) scene.lookup("#threeplayersButton");
                        if (finalI ==2){
                            clickOn(two);
                        }else {
                            clickOn(three);
                        }
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }
            }).start();

            assertEquals(i, viewController.askNPlayers());
        }
    }

    /**
     * Test color choosing view
     * @throws InterruptedException
     */
    @Test
    public void testColorChoosing () throws InterruptedException {
        for (int i=1; i<=3;i++) {

            int finalI = i;
            (new Thread() {
                public void run() {
                    try {
                        Thread.sleep(300);
                        Button one = (Button) scene.lookup("#coloroneButton");
                        Button two = (Button) scene.lookup("#colortwoButton");
                        Button three = (Button) scene.lookup("#colorthreeButton");
                        if (finalI==1){
                            clickOn(one);
                        }
                        else if (finalI==2){
                            clickOn(two);
                        }else {
                            clickOn(three);
                        }
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }
            }).start();

            ArrayList<Integer> availableColors = new ArrayList<>();
            availableColors.add(1);
            availableColors.add(2);
            availableColors.add(3);
            assertEquals(i, viewController.askColor(availableColors));
        }
    }

    /**
     * Test Ask first player view
     * @throws InterruptedException
     */
    @Test
    public void testAskFirstPlayer () throws InterruptedException {
        for (int i=1; i<=3;i++) {

            int finalI = i;
            (new Thread() {
                public void run() {
                    try {
                        Thread.sleep(300);
                        Button one = (Button) scene.lookup("#playeroneButton");
                        Button two = (Button) scene.lookup("#playertwoButton");
                        Button three = (Button) scene.lookup("#playerthreeButton");
                        if (finalI==1){
                            clickOn(one);
                        }
                        else if (finalI==2){
                            clickOn(two);
                        }else {
                            clickOn(three);
                        }
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }
            }).start();

            ArrayList<String> players = new ArrayList<>();
            players.add("P1");
            players.add("P2");
            players.add("P3");
            assertEquals(players.get(i-1), viewController.askFirstPlayer(players));
        }
    }

    /**
     * Test Card view 1 - info button check
     * @throws InterruptedException
     */
    @Test
    public void testCards1 () throws InterruptedException {

        ArrayList<Integer> cards = new ArrayList<Integer>();
        cards.add(1);
        cards.add(2);
        cards.add(3);
        cards.add(4);
        cards.add(5);
        cards.add(6);
        cards.add(8);
        cards.add(9);
        cards.add(10);
        cards.add(20);
        cards.add(21);
        cards.add(22);
        cards.add(29);
        cards.add(30);



            (new Thread() {
                public void run() {
                    try {
                        Thread.sleep(200);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                    for (int j = 0; j<2;j++) {
                        for (int i = 0; i < cards.size(); i++) {
                            Button info = (Button) scene.lookup("#ib" + cards.get(i));
                            info.fire();
                        }
                        try {
                            Thread.sleep(700);
                        } catch (InterruptedException e) {
                            e.printStackTrace();
                        }
                    }
                    Hyperlink card = (Hyperlink) scene.lookup("#cl"+2);
                    clickOn(card);
                }
            }).start();


        viewController.askCards(cards,1);

    }

    /**
     * test waiting view with and without animation
     * @throws InterruptedException
     */
    @Test
    public void testWaitingScreen () throws InterruptedException {
        viewController.showWaitingScreen("TEST 1",false);

        VBox waitingVbox = (VBox) scene.lookup("#waitingVbox");
        Label waitingLabel = (Label) scene.lookup("#waitingLabel");

        Thread.sleep(500);

        assertTrue(waitingVbox.isVisible() && waitingLabel.isVisible());
        assertEquals("TEST 1", waitingLabel.getText());


        viewController.showWaitingScreen("COMPLETED",true);

        Thread.sleep(500);

        assertTrue(waitingVbox.isVisible() && waitingLabel.isVisible());
        assertEquals("COMPLETED", waitingLabel.getText());

        Thread.sleep(1000);
    }

    /**
     * Test card view 2 - card choosing
     * @throws InterruptedException
     */
    @Test
    public void testCards2 () throws InterruptedException {
        ArrayList<Integer> cards = new ArrayList<Integer>();
        cards.add(1);
        cards.add(2);
        cards.add(3);
        cards.add(4);
        cards.add(5);
        cards.add(6);
        cards.add(8);
        cards.add(9);
        cards.add(10);
        cards.add(20);
        cards.add(21);
        cards.add(22);
        cards.add(29);
        cards.add(30);

        for (int i=0; i<cards.size();i++) {

            int finalI = i;
            (new Thread() {
                public void run() {
                    try {
                        Thread.sleep(200);
                        Hyperlink card = (Hyperlink) scene.lookup("#cl"+cards.get(finalI));
                        card.fire();
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }
            }).start();


            assertEquals(cards.get(i), viewController.askCards(cards,1).get(i));
        }
    }


    /**
     * Test all buildings with a worker on every spot
     * @throws InterruptedException
     */
    @Test
    public void testMap1 () throws InterruptedException {
        Spot[][] map = MapUtility.getEmptyMap(5,5);
        ArrayList<Integer> leftBlocks = getLeftBlocks();

        ImageView [][][] mapUI = viewController.getMap();

        for (int z=0;z<4;z++) {
            viewController.updateMapView(map, leftBlocks);
            for (int c = 1; c <= 3; c++) {
                for (int i = 0; i < 5; i++) {
                    for (int j = 0; j < 5; j++) {
                        viewController.showWorker(i, j, z, c);
                        assertTrue(mapUI[i][j][4].isVisible());
                        if (z>0){
                            assertTrue(mapUI[i][j][z-1].isVisible());
                        }
                    }
                }
                Thread.sleep(600);
            }
            map = MapUtility.getMapWithLevel(z+1);
        }


    }

    /**
     * Test all buildings with a dome on every spot
     * @throws InterruptedException
     */
    @Test
    public void testMap2 () throws InterruptedException {
        Spot[][] map = MapUtility.getEmptyMap(5,5);
        ArrayList<Integer> leftBlocks = getLeftBlocks();

        ImageView [][][] mapUI = viewController.getMap();

        for (int z=0;z<4;z++) {
            viewController.updateMapView(map, leftBlocks);
            for (int i = 0; i < 5; i++) {
                for (int j = 0; j < 5; j++) {
                    viewController.showDome(i,j,z);
                    assertTrue(mapUI[i][j][3].isVisible());
                    if (z>0){
                        assertTrue(mapUI[i][j][z-1].isVisible());
                    }
                }
            }
            Thread.sleep(600);
            map = MapUtility.getMapWithLevel(z+1);
        }


    }

    /**
     * Test map info HUD
     * @throws InterruptedException
     */
    @Test
    public void testMap3 () throws InterruptedException {
        Spot[][] map = MapUtility.getEmptyMap(5,5);
        ArrayList<Integer> leftBlocks = getLeftBlocks();

        viewController.updateMapView(map,leftBlocks);

        ArrayList<String> usernames = new ArrayList<>();
        usernames.add("P1");
        usernames.add("P2");
        usernames.add("P3");

        ArrayList<Integer> cardIndex = new ArrayList<>();
        cardIndex.add(1);
        cardIndex.add(2);
        cardIndex.add(3);

        viewController.setUsername("P1");

        viewController.showMapHud(usernames,cardIndex);

        Thread.sleep(500);

        Label namelabel;
        for (int i=0; i<usernames.size();i++){
            namelabel = (Label) scene.lookup("#namelabel"+i);
            assertTrue(namelabel.isVisible());
            assertEquals(usernames.get(i), namelabel.getText());
        }

        viewController.setMessageOnMap("This is a Test");

        Thread.sleep(500);

        StackPane stackPane = (StackPane) scene.lookup("#notifyStackPane");
        Label notifyLabel = (Label) scene.lookup("#notifyLabel");

        assertTrue(stackPane.isVisible() && notifyLabel.isVisible());
        assertEquals("This is a Test",notifyLabel.getText());

    }

    /**
     * test workers placing on map
     * @throws InterruptedException
     */
    @Test
    public void testMap4 () throws InterruptedException {
        Spot[][] map = MapUtility.getEmptyMap(5,5);
        ArrayList<Integer> leftBlocks = getLeftBlocks();

        ArrayList<String> usernames = new ArrayList<>();
        usernames.add("P1");
        usernames.add("P2");
        usernames.add("P3");

        ArrayList<Integer> cardIndex = new ArrayList<>();
        cardIndex.add(1);
        cardIndex.add(2);
        cardIndex.add(3);
        viewController.setUsername("P1");
        viewController.updateMapView(map,leftBlocks);

        (new Thread() {
            public void run() {
                try {
                    Thread.sleep(800);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
                viewController.setColor(3);
                Hyperlink mapl1=(Hyperlink) scene.lookup("#l" + 0 + 0);
                Hyperlink mapl2=(Hyperlink) scene.lookup("#l" + 4 + 4);

                clickOn(mapl1);
                clickOn(mapl2);

            }
        }).start();


        ArrayList<Point> points = viewController.placeWorkers(usernames,cardIndex);

        assertEquals(new Point(0,0), points.get(0));
        assertEquals(new Point(4,4), points.get(1));

        map[0][0]= new Worker(map[0][0], "P1", 3,0);
        map[4][4]= new Worker(map[4][4], "P1", 3,1);

        ImageView [][][] mapUI = viewController.getMap();

        viewController.updateMapView(map,leftBlocks);

        assertTrue(mapUI[0][0][4].isVisible() && mapUI[4][4][4].isVisible());


    }

    /**
     * Simulate a real turn
     * Move > Build > Undo > EndTurn
     * @throws InterruptedException
     */
    @Test
    public void testMap5 () throws InterruptedException {
        Spot[][] map = MapUtility.getEmptyMap(5,5);
        ArrayList<Integer> leftBlocks = getLeftBlocks();

        viewController.updateMapView(map,leftBlocks);

        (new Thread() {
            public void run() {
                try {
                    Thread.sleep(800);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
                viewController.setColor(3);
                viewController.showWorker(2,2,0);
                Hyperlink mapl1=(Hyperlink) scene.lookup("#l" + 2 + 2);
                Hyperlink mapl2=(Hyperlink) scene.lookup("#l" + 2 + 1);

                Hyperlink moveButton = (Hyperlink) scene.lookup("#moveButton");

                clickOn(moveButton);
                clickOn(mapl1);
                clickOn(mapl2);

                viewController.updateMapView(map,leftBlocks);
                viewController.showWorker(2,1,0);

                try {
                    Thread.sleep(800);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
                mapl1=(Hyperlink) scene.lookup("#l" + 2 + 1);
                mapl2=(Hyperlink) scene.lookup("#l" + 2 + 2);

                Hyperlink buildButton = (Hyperlink) scene.lookup("#buildButton");
                ArrayList<Hyperlink> lblocks = new ArrayList<>();
                for (int i=1;i<5;i++) {
                    lblocks.add((Hyperlink) scene.lookup("#linkBlock"+i));
                }



                clickOn(buildButton);

                for (int i=0;i<4;i++) {
                    clickOn(lblocks.get(i));
                }

                clickOn(lblocks.get(0));

                clickOn(mapl1);
                clickOn(mapl2);

                try {
                    Thread.sleep(800);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
                Hyperlink undoButton = (Hyperlink) scene.lookup("#undoButton");

                clickOn(undoButton);

                try {
                    Thread.sleep(800);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
                Hyperlink endTurnButton = (Hyperlink) scene.lookup("#endButton");

                clickOn(endTurnButton);
                viewController.hideControls();

            }
        }).start();

        Thread.sleep(200);
        UIAction action = viewController.askAction();

        UIAction expectedAction = new UIAction();
        expectedAction.getPoints().add(new Point(2,2));
        expectedAction.getPoints().add(new Point(2,1));

        assertTrue(expectedAction.equals(action));


        action = viewController.askAction();

        expectedAction = new UIAction();
        expectedAction.getPoints().add(new Point(2,1));
        expectedAction.getPoints().add(new Point(2,2));
        expectedAction.setIDBlock(1);

        assertTrue(expectedAction.equals(action));

        action = viewController.askAction();

        expectedAction = new UIAction();
        expectedAction.setUndo(true);

        assertTrue(expectedAction.equals(action));

        action = viewController.askAction();

        expectedAction = new UIAction();
        expectedAction.setEndTurn(true);

        assertTrue(expectedAction.equals(action));


    }

    private ArrayList<Integer> getLeftBlocks(){
        ArrayList<Integer> leftBlocks = new ArrayList<>();
        leftBlocks.add(0);
        leftBlocks.add(22);
        leftBlocks.add(18);
        leftBlocks.add(14);
        leftBlocks.add(18);
        return leftBlocks;
    }


}