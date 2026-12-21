import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Side;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.scene.control.Label;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.scene.image.Image;
import javafx.scene.shape.*;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.util.*;

public class GameEngine extends Application {
    private final List<Apple> apples = new ArrayList<>();
    private final List<Block> blocks = new ArrayList<>();
    private final List<Spike> spikes = new ArrayList<>();
    private final List<Terrain> terrains = new ArrayList<>();
    private Player player;

    private int appleCount = 0;
    private int spikeCount = 0;
    private int score = 0;

    private int collectedApples = 0;

    private long lastSpawnTime = System.currentTimeMillis();
    private final Set<KeyCode> activeKeys = new HashSet<>();

    private boolean isJumping = false;
    private double verticalVel = 0;

    private Magnet activeMagnetOnScreen = null;
    private boolean isMagnetActive = false;
    private Circle circle = new Circle();
    private long magnetActivationTime = 0;

    private final Pane gameRoot = new Pane();
    private final StackPane mainRoot = new StackPane();
    private static final int GAME_WIDTH = 960, GAME_HEIGHT = 480;
    private static final int VIEWPORT_WIDTH = 480, VIEWPORT_HEIGHT = 480;
    private Label scoreLabel;
    private Label spikesLabel;
    private Label applesLabel;
    private Label magnetSecondLabel;


    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        // Uses a StackPane to overlay the UI components atop the game world.
        mainRoot.getChildren().add(gameRoot);
        StackPane.setAlignment(gameRoot, Pos.TOP_LEFT);
        reset();

        // Initializes the background image for the game environment.
        gameRoot.setBackground(new Background(new BackgroundImage(
                new Image(new File("assets/Background(960x480x1).png").toURI().toString()), null, null, null, null)));

        Scene scene = new Scene(mainRoot, VIEWPORT_WIDTH, VIEWPORT_HEIGHT);

        stage.getIcons().add(new Image("assets/Magnet(14x15x1).png"));

        scene.setOnKeyPressed(e -> {
            // Example for KeyPressed:
            // if (e.getCode() == KeyCode.ENTER) enterPressed = true;
            activeKeys.add(e.getCode());
        });

        scene.setOnKeyReleased(e -> {
            // Example for KeyReleased:
            // if (e.getCode() == KeyCode.ENTER) enterPressed = false;
            activeKeys.remove(e.getCode());
        });

        // Configures stage properties and displays the primary scene.
        stage.setTitle("BBM104 Assignment 3 Platform Game");
        stage.setScene(scene);
        stage.show();
        gameRoot.requestFocus();

        gameRoot.setMinSize(GAME_WIDTH, GAME_HEIGHT);
        gameRoot.setPrefSize(GAME_WIDTH, GAME_HEIGHT);
        gameRoot.setMaxSize(GAME_WIDTH, GAME_HEIGHT);
        // Initializes and starts the primary game loop.
        new GameLoop().start();

    }

    private void reset() {
        // Resets the game world state and reinitializes UI labels.
        gameRoot.getChildren().clear();
        gameRoot.setTranslateX(0);
        gameRoot.setTranslateY(0);

        if (scoreLabel == null) {
            scoreLabel = new Label("Score: 0");
            scoreLabel.setStyle("-fx-font-size: 20px; -fx-text-fill: white; -fx-font-weight: bold;");
            StackPane.setAlignment(scoreLabel, Pos.BOTTOM_LEFT);
            StackPane.setMargin(scoreLabel, new Insets(0, 0, 5, 10));
            mainRoot.getChildren().add(scoreLabel);

            spikesLabel = new Label("Spikes: 0");
            spikesLabel.setStyle("-fx-font-size: 20px; -fx-text-fill: white; -fx-font-weight: bold;");
            StackPane.setAlignment(spikesLabel, Pos.BOTTOM_RIGHT);
            StackPane.setMargin(spikesLabel, new Insets(0, 10, 5, 0));
            mainRoot.getChildren().add(spikesLabel);

            applesLabel = new Label("Apples: 0");
            applesLabel.setStyle("-fx-font-size: 20px; -fx-text-fill: white; -fx-font-weight: bold;");
            StackPane.setAlignment(applesLabel, Pos.BOTTOM_CENTER);
            StackPane.setMargin(applesLabel, new Insets(0, 0, 5, 0));
            mainRoot.getChildren().add(applesLabel);

            magnetSecondLabel = new Label("");
            magnetSecondLabel.setStyle("-fx-font-size: 20px; -fx-text-fill: yellow; -fx-font-weight: bold;");
            StackPane.setAlignment(magnetSecondLabel, Pos.TOP_CENTER);
            StackPane.setMargin(magnetSecondLabel, new Insets(15, 0, 0, 0));
            mainRoot.getChildren().add(magnetSecondLabel);
        } else {
            scoreLabel.setText("Score: 0");
            spikesLabel.setText("Spikes: 0");
            applesLabel.setText("Apples: 0");
            magnetSecondLabel.setText("");
        }

        scoreLabel.toFront();
        spikesLabel.toFront();
        applesLabel.toFront();
        magnetSecondLabel.toFront();


        apples.clear();
        blocks.clear();
        spikes.clear();
        terrains.clear();
        appleCount = 0;
        spikeCount = 0;
        score = 0;

        activeMagnetOnScreen = null;
        isMagnetActive = false;
        magnetActivationTime = 0;


        try {
            String path = "level.txt";
            File file = new File(path);
            Scanner scan = new Scanner(file);

            while (scan.hasNextLine()){
                String line = scan.nextLine();
                if(line.trim().isEmpty()) continue;
                String[] splittedLine = line.split(",");
                String type = splittedLine[0];
                double xVal = Double.parseDouble(splittedLine[1]);
                double yVal = Double.parseDouble(splittedLine[2]);
                switch (type){
                    case "Terrain" :
                        Terrain terrain = new Terrain("assets/Terrain(48x48x1).png", 48, 48);
                        terrain.setLayoutX(xVal);
                        terrain.setLayoutY(yVal);
                        terrains.add(terrain);
                        gameRoot.getChildren().add(terrain);
                        break;
                    case "Block" :
                        Block block = new Block("assets/Block(20x20x1).png", 20, 20);
                        block.setLayoutX(xVal);
                        block.setLayoutY(yVal);
                        blocks.add(block);
                        gameRoot.getChildren().add(block);
                        break;
                    case "Player" :
                        player = new Player("assets/Player(22x26x11).png", 22, 26);
                        player.setLayoutX(xVal);
                        player.setLayoutY(yVal);
                        gameRoot.getChildren().add(player);
                        break;
                }
            }
            scan.close();

        } catch (FileNotFoundException e) {
                throw new RuntimeException(e);
        }

    }

    private boolean isInvalid(GameObject obj) {

        if (obj.getLayoutY() + obj.getObjectHeight() > GAME_HEIGHT || obj.getLayoutX() + obj.getObjectWidth() > GAME_WIDTH || obj.getLayoutX() < 0 || obj.getLayoutY() < 0){return true;}

        double tolerance = 0.1;

        double objTop = obj.getLayoutY();
        double objBottom = obj.getLayoutY() + obj.getObjectHeight();
        double objLeft = obj.getLayoutX();
        double objRight = obj.getLayoutX() + obj.getObjectWidth();

        for (Terrain terrain : terrains) {
            double tTop = terrain.getLayoutY() + tolerance;
            double tBottom = terrain.getLayoutY() + terrain.getObjectHeight() - tolerance;
            double tLeft = terrain.getLayoutX() + tolerance;
            double tRight = terrain.getLayoutX() + terrain.getObjectWidth() - tolerance;

            if (objLeft < tRight && objRight > tLeft && objTop < tBottom && objBottom > tTop) {
                return true;
            }
        }
        for (Block block : blocks){
            double bTop = block.getLayoutY() + tolerance;
            double bBottom = block.getLayoutY() + block.getObjectHeight() - tolerance;
            double bLeft = block.getLayoutX() + tolerance;
            double bRight = block.getLayoutX() + block.getObjectWidth() - tolerance;


            if (objLeft < bRight && objRight > bLeft && objTop < bBottom && objBottom > bTop){
                return true;
            }
        }


        return false;
    }

    private void spawn() {

        List<GameObject> spikePlatforms = new ArrayList<>();
        spikePlatforms.addAll(terrains);
        spikePlatforms.addAll(blocks);
        Spike spike = new Spike("assets/Spike(14x7x1).png", 14, 7);
        do {
            int platformIndex = new Random().nextInt(spikePlatforms.size());
            GameObject platform = spikePlatforms.get(platformIndex);
            int maxRandomRange = (int) (platform.getObjectWidth() - spike.getObjectWidth());
            double xBound = platform.getLayoutX() + new Random().nextInt(maxRandomRange);
            spike.setLayoutX(xBound);
            spike.setLayoutY(spikePlatforms.get(platformIndex).getLayoutY() - spike.getObjectHeight());
        } while (isInvalid(spike));
        spikes.add(spike);
        gameRoot.getChildren().add(spike);
        spikeCount++;

        spikesLabel.setText("Spikes: " + spikeCount);

        for (int i = 0; i < 2; i++) {
            Apple apple = new Apple("assets/Apple(16x18x17).png", 16, 18);
            do {
                int x = new Random().nextInt(GAME_WIDTH);
                int y = new Random().nextInt(GAME_HEIGHT);
                apple.setLayoutX(x);
                apple.setLayoutY(y);
            } while (isInvalid(apple));
            apples.add(apple);
            gameRoot.getChildren().add(apple);
            appleCount++;
        }

        applesLabel.setText("Apples: " + appleCount);

        // Spawns a magnet on a screen (if there is not) with the probability of 45%
        if (activeMagnetOnScreen == null && !isMagnetActive){
            if (new Random().nextInt(100) < 45){
                Magnet magnet = new Magnet("assets/Magnet(14x15x1).png", 14, 15);
                do {
                    int x = new Random().nextInt(GAME_WIDTH);
                    int y = new Random().nextInt(GAME_HEIGHT);
                    magnet.setLayoutX(x);
                    magnet.setLayoutY(y);
                } while (isInvalid(magnet));
                gameRoot.getChildren().add(magnet);
                activeMagnetOnScreen = magnet;
            }
        }

        lastSpawnTime = System.currentTimeMillis();
    }

    // --------------------------------------------------------------------
    // This update method is called automatically in every animation frame.
    // --------------------------------------------------------------------
    private void update() {

        // Updates the state of all active game entities.
        for (Node node : gameRoot.getChildren()) {
            if (node instanceof GameObject) {
                ((GameObject) node).update();
            }
        }


        double oldLocationY = player.getLayoutY();

        if ((activeKeys.contains(KeyCode.W) || activeKeys.contains(KeyCode.UP)) && !isJumping && verticalVel == 0){
            verticalVel = -3.5;
            isJumping = true;
        }
        verticalVel += 0.1;
        player.setLayoutY(player.getLayoutY() + verticalVel);
        if (isInvalid(player)){
            player.setLayoutY(oldLocationY);

            if (verticalVel > 0) {
                isJumping = false;
            }

            verticalVel = 0;
        }

        double oldLocationX = player.getLayoutX();

        if (activeKeys.contains(KeyCode.A) || activeKeys.contains(KeyCode.LEFT)){
            player.setLayoutX(player.getLayoutX() - 1);
            player.setScaleX(-1);
        }
        if (activeKeys.contains(KeyCode.D) || activeKeys.contains(KeyCode.RIGHT)){
            player.setLayoutX(player.getLayoutX() + 1);
            player.setScaleX(1);
        }

        if (isInvalid(player)){
            player.setLayoutX(oldLocationX);
        }


        // Check for Spike Collisions (Game Over)
        for (Spike spike : spikes){
            if (spike.getBoundsInParent().intersects(player.getBoundsInParent())){
                reset();
                return;
            }
        }


        Iterator<Apple> appleIterator = apples.iterator();
        while (appleIterator.hasNext()) {
            Apple apple = appleIterator.next();

            if (apple.getBoundsInParent().intersects(player.getBoundsInParent())) {
                gameRoot.getChildren().remove(apple);
                appleIterator.remove();

                appleCount--;
                applesLabel.setText("Apples: " + appleCount);
                collectedApples++;

                if (collectedApples % 2 == 0) {
                    score++;
                    scoreLabel.setText("Score: " + score);

                    if (!spikes.isEmpty()) {
                        int randomIndex = new Random().nextInt(spikes.size());
                        Spike spikeToRemove = spikes.get(randomIndex);

                        gameRoot.getChildren().remove(spikeToRemove);
                        spikes.remove(randomIndex);

                        spikeCount--;
                        spikesLabel.setText("Spikes: " + spikeCount);
                    }
                }
            }
        }

        // Handle Magnet Picking
        if (activeMagnetOnScreen != null && activeMagnetOnScreen.getBoundsInParent().intersects(player.getBoundsInParent())){
            gameRoot.getChildren().remove(activeMagnetOnScreen);
            activeMagnetOnScreen = null;
            isMagnetActive = true;
            magnetActivationTime = System.currentTimeMillis();

            circle.setRadius(100.0f);
            circle.setFill(Color.BLUE);
            circle.setOpacity(0.2);

            if (!gameRoot.getChildren().contains(circle)) {
                gameRoot.getChildren().add(circle);
            }


        }

        if (System.currentTimeMillis() - lastSpawnTime >= 3000){
            spawn();
        }

        // Camera follow player
        if (player.getLayoutX() + (player.getObjectWidth() / 2) >= 240 && player.getLayoutX() + (player.getObjectWidth() / 2) <= 720){
            double translateX = 240 - (player.getLayoutX() + (player.getObjectWidth() / 2));
            gameRoot.setTranslateX(translateX);
        }


        // Spike Destroyer Skill
        double playerCenterX = player.getLayoutX() + player.getObjectWidth() / 2;
        double playerCenterY = player.getLayoutY() + player.getObjectHeight() / 2;
        if (activeKeys.contains(KeyCode.SPACE) && score >= 5){
            Spike closestSpike = null;

            for (Spike spike : spikes){
                double spikeCenterX = spike.getLayoutX() + spike.getObjectWidth() / 2;
                double spikeCenterY = spike.getLayoutY() + spike.getObjectHeight() / 2;
                double spikeDistanceSqr = Math.pow(playerCenterX - spikeCenterX, 2) + Math.pow(playerCenterY - spikeCenterY, 2);
                if (closestSpike == null){
                    closestSpike = spike;
                } else {
                    double closestSpikeX = closestSpike.getLayoutX() + closestSpike.getObjectWidth() / 2;
                    double closestSpikeY = closestSpike.getLayoutY() + closestSpike.getObjectHeight() / 2;

                    double closestDistanceSqr = Math.pow(playerCenterX - closestSpikeX, 2) + Math.pow(playerCenterY - closestSpikeY, 2);

                    if (spikeDistanceSqr < closestDistanceSqr){
                        closestSpike = spike;
                    }
                }
            }
            if (closestSpike != null){
                spikes.remove(closestSpike);
                gameRoot.getChildren().remove(closestSpike);
                score -= 5;
                scoreLabel.setText("Score: " + score);
                activeKeys.remove(KeyCode.SPACE);
            }
        }

        // Check the magnet is still active and it is collecting apples.
        if (isMagnetActive){
            if (System.currentTimeMillis() - magnetActivationTime >= 10000){
                isMagnetActive = false;
                magnetSecondLabel.setText("");
                gameRoot.getChildren().remove(circle);
            }
            else {
                circle.setCenterX(playerCenterX);
                circle.setCenterY(playerCenterY);
                long passedTime = System.currentTimeMillis() - magnetActivationTime;
                long remainingTimeMillis = 10000 - passedTime;
                int remainingSeconds = (int) Math.ceil((double) remainingTimeMillis / 1000);
                magnetSecondLabel.setText("Magnet: " + remainingSeconds + "s");

                Iterator<Apple> closeApplesIterator = apples.iterator();
                while (closeApplesIterator.hasNext()) {
                    Apple apple = closeApplesIterator.next();
                    double appleX = apple.getLayoutX() + 8;
                    double appleY = apple.getLayoutY() + 9;
                    double distance = Math.sqrt(Math.pow(playerCenterX - appleX, 2) + Math.pow(playerCenterY - appleY, 2));
                    if (distance <= 100) {
                        gameRoot.getChildren().remove(apple);
                        closeApplesIterator.remove();

                        appleCount--;
                        applesLabel.setText("Apples: " + appleCount);
                        collectedApples++;

                        if (collectedApples % 2 == 0) {
                            score++;
                            scoreLabel.setText("Score: " + score);

                            if (!spikes.isEmpty()) {
                                int randomIndex = new Random().nextInt(spikes.size());
                                Spike spikeToRemove = spikes.get(randomIndex);

                                gameRoot.getChildren().remove(spikeToRemove);
                                spikes.remove(randomIndex);

                                spikeCount--;
                                spikesLabel.setText("Spikes: " + spikeCount);
                            }
                        }
                    }
                }
            }
        }

    }

    private class GameLoop extends AnimationTimer {
        @Override
        public void handle(long now) {
            update();
        }
    }
}
