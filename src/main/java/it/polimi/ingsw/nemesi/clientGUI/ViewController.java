package it.polimi.ingsw.nemesi.clientGUI;

import it.polimi.ingsw.nemesi.clientGUI.buttonListeners.*;
import it.polimi.ingsw.nemesi.spot.Spot;
import javafx.animation.Interpolator;
import javafx.animation.PauseTransition;
import javafx.animation.RotateTransition;
import javafx.application.Platform;
import javafx.collections.ObservableList;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.transform.Rotate;
import javafx.util.Duration;

import java.awt.*;
import java.io.*;
import java.util.ArrayList;
import java.util.Scanner;


public class ViewController {
    //Map UI elements
    private ImageView[][][] map;
    private Hyperlink[][] mapLinks;
    //Cards info
    private ArrayList<UICard> cards;

    private Scene scene;
    private StackPane mainStackPane;

    private Object lock = new Object();

    //Controller Data
    private String username;
    private int nplayers;
    private int color;
    private int firstPlayer;
    private ArrayList<Point> points;
    private ArrayList<Integer> choosenCards;
    private ArrayList<String> usernames;
    private UIAction currentAction;

    //is waiting screen showed
    private boolean isWaiting;
    //is info hud already loaded
    private boolean hudloaded;
    //is the game in play mode? (play mode->first turn started)
    private boolean playMode;


    public ViewController(String language) {
        this.map = new ImageView[5][5][5];
        this.mapLinks = new Hyperlink[5][5];
        this.cards = new ArrayList<UICard>();
        this.choosenCards = new ArrayList<Integer>();
        loadCardInfo(language);
        hudloaded=false;
        playMode=false;
    }

    /**
     * Load graphic contents
     *
     * @param scene
     * @param mainStackPane
     */
    public void load(Scene scene,StackPane mainStackPane){
        this.scene = scene;
        this.mainStackPane = mainStackPane;
        loadBlocks();
        loadMapLinks();
        loadMessageOnMap();
        loadMapHudActions();
    }

    /**
     * Load All buildable and movable pieces
     */
    public void loadBlocks(){
        for (int i=0;i<5;i++){
            for (int j=0;j<5;j++){
                for (int z=0;z<5;z++) {
                    if (z<4) {
                        map[i][j][z] = (ImageView) scene.lookup("#b" + i + j + (z + 1));
                    }else {
                        map[i][j][z] = (ImageView) scene.lookup("#w" + i + j);
                    }
                }
            }
        }
    }

    protected ImageView[][][] getMap(){
        return map;
    }

    /**
     * Load All map Links
     */
    public void loadMapLinks(){
        for (int i=0;i<5;i++) {
            for (int j = 0; j < 5; j++) {
                mapLinks[i][j]=(Hyperlink) scene.lookup("#l" + i + j);
            }
        }
    }

    /**
     * Load All card info from file
     */
    public void loadCardInfo(String language){
        try {
            //load id and image path
            InputStream in = (ViewController.class.getResourceAsStream("/cardList.santorini"));
            BufferedReader br = new BufferedReader(new InputStreamReader(in));
            String line;
            while ((line = br.readLine()) != null) {
                String[] data = line.split("-");
                UICard card = new UICard();
                card.setId(Integer.parseInt(data[0]));
                card.setImage(data[1]);
                cards.add(card);
            }
            br.close();

        } catch (FileNotFoundException e) {
            System.out.println("An error occurred.");
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }

        //load name and description
        InputStream in;
        if (language.equalsIgnoreCase("it")){
            in = (ViewController.class.getResourceAsStream("/cardInfo-IT.santorini"));
        }
        else{
            in = (ViewController.class.getResourceAsStream("/cardInfo-EN.santorini"));
        }

        try {
            BufferedReader br = new BufferedReader(new InputStreamReader(in));
            String line;
            int i = 0;
            while ((line = br.readLine()) != null) {
            String[] data = line.split("-");
            cards.get(i).setName(data[1]);
            cards.get(i).setDescription(data[2]);
            i++;
            }
        br.close();

        } catch (FileNotFoundException e) {
            System.out.println("An error occurred.");
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Ask the user to insert an username
     * @return username
     * @throws InterruptedException
     */
    public String askUsername() throws InterruptedException {
        hideAll();
        VBox dataVbox = (VBox) scene.lookup("#insertdataVbox");
        dataVbox.setVisible(true);
        VBox usernameVbox = (VBox) scene.lookup("#usernameVbox");
        usernameVbox.setVisible(true);
        Label askUsernameLabel = (Label) scene.lookup("#usernameLabel");
        Button play = (Button) scene.lookup("#playButton");
        TextField tx = (TextField) scene.lookup("#usernameTextField");
        if (username!=null){
            Platform.runLater(new Runnable() {
                @Override
                public void run() {
                    askUsernameLabel.setText("Sorry, already in use");
                }
            });
        }
        play.setOnAction(new PlayButtonListener(tx,lock,this));
        waitForAnswer();
        return tx.getText();
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
        this.usernames = new ArrayList<>();
        usernames.add(username);
    }

    public ArrayList<String> getUsernames() {
        return usernames;
    }

    /**
     * Ask the user to insert the number of players that will take part to the game
     * @return n players
     * @throws InterruptedException
     */
    public int askNPlayers() throws InterruptedException {
        hideAll();
        VBox dataVbox = (VBox) scene.lookup("#insertdataVbox");
        dataVbox.setVisible(true);

        VBox nplayersVbox = (VBox) scene.lookup("#nplayersVbox");
        nplayersVbox.setVisible(true);


        Button two = (Button) scene.lookup("#twoplayersButton");
        Button three = (Button) scene.lookup("#threeplayersButton");


        two.setOnAction(new NPlayersButtonListener(this,lock,2));
        three.setOnAction(new NPlayersButtonListener(this,lock,3));

        waitForAnswer();

        return nplayers;
    }

    /**
     * Ask the user to choose a color from a list
     * @param availableColors
     * @return colorCode
     * @throws InterruptedException
     */
    public int askColor(ArrayList<Integer> availableColors) throws InterruptedException {
        hideAll();
        isWaiting=false;
        VBox dataVbox = (VBox) scene.lookup("#insertdataVbox");
        dataVbox.setVisible(true);

        VBox colorVbox = (VBox) scene.lookup("#colorVbox");
        colorVbox.setVisible(true);

        Button one = (Button) scene.lookup("#coloroneButton");
        Button two = (Button) scene.lookup("#colortwoButton");
        Button three = (Button) scene.lookup("#colorthreeButton");

        for (int color : availableColors){
            switch (color){
                case 1:{
                    one.setDisable(false);
                    one.setOnAction(new ColorButtonListener(this,lock,1));
                   break;
                }
                case 2:{
                    two.setDisable(false);
                    two.setOnAction(new ColorButtonListener(this,lock,2));
                    break;
                }
                case 3:{
                    three.setDisable(false);
                    three.setOnAction(new ColorButtonListener(this,lock,3));
                    break;
                }
            }
        }

        waitForAnswer();

        return color;
    }

    /**
     * Ask the user to choose the first player from a list
     * @param usernames
     * @return firstPlayer
     * @throws InterruptedException
     */
    public String askFirstPlayer(ArrayList<String> usernames) throws InterruptedException {
        hideAll();
        isWaiting=false;
        VBox dataVbox = (VBox) scene.lookup("#insertdataVbox");
        dataVbox.setVisible(true);

        VBox firstplayerVbox = (VBox) scene.lookup("#firstplayerVbox");
        firstplayerVbox.setVisible(true);

        HBox firstplayerHbox = (HBox) scene.lookup("#firstplayerHbox");

        Button one = (Button) scene.lookup("#playeroneButton");
        Button two = (Button) scene.lookup("#playertwoButton");
        Button three = (Button) scene.lookup("#playerthreeButton");
        if (usernames.size()==2){
            Platform.runLater(new Runnable() {
                @Override
                public void run() {
                    firstplayerHbox.getChildren().remove(three);
                    one.setText(usernames.get(0));
                    two.setText(usernames.get(1));
                }
            });
        }else {
            Platform.runLater(new Runnable() {
                @Override
                public void run() {
                    one.setText(usernames.get(0));
                    two.setText(usernames.get(1));
                    three.setText(usernames.get(2));
                }
            });
        }


        one.setOnAction(new FirstPlayerButtonListener(this,lock,0));
        two.setOnAction(new FirstPlayerButtonListener(this,lock,1));
        three.setOnAction(new FirstPlayerButtonListener(this,lock,2));

        waitForAnswer();

        return usernames.get(firstPlayer);
    }

    /**
     * Ask the user to choose a limited number of cards from a list
     * @param indexes
     * @param cardsToChoose
     * @return choosenCards
     * @throws InterruptedException
     */
    public ArrayList<Integer> askCards(ArrayList<Integer> indexes, int cardsToChoose) throws InterruptedException {
        hideAll();
        isWaiting=false;
        VBox dataVbox = (VBox) scene.lookup("#insertdataVbox");
        dataVbox.setVisible(true);

        showCards(mainStackPane.getChildren(),indexes, cardsToChoose);

        waitForAnswer();

        return choosenCards;
    }


    public void setNplayers(int n){
        nplayers=n;
    }

    public void setColor(int n){
        color=n;
    }

    public void setFirstPlayer(int firstPlayer) {
        this.firstPlayer = firstPlayer;
    }

    private void waitForAnswer() throws InterruptedException {
        synchronized (lock){
            lock.wait();
        }
    }

    /**
     * Show a waiting message with an animation
     * @param message
     */
    public void showWaitingScreen(String message, boolean animation){
        hideAll();

        VBox dataVbox = (VBox) scene.lookup("#insertdataVbox");
        dataVbox.setVisible(true);

        VBox waitingVbox = (VBox) scene.lookup("#waitingVbox");
        waitingVbox.setVisible(true);

        Label waitingLabel = (Label) scene.lookup("#waitingLabel");
        if (message.length()>24 && animation){
            waitingLabel.setStyle("-fx-font-size: 16;-fx-font-family: 'LillyBelle'");
        }
        else {
            waitingLabel.setStyle("-fx-font-size: 24;-fx-font-family: 'LillyBelle'");
        }



        ArrayList<Node> wb = new ArrayList<Node>();
        for (int i=1; i<5;i++){
            wb.add(waitingVbox.lookup("#wb"+i));
            wb.get(i-1).setVisible(false);
        }

        isWaiting=animation;

        Platform.runLater(new Runnable() {
            @Override
            public void run() {
                if (!animation){
                    waitingLabel.setWrapText(true);
                }

                waitingLabel.setText(message);

                animatedWaiting(wb,0);
            }
        });

    }

    /**
     * handle waiting animation
     * @param wb
     * @param state
     */
    private void animatedWaiting(ArrayList<Node> wb,int state){
        if (!isWaiting){
            return;
        }
        int stage=state;
        if (stage>3){
            stage=0;
            for (int i=0; i<4;i++){
                wb.get(i).setVisible(false);
            }
        }

        for (int i=0; i<=stage;i++){
            wb.get(stage).setVisible(true);
        }
        PauseTransition delay = new PauseTransition(Duration.millis(1200));
        int finalStage = stage;
        delay.setOnFinished(event -> animatedWaiting(wb, finalStage +1) );
        delay.play();


    }

    /**
     * update current map view and left blocks
     * @param newMap
     * @param leftBlocks
     */
    public void updateMapView(Spot[][] newMap, ArrayList<Integer> leftBlocks){
        hideAll();
        VBox mapVbox = (VBox) scene.lookup("#mapVbox");
        mapVbox.setVisible(true);

        ArrayList<Hyperlink> linkOnBlocks= new ArrayList<>();
        if (leftBlocks!=null){
            for (int i = 0; i<leftBlocks.size();i++){
                linkOnBlocks.add((Hyperlink) scene.lookup("#linkBlock"+(i+1)));
            }
        }

        Platform.runLater(new Runnable() {
            @Override
            public void run() {
                for (int i = 0; i<linkOnBlocks.size();i++){
                    if (linkOnBlocks.get(i)!=null)linkOnBlocks.get(i).setText(""+leftBlocks.get(i+1));
                }
            }
        });



        for (int i=0;i<5;i++){
            for (int j=0;j<5;j++){
                Spot currentspot=newMap[i][j];
                int z=0;

                while (currentspot.getId()!=0){
                    if (currentspot.getId()>=1 && currentspot.getId()<=3)z++;
                    currentspot=currentspot.getUnder();
                }

                currentspot=newMap[i][j];

                boolean[] blocksToHide = new boolean[5];
                for (int k=0;k<5;k++){
                    blocksToHide[k]=true;
                }
                while (currentspot.getId()!=0){


                    if (currentspot.getId()>=1 && currentspot.getId()<=3){
                        map[i][j][currentspot.getId()-1].setVisible(true);
                        blocksToHide[currentspot.getId()-1]=false;
                    }else if (currentspot.getId()==4){
                        showDome(i,j,z);
                        blocksToHide[3]=false;
                    }else if(currentspot.getId()==-1){
                        showWorker(i,j,z,currentspot.getColor());
                        playerColor(currentspot.getOwner(), currentspot.getColor());
                        blocksToHide[4]=false;
                    }

                    currentspot=currentspot.getUnder();
                }
                for (int k=0;k<5;k++){
                    if (blocksToHide[k] && map[i][j][k].isVisible()){
                        map[i][j][k].setVisible(false);
                    }
                }
            }
        }
    }

    /**
     * assign a color to specific player
     * @param player
     * @param color
     */
    public void playerColor(String player, int color){
        Label namelabel = new Label();
        StackPane nameBackground;
        for (int i = 0 ; i<3;i++){
                namelabel = (Label) scene.lookup("#namelabel" + i);
                nameBackground = (StackPane) scene.lookup("#nameBackground" + i);
                if (namelabel!=null && namelabel.getText().equals(player)){
                    if (color == 2){
                        namelabel.setTextFill(Color.web("#010101"));
                        nameBackground.setStyle("-fx-background-image:url('images/nameBackground2.png'); -fx-background-size: contain");
                    }
                    if (color == 3) {
                        //namelabel.setTextFill(Color.web("#E74C3C"));
                        nameBackground.setStyle("-fx-background-image:url('images/nameBackground3.png'); -fx-background-size: contain");
                    }
                }
        }
    }

    /**
     * hide card view
     */
    public void hideAllCards(){
        VBox cardVbox = (VBox) scene.lookup("#cardVbox");
        cardVbox.setVisible(false);
    }

    public ArrayList<Integer> getChoosenCards() {
        return choosenCards;
    }

    /**
     * hide all panels
     */
    public void hideAll(){
        VBox dataVbox = (VBox) scene.lookup("#insertdataVbox");
        dataVbox.setVisible(false);
        VBox usernameVbox = (VBox) scene.lookup("#usernameVbox");
        usernameVbox.setVisible(false);
        VBox nplayersVbox = (VBox) scene.lookup("#nplayersVbox");
        nplayersVbox.setVisible(false);
        VBox colorVbox = (VBox) scene.lookup("#colorVbox");
        colorVbox.setVisible(false);
        VBox firstplayerVbox = (VBox) scene.lookup("#firstplayerVbox");
        firstplayerVbox.setVisible(false);
        VBox waiting = (VBox) scene.lookup("#waitingVbox");
        waiting.setVisible(false);
    }

    /**
     * Handle cards views
     * @param components
     * @param indexes
     * @param cardsToChoose
     */
    public void showCards(ObservableList components,ArrayList<Integer> indexes, int cardsToChoose){
        ArrayList<StackPane> cards = getAllCards(indexes,cardsToChoose);
        ArrayList<HBox> rows = new ArrayList<HBox>();
        int n = cards.size();
        for (int i=0;i<n/5;i++) {
            HBox hBox = new HBox();
            ObservableList hcomponents = hBox.getChildren();
            for (int j=0;j<5;j++) {
                hcomponents.addAll(cards.get(0));
                cards.remove(0);
            }
            hBox.setSpacing(20);
            hBox.setAlignment(Pos.CENTER);
            rows.add(hBox);
        }

        if (cards.size()>0){
            HBox hBox = new HBox();
            ObservableList hcomponents = hBox.getChildren();
            while (cards.size()>0) {
                hcomponents.addAll(cards.get(0));
                cards.remove(0);
            }
            hBox.setSpacing(20);
            hBox.setAlignment(Pos.CENTER);
            rows.add(hBox);
        }


        VBox vBox = new VBox();
        ObservableList vcomponents = vBox.getChildren();
        Label nCardToChooseLabel = new Label();
        nCardToChooseLabel.setStyle("-fx-font-family: 'LillyBelle';-fx-font-size: 24;");

        vcomponents.add(nCardToChooseLabel);
        vcomponents.addAll(rows);
        vBox.setSpacing(10);
        vBox.setAlignment(Pos.CENTER);
        vBox.setId("cardVbox");

        Platform.runLater(new Runnable() {
            @Override
            public void run() {
                nCardToChooseLabel.setText("Choose " + cardsToChoose + " card");
                if (rows.size()==1) {
                    nCardToChooseLabel.setTextFill(Color.web("010101"));
                }

                components.add(vBox);
            }
        });


    }

    /**
     * Return a custom RotateTransition
     * @param card
     * @param start
     * @param end
     * @return
     */
    private RotateTransition createRotator(Node card, int start, int end) {
        RotateTransition rotator = new RotateTransition(Duration.millis(300), card);
        rotator.setAxis(Rotate.Y_AXIS);
        rotator.setFromAngle(start);
        rotator.setToAngle(end);
        rotator.setInterpolator(Interpolator.LINEAR);
        rotator.setCycleCount(1);
        return rotator;
    }

    /**
     * First phase card rotation
     * @param card
     * @param id
     */
    public void rotateCard(StackPane card, int id) {
        RotateTransition rt = createRotator(card,0,90);
        rt.setOnFinished(e -> showCardDescription(card,id));
        rt.play();
    }

    /**
     * Second phase card rotation
     * @param card
     * @param id
     */
    public void showCardDescription(StackPane card, int id)  {
        RotateTransition rt = createRotator(card,90,180);
        Label desc = (Label) card.lookup("#d"+id);
        desc.setVisible(true);
        Hyperlink hyperlink = (Hyperlink) card.lookup("#cl"+id);
        hyperlink.setVisible(false);
        Button button = (Button) card.lookup("#ib"+id);
        button.setScaleX(-1);
        card.setStyle("-fx-background-image: url('images/godCards/backCard.png'); -fx-background-size: contain;");
        rt.play();
    }

    /**
     * First phase card cunter rotation
     * @param card
     * @param id
     */
    public void cunterRotateCard(StackPane card, int id,String style) {
        RotateTransition rt = createRotator(card,180,270);
        rt.setOnFinished(e -> hideCardDescription(card,id,style));
        rt.play();
    }

    /**
     * Second phase card cunter rotation
     * @param card
     * @param id
     */
    public void hideCardDescription(StackPane card, int id,String style)  {
        RotateTransition rt = createRotator(card,270,360);
        Label desc = (Label) card.lookup("#d"+id);
        desc.setVisible(false);
        Hyperlink hyperlink = (Hyperlink) card.lookup("#cl"+id);
        hyperlink.setVisible(true);
        Button button = (Button) card.lookup("#ib"+id);
        button.setScaleX(1);
        card.setStyle(style);
        rt.play();
    }

    /**
     * Provide graphic element for each specified card
     * @param indexes
     * @param cardToChoose
     * @return cards
     */
    public ArrayList<StackPane> getAllCards(ArrayList<Integer> indexes, int cardToChoose){

        ArrayList<UICard> requestedCards = new ArrayList<UICard>();
        for (int i : indexes){
            for (int j=0;j<this.cards.size();j++){
                if (this.cards.get(j).getId()==i)requestedCards.add(this.cards.get(j));
            }
        }


        ArrayList<StackPane> cards = new ArrayList<StackPane>();
        for (int i=0;i<requestedCards.size();i++){
            try {
                FXMLLoader cardLoader = new FXMLLoader();
                cardLoader.setLocation(getClass().getResource("/card.fxml"));
                StackPane card = ((StackPane) cardLoader.load());
                card.setStyle("-fx-background-image: url('images/godCards/"+requestedCards.get(i).getImage()+"'); -fx-background-size: contain; -fx-background-repeat: no-repeat;");
                Label label = (Label) card.lookup("#description");

                label.setText(requestedCards.get(i).getDescription());
                if (requestedCards.get(i).getDescription().length()>145)label.setStyle("-fx-font-size: 10");
                label.setId("d"+requestedCards.get(i).getId());
                Hyperlink l = (Hyperlink)card.lookup("#cardLink");
                if (cardToChoose>0) l.setOnAction(new CardButtonListener(this,lock,cardToChoose,card,requestedCards.get(i).getId()));
                l.setId("cl"+requestedCards.get(i).getId());
                Button b = (Button) card.lookup("#infoButton");
                b.setOnAction(new InfoButtonListener(this,lock,card,requestedCards.get(i).getId()));
                b.setId("ib"+requestedCards.get(i).getId());
                cards.add(card);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return cards;
    }

    /**
     * Show a worker in map
     * @param x
     * @param y
     * @param z
     * @param color
     */
    public void showWorker(int x, int y, int z, int color){
        Image image = new Image(getClass().getResourceAsStream("/images/w"+x+color+".png"));
        map[x][y][4].setImage(image);
        StackPane.setMargin(map[x][y][4],getInset(x, z));
        map[x][y][4].setVisible(true);
    }


    /**
     * Show a worker in map with current user color
     * @param x
     * @param y
     * @param z
     */
    public void showWorker(int x, int y, int z){
        Image image = new Image(getClass().getResourceAsStream("/images/w"+x+color+".png"));
        map[x][y][4].setImage(image);
        StackPane.setMargin(map[x][y][4],getInset(x, z));
        map[x][y][4].setVisible(true);
    }

    /**
     *  Handle workers placing
     * @param usernames
     * @param cardIndexes
     * @return
     * @throws InterruptedException
     */
    public ArrayList<Point> placeWorkers(ArrayList<String> usernames, ArrayList<Integer> cardIndexes) throws InterruptedException {
        hideAll();
        isWaiting=false;
        VBox mapVbox = (VBox) scene.lookup("#mapVbox");
        mapVbox.setVisible(true);

        showMapHud(usernames,cardIndexes);
        setMessageOnMap("Place your workers!");

        points = new ArrayList<>();

        for (int i=0;i<5;i++) {
            for (int j = 0; j < 5; j++) {
                mapLinks[i][j].setOnAction(new PlaceWorkerButtonListener(lock,this,i,j));
            }
        }

        waitForAnswer();
        return points;
    }

    /**
     * Return true if the spot (x,y) has no worker or dome on it
     * @param x
     * @param y
     * @return
     */
    public boolean isFree(int x,int y){
        return !map[x][y][3].isVisible() && !map[x][y][4].isVisible();
    }

    public boolean thereIsAWorker(int x,int y){
        return map[x][y][4].isVisible();
    }

    public void disableMapLink(int x,int y){
        mapLinks[x][y].setDisable(true);
    }

    public void disableAllMapLinks() {
        for (int i = 0; i<mapLinks.length;i++){
            for (int j = 0; j<mapLinks[i].length;j++) {
                mapLinks[i][j].setDisable(true);
            }
        }

    }

    public ArrayList<Point> getPoints(){
        return this.points;
    }

    public void showDome(int x, int y, int z){
        //Image image = new Image(getClass().getResourceAsStream("images/004.png"));
        //map[x][y][3].setImage(image);
        StackPane.setMargin(map[x][y][3],getInset(x, z));
        map[x][y][3].setVisible(true);
    }

    /**
     * Display all passive HUD elements
     * @param usernames
     * @param cardIndex
     */
    public void showMapHud(ArrayList<String> usernames,ArrayList<Integer> cardIndex){
        if (hudloaded)return;
        hudloaded=true;
        StackPane stackPane = (StackPane) scene.lookup("#stackMap");
        ArrayList<StackPane> cards = getAllCards(cardIndex,0);
        ArrayList<StackPane> names = new ArrayList<>();
        for (int i=0;i<usernames.size();i++) {
            StackPane name = new StackPane();
            name.setPrefSize(130, 50);
            name.setMaxSize(130, 50);
            name.setStyle("-fx-background-image:url('images/nameBackground.png'); -fx-background-size: contain");
            name.setId("nameBackground"+i);
            names.add(name);
            Label nameLabel = new Label();
            nameLabel.setText(usernames.get(i));
            nameLabel.setId("namelabel"+i);
            nameLabel.setStyle("-fx-font-family: 'LillyBelle';-fx-font-size: 12;");
            nameLabel.setTextFill(Color.web("#eeeeee"));
            StackPane.setMargin(nameLabel,new Insets(0,0,8,0));
            name.getChildren().add(nameLabel);
        }
        Platform.runLater(new Runnable() {
            @Override
            public void run() {
                for (int i=0;i<cards.size();i++) {
                    stackPane.getChildren().add(cards.get(i));
                    stackPane.getChildren().add(names.get(i));
                }
            }
        });


        boolean secondPlayer = true;

        for (int i=0;i<cards.size();i++) {
            if (usernames.get(i).equals(username)){
                StackPane.setMargin(cards.get(i),new Insets(0,0,120,50));
                StackPane.setAlignment(cards.get(i),Pos.BOTTOM_LEFT);
                StackPane.setMargin(names.get(i),new Insets(0,0,60,40));
                StackPane.setAlignment(names.get(i),Pos.BOTTOM_LEFT);
            }else{
                if (secondPlayer){
                    StackPane.setMargin(cards.get(i),new Insets(80,0,0,50));
                    StackPane.setAlignment(cards.get(i),Pos.TOP_LEFT);
                    StackPane.setMargin(names.get(i),new Insets(280,0,0,40));
                    StackPane.setAlignment(names.get(i),Pos.TOP_LEFT);
                    secondPlayer=false;
                }else{
                    StackPane.setMargin(cards.get(i),new Insets(80,50,0,0));
                    StackPane.setAlignment(cards.get(i),Pos.TOP_RIGHT);
                    StackPane.setMargin(names.get(i),new Insets(280,40,0,0));
                    StackPane.setAlignment(names.get(i),Pos.TOP_RIGHT);
                }

            }
        }

    }

    /**
     * Load All Active HUD elements
     */
    private void loadMapHudActions(){
        StackPane stackPane = (StackPane) scene.lookup("#stackMap");

        FXMLLoader moveBuild = new FXMLLoader();
        moveBuild.setLocation(getClass().getResource("/moveBuild.fxml"));

        HBox hBox = new HBox();
        try {
            hBox = (HBox) moveBuild.load();
        } catch (IOException e) {
            e.printStackTrace();
        }
        hBox.setAlignment(Pos.BOTTOM_CENTER);

        Hyperlink moveButton = (Hyperlink) hBox.lookup("#moveButton");
        moveButton.setOnAction(new MoveButtonListener(this,lock));
        Hyperlink buildButton = (Hyperlink) hBox.lookup("#buildButton");
        buildButton.setOnAction(new BuildButtonListener(this,lock,0));

        StackPane.setMargin(hBox,new Insets(0,0,110,0));
        StackPane.setAlignment(hBox,Pos.BOTTOM_CENTER);



        FXMLLoader endTurn = new FXMLLoader();
        endTurn.setLocation(getClass().getResource("/endTurn.fxml"));

        StackPane endTurnStackPane = new StackPane();
        try {
            endTurnStackPane = (StackPane) endTurn.load();
        } catch (IOException e) {
            e.printStackTrace();
        }
        endTurnStackPane.setAlignment(Pos.BOTTOM_CENTER);

        StackPane.setMargin(endTurnStackPane,new Insets(0,40,80,0));
        StackPane.setAlignment(endTurnStackPane,Pos.BOTTOM_RIGHT);

        Hyperlink endlink = (Hyperlink) endTurnStackPane.lookup("#endButton");
        endlink.setOnAction(new EndTurnButtonListener(this,lock));


        FXMLLoader undo = new FXMLLoader();
        undo.setLocation(getClass().getResource("/undo.fxml"));

        StackPane undoStackPane = new StackPane();
        try {
            undoStackPane = (StackPane) undo.load();
        } catch (IOException e) {
            e.printStackTrace();
        }
        undoStackPane.setAlignment(Pos.BOTTOM_CENTER);

        StackPane.setMargin(undoStackPane,new Insets(0,0,60,0));
        StackPane.setAlignment(undoStackPane,Pos.BOTTOM_CENTER);

        Hyperlink undolink = (Hyperlink) undoStackPane.lookup("#undoButton");
        undolink.setOnAction(new UndoButtonListener(this,lock));

        FXMLLoader selectBlock = new FXMLLoader();
        selectBlock.setLocation(getClass().getResource("/selectBlock.fxml"));

        VBox selectBlockVox = new VBox();
        try {
            selectBlockVox = (VBox) selectBlock.load();
        } catch (IOException e) {
            e.printStackTrace();
        }

        StackPane.setMargin(selectBlockVox,new Insets(0,55,190,0));
        StackPane.setAlignment(selectBlockVox,Pos.BOTTOM_RIGHT);

        Hyperlink l1 = (Hyperlink) selectBlockVox.lookup("#linkBlock1");
        l1.setOnAction(new BuildButtonListener(this,lock,1));
        Hyperlink l2 = (Hyperlink) selectBlockVox.lookup("#linkBlock2");
        l2.setOnAction(new BuildButtonListener(this,lock,2));
        Hyperlink l3 = (Hyperlink) selectBlockVox.lookup("#linkBlock3");
        l3.setOnAction(new BuildButtonListener(this,lock,3));
        Hyperlink l4 = (Hyperlink) selectBlockVox.lookup("#linkBlock4");
        l4.setOnAction(new BuildButtonListener(this,lock,4));


        HBox finalHBox = hBox;
        StackPane finalEndTurnStackPane = endTurnStackPane;
        StackPane finalUndoStackPane = undoStackPane;
        VBox finalSelectBlockVox = selectBlockVox;

        Platform.runLater(new Runnable() {
            @Override
            public void run() {
                stackPane.getChildren().add(finalHBox);
                stackPane.getChildren().add(finalEndTurnStackPane);
                stackPane.getChildren().add(finalUndoStackPane);
                stackPane.getChildren().add(finalSelectBlockVox);
            }
        });
    }

    /**
     * Load info message graphic on Map
     */
    private void loadMessageOnMap(){
        StackPane stackPane = (StackPane) scene.lookup("#stackMap");

        FXMLLoader notifyLoader = new FXMLLoader();
        notifyLoader.setLocation(getClass().getResource("/notify.fxml"));

        StackPane notifyStackPane = new StackPane();
        try {
            notifyStackPane  =(StackPane) notifyLoader.load();
        } catch (IOException e) {
            e.printStackTrace();
        }

        StackPane.setMargin(notifyStackPane,new Insets(45,0,0,0));
        StackPane.setAlignment(notifyStackPane,Pos.TOP_CENTER);

        StackPane finalNotifyStackPane = notifyStackPane;
        Platform.runLater(new Runnable() {
            @Override
            public void run() {
                stackPane.getChildren().addAll(finalNotifyStackPane);
            }
        });

    }

    /**
     * Show a message into map view
     * @param message
     */
    public void setMessageOnMap(String message){
        StackPane stackPane = (StackPane) scene.lookup("#notifyStackPane");
        Label notifyLabel = (Label) scene.lookup("#notifyLabel");

        Platform.runLater(new Runnable() {
            @Override
            public void run() {
                stackPane.setVisible(true);
                notifyLabel.setText(message);
            }
        });
    }

    public void showMapHudActions(){
        HBox movebuildHBox = (HBox) scene.lookup("#movebuildHBox");
        StackPane endturnStackPane = (StackPane) scene.lookup("#endturnStackPane");
        StackPane undoStackPane = (StackPane) scene.lookup("#undoStackPane");

        Platform.runLater(new Runnable() {
            @Override
            public void run() {
                movebuildHBox.setVisible(true);
                endturnStackPane.setVisible(true);
                undoStackPane.setVisible(true);
            }
        });
    }

    public UIAction askAction() throws InterruptedException {
        if (!playMode){
            removeCardView();
            playMode=true;
        }

        currentAction = new UIAction();
        showMapHudActions();
        selectedBlock(0);

        moveButtonPressed(true);


        for (int i=0;i<5;i++) {
            for (int j = 0; j < 5; j++) {
                mapLinks[i][j].setOnAction(new MapActionButtonListener(this,lock,i,j));
                mapLinks[i][j].setOnAction(new MapActionButtonListener(this,lock,i,j));
                mapLinks[i][j].setDisable(false);
            }
        }



        waitForAnswer();
        return currentAction;
    }

    private void removeCardView(){
        Platform.runLater(new Runnable() {
            @Override
            public void run() {
                VBox cardVbox = (VBox) scene.lookup("#cardVbox");
                if (cardVbox!=null) mainStackPane.getChildren().remove(cardVbox);
            }
        });
    }

    public UIAction getCurrentAction() {
        return currentAction;
    }

    public void setCurrentAction(UIAction currentAction) {
        this.currentAction = currentAction;
    }

    public void moveButtonPressed(boolean b){
        StackPane move = (StackPane) scene.lookup("#moveStackPane");
        StackPane build = (StackPane) scene.lookup("#buildStackPane");


        Platform.runLater(new Runnable() {
            @Override
            public void run() {
                if (b){
                    move.setStyle("-fx-background-image: url('images/btn_blue_pressed.png'); -fx-background-size: contain;");
                    build.setStyle("-fx-background-image: url('images/btn_blue.png'); -fx-background-size: contain;");
                    VBox selectblockVBox = (VBox) scene.lookup("#selectblockVBox");
                    selectblockVBox.setVisible(false);
                }else {
                    build.setStyle("-fx-background-image: url('images/btn_blue_pressed.png'); -fx-background-size: contain;");
                    move.setStyle("-fx-background-image: url('images/btn_blue.png'); -fx-background-size: contain;");
                    VBox selectblockVBox = (VBox) scene.lookup("#selectblockVBox");
                    selectblockVBox.setVisible(true);
                    setMessageOnMap("choose the block");
                }
            }
        });

    }

    public void selectedBlock(int type){
        Platform.runLater(new Runnable() {
            @Override
            public void run() {
                for (int i=1; i<5;i++){
                    ImageView imageView = (ImageView) scene.lookup("#imageBlock" + i);
                    imageView.setImage(new Image(getClass().getResourceAsStream("/images/bb" + i + ".png")));
                }
                if (type!=0) {
                    ImageView imageView = (ImageView) scene.lookup("#imageBlock" + type);
                    imageView.setImage(new Image(getClass().getResourceAsStream("/images/bb" + type + "_pressed.png")));
                }
            }
        });


    }



    public void hideWorker(int x,int y){
        map[x][y][4].setVisible(false);
    }

    public void hideControls(){
        HBox movebuildHBox = (HBox) scene.lookup("#movebuildHBox");
        StackPane endturnStackPane = (StackPane) scene.lookup("#endturnStackPane");
        StackPane undoStackPane = (StackPane) scene.lookup("#undoStackPane");
        VBox selectblockVBox = (VBox) scene.lookup("#selectblockVBox");


        Platform.runLater(new Runnable() {
            @Override
            public void run() {
                movebuildHBox.setVisible(false);
                endturnStackPane.setVisible(false);
                undoStackPane.setVisible(false);
                selectblockVBox.setVisible(false);
                for (int i=0;i<5;i++) {
                    for (int j = 0; j < 5; j++) {
                        mapLinks[i][j].setDisable(true);
                    }
                }
            }
        });

    }


    private Insets getInset(int y, int z){
        Insets a = null;
        switch (y){
            case 0:{
                switch (z){
                    case 0:{
                        a = new Insets(35,0,0,20);
                        break;
                    }
                    case 1:{
                        a = new Insets(20,5,0,0);
                        break;
                    }
                    case 2:{
                        a = new Insets(5,14,0,0);
                        break;
                    }
                    case 3:{
                        a = new Insets(0,16,0,0);
                        break;
                    }
                }
                break;
            }
            case 1:{
                switch (z){
                    case 0:{
                        a = new Insets(35,0,0,15);
                        break;
                    }
                    case 1:{
                        a = new Insets(20,0,0,10);
                        break;
                    }
                    case 2:{
                        a = new Insets(5,0,0,0);
                        break;
                    }
                    case 3:{
                        a = new Insets(0,2,0,0);
                        break;
                    }
                }
                break;
            }
            case 2:{
                switch (z){
                    case 0:{
                        a = new Insets(35,0,0,10);
                        break;
                    }
                    case 1:{
                        a = new Insets(15,0,0,9);
                        break;
                    }
                    case 2:{
                        a = new Insets(5,0,0,9);
                        break;
                    }
                    case 3:{
                        a = new Insets(0,0,0,9);
                        break;
                    }
                }
                break;
            }
            case 3:{
                switch (z){
                    case 0:{
                        a = new Insets(35,0,0,5);
                        break;
                    }
                    case 1:{
                        a = new Insets(18,0,0,10);
                        break;
                    }
                    case 2:{
                        a = new Insets(5,0,0,20);
                        break;
                    }
                    case 3:{
                        a = new Insets(0,0,0,25);
                        break;
                    }
                }
                break;
            }
            case 4:{
                switch (z){
                    case 0:{
                        a = new Insets(35,0,0,0);
                        break;
                    }
                    case 1:{
                        a = new Insets(15,0,0,10);
                        break;
                    }
                    case 2:{
                        a = new Insets(5,0,0,26);
                        break;
                    }
                    case 3:{
                        a = new Insets(0,0,0,33);
                        break;
                    }
                }
                break;
            }
        }
        return a;
    }
}
