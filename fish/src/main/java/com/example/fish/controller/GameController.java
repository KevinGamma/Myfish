package com.example.fish.controller;

import com.example.fish.model.*;
import com.example.fish.util.FishFactory;
import com.example.fish.util.FishResourceManager;
import com.example.fish.util.SoundManager;
import javafx.animation.*;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.stage.Stage;
import javafx.scene.input.MouseEvent;
import javafx.util.Duration;
import javafx.application.Platform;
import java.io.InputStream;
import javafx.scene.control.ProgressBar;
import javafx.geometry.Pos;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.scene.shape.*;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class GameController {
    private static final int MIN_SCHOOL_SIZE = 3;
    private static final int MAX_SCHOOL_SIZE = 5;
    private static final double POSITION_OFFSET = 50.0;
    private static final double SPEED_VARIATION = 0.3;
    private List<Fish> fishList = new ArrayList<>();
    private List<Bullet> bullets = new ArrayList<>();
    private List<FishingNet> fishingNets = new ArrayList<>();
    private List<Coin> coinObjects = new ArrayList<>();
    private Image bulletImage;
    private Image netImage;
    private long lastFishTime = 0;
    private long fishSpawnInterval = 1_000_000_000L;
    private int score = 0;
    private AnimationTimer gameLoop;
    private int coins = 0;
    private static final int MAX_CANNON_LEVEL = 7;
    private int cannonLevel = 1;
    private int upgradeCost = 100;
    private long lastShotTime = 0;
    private long shotCooldown = 500_000_000L;
    private double energy = 300;
    private double maxEnergy = 300;
    private ProgressBar energyBar;
    private ImageView energyBarImage;
    private Label energyLabel;
    private Random random = new Random();
    private boolean gameEnded = false;

    private boolean isMousePressed = false;
    private double currentMouseX = 0;
    private double currentMouseY = 0;
    private long continuousFireCooldown = 200_000_000L;

    private static final double[] ENERGY_COST_BY_LEVEL = {
            3.0, 4.0, 5.0, 6.0, 7.0, 8.0, 10.0
    };


    @FXML
    private Pane gamePane;

    @FXML
    private Label scoreLabel;

    @FXML
    private ImageView playerNet;

    @FXML
    private Button GametoMainButton;

    @FXML
    private Label coinLabel;

    @FXML
    private ImageView cannonImageView;

    @FXML
    private Button upgradeButton;

    @FXML
    private Button restoreEnergyButton;

    @FXML
    protected void onGametoMainButtonClick(ActionEvent event) throws IOException {
        backgroundController.getInstance().stopEffect();
        Stage stage = (Stage) GametoMainButton.getScene().getWindow();
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/com/example/fish/views/hello-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load());
        HelloController controller = fxmlLoader.getController();
        controller.initMainBackground();
        stage.setScene(scene);
    }

    @FXML
    public void initGameBackground() {
        backgroundController.getInstance().loadGameBackground(getClass().getResource("/com/example/fish/images/game-background-1.jpg").toExternalForm());
        backgroundController.getInstance().applyWaterEffect(gamePane);
    }

    @FXML
    private void initialize() {
        initGameBackground();
        SoundManager.getInstance().preloadSounds();
        FishResourceManager.getInstance().preloadAllResources();
        FishResourceManager.getInstance().printLoadedResources();

        playerNet.setFitWidth(100);
        playerNet.setFitHeight(100);
        playerNet.setVisible(false);

        initCannon();

        try {
            bulletImage = new Image(getClass().getResourceAsStream("/com/example/fish/images/bullet/bullet1.png"));
            netImage = new Image(getClass().getResourceAsStream("/com/example/fish/images/web/web1.png"));
        } catch (Exception e) {
            e.printStackTrace();
        }

        rebuildUpgradeButton();

        try {
            Image backImage = new Image(getClass().getResourceAsStream("/com/example/fish/images/backtoMain.png"));
            ImageView backImageView = new ImageView(backImage);
            backImageView.setFitWidth(30);
            backImageView.setFitHeight(30);
            GametoMainButton.setGraphic(backImageView);
        } catch (Exception e) {
            GametoMainButton.setText("返回");
        }

        GametoMainButton.setOnAction(event -> {
            try {
                onGametoMainButtonClick(event);
            } catch (IOException e) {
                e.printStackTrace();
            }
        });

        initEnergySystem();
        initRestoreEnergyButton();
        initScoreAndCoinDisplay();
        initMouseEvents();

        score = 0;
        coins = 0;
        updateScore();
        updateCoinLabel();

        fishList = new ArrayList<>();
        bullets = new ArrayList<>();
        fishingNets = new ArrayList<>();
        coinObjects = new ArrayList<>();

        cannonLevel = 1;
        upgradeCost = 100;
        energy = maxEnergy;
        gameEnded = false;

        bringUIElementsToFront();
        startGameLoop();
    }

    private void bringUIElementsToFront() {
        // Bring all UI elements to the top layer so they are not covered by fish
        if (scoreLabel != null) scoreLabel.toFront();
        if (coinLabel != null) coinLabel.toFront();
        if (GametoMainButton != null) GametoMainButton.toFront();
        if (upgradeButton != null) upgradeButton.toFront();
        if (restoreEnergyButton != null) restoreEnergyButton.toFront();
        if (cannonImageView != null) cannonImageView.toFront();
        if (energyBarImage != null) energyBarImage.toFront();
        if (energyBar != null) energyBar.toFront();
        if (energyLabel != null) energyLabel.toFront();
    }

    private void initScoreAndCoinDisplay() {
        scoreLabel.setStyle(
                "-fx-text-fill: #FFFFFF; " +
                        "-fx-font-size: 20px; " +
                        "-fx-font-weight: bold; " +
                        "-fx-font-family: 'Arial', 'Microsoft YaHei'; " +
                        "-fx-background-color: linear-gradient(to bottom, rgba(255, 215, 0, 0.95), rgba(218, 165, 32, 0.95)); " +
                        "-fx-background-radius: 12; " +
                        "-fx-padding: 10 20 10 20; " +
                        "-fx-border-color: #FFF8DC; " +
                        "-fx-border-width: 3; " +
                        "-fx-border-radius: 12; " +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.7), 8, 0.5, 2, 2);"
        );

        coinLabel.setStyle(
                "-fx-text-fill: #FFFFFF; " +
                        "-fx-font-size: 20px; " +
                        "-fx-font-weight: bold; " +
                        "-fx-font-family: 'Arial', 'Microsoft YaHei'; " +
                        "-fx-background-color: linear-gradient(to bottom, rgba(255, 165, 0, 0.95), rgba(255, 140, 0, 0.95)); " +
                        "-fx-background-radius: 12; " +
                        "-fx-padding: 10 20 10 20; " +
                        "-fx-border-color: #FFDEAD; " +
                        "-fx-border-width: 3; " +
                        "-fx-border-radius: 12; " +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.7), 8, 0.5, 2, 2);"
        );

        scoreLabel.setMinWidth(120);
        scoreLabel.setMaxWidth(Double.MAX_VALUE);
        scoreLabel.setPrefWidth(Region.USE_COMPUTED_SIZE);

        coinLabel.setMinWidth(120);
        coinLabel.setMaxWidth(Double.MAX_VALUE);
        coinLabel.setPrefWidth(Region.USE_COMPUTED_SIZE);

        updateScore();
        updateCoinLabel();
    }

    private void initMouseEvents() {
        gamePane.setOnMousePressed(this::handleMousePressed);
        gamePane.setOnMouseReleased(this::handleMouseReleased);
        gamePane.setOnMouseMoved(this::handleMouseMoved);
        gamePane.setOnMouseDragged(this::handleMouseMoved);
    }

    private void handleMousePressed(MouseEvent event) {
        if (gameEnded) return;

        isMousePressed = true;
        currentMouseX = event.getX();
        currentMouseY = event.getY();
        attemptToFire();
    }

    private void handleMouseReleased(MouseEvent event) {
        isMousePressed = false;
    }

    private void handleMouseMoved(MouseEvent event) {
        if (gameEnded) return;

        currentMouseX = event.getX();
        currentMouseY = event.getY();
        updateCannonRotation(currentMouseX, currentMouseY);
    }

    private void updateCannonRotation(double mouseX, double mouseY) {
        double cannonCenterX = cannonImageView.getLayoutX() + cannonImageView.getFitWidth() / 2;
        double cannonCenterY = cannonImageView.getLayoutY() + cannonImageView.getFitHeight() / 2;
        double deltaX = mouseX - cannonCenterX;
        double deltaY = mouseY - cannonCenterY;
        double angleDeg = Math.toDegrees(Math.atan2(deltaY, deltaX));
        cannonImageView.setRotate((angleDeg + 180) - 90);
    }

    private void attemptToFire() {
        if (gameEnded) return;

        long now = System.nanoTime();
        long cooldownToUse = isMousePressed ? continuousFireCooldown : shotCooldown;
        if (now - lastShotTime < cooldownToUse) {
            return;
        }

        double energyCost = ENERGY_COST_BY_LEVEL[cannonLevel - 1];

        if (energy < energyCost) {
            gameOver("能量耗尽！");
            return;
        }

        energy -= energyCost;
        updateEnergyDisplay();

        if (energy <= 0) {
            gameOver("能量耗尽！");
            return;
        }

        double cannonCenterX = cannonImageView.getLayoutX() + cannonImageView.getFitWidth() / 2;
        double cannonCenterY = cannonImageView.getLayoutY() + cannonImageView.getFitHeight() / 2;

        fireBullet(cannonCenterX, cannonCenterY, currentMouseX, currentMouseY);
        lastShotTime = now;
    }

    private void initCannon() {
        Image cannonImage = new Image(getClass().getResourceAsStream("/com/example/fish/images/cannon/cannon-1/cannon-1-1.png"));
        cannonImageView.setImage(cannonImage);
        cannonImageView.setFitWidth(100);
        cannonImageView.setFitHeight(100);
        cannonImageView.setPreserveRatio(true);
        positionCannonAtBottom();
        gamePane.widthProperty().addListener((obs, oldVal, newVal) -> positionCannonAtBottom());
        gamePane.heightProperty().addListener((obs, oldVal, newVal) -> positionCannonAtBottom());
    }

    private void rebuildUpgradeButton() {
        if (upgradeButton != null && upgradeButton.getParent() != null) {
            ((Pane)upgradeButton.getParent()).getChildren().remove(upgradeButton);
        }

        Button newUpgradeButton = new Button("⚡ 升级炮台");
        newUpgradeButton.setLayoutX(30);
        newUpgradeButton.setLayoutY(540);
        newUpgradeButton.setPrefWidth(140);
        newUpgradeButton.setPrefHeight(45);
        newUpgradeButton.getStyleClass().add("upgrade-btn");

        // Add informative tooltip
        Tooltip tooltip = new Tooltip();
        tooltip.setStyle("-fx-font-size: 12px; -fx-background-color: rgba(0,0,0,0.9); -fx-text-fill: white; -fx-padding: 8px;");
        newUpgradeButton.setTooltip(tooltip);

        // Add hover animation
        newUpgradeButton.setOnMouseEntered(e -> {
            if (!newUpgradeButton.isDisabled()) {
                ScaleTransition st = new ScaleTransition(Duration.millis(150), newUpgradeButton);
                st.setToX(1.08);
                st.setToY(1.08);
                st.play();
            }
        });

        newUpgradeButton.setOnMouseExited(e -> {
            if (!newUpgradeButton.isDisabled()) {
                ScaleTransition st = new ScaleTransition(Duration.millis(150), newUpgradeButton);
                st.setToX(1.0);
                st.setToY(1.0);
                st.play();
            }
        });

        newUpgradeButton.setOnAction(event -> {
            System.out.println("升级按钮被点击 - 当前金币: " + coins + ", 升级费用: " + upgradeCost);
            upgradeCanon();
        });

        gamePane.getChildren().add(newUpgradeButton);
        upgradeButton = newUpgradeButton;
        updateUpgradeButton();

        // Ensure button stays on top layer
        newUpgradeButton.toFront();
    }

    private void upgradeCanon() {
        if (gameEnded) return;

        System.out.println("尝试升级 - 等级: " + cannonLevel + ", 金币: " + coins + ", 费用: " + upgradeCost);

        if (cannonLevel >= MAX_CANNON_LEVEL) {
            showMessage("已达到最高级别!");
            return;
        }

        if (coins >= upgradeCost) {
            coins -= upgradeCost;
            cannonLevel++;
            upgradeCost = 100 * cannonLevel * cannonLevel;

            // Restore energy to full on upgrade
            energy = maxEnergy;
            updateEnergyDisplay();

            System.out.println("升级成功 - 新等级: " + cannonLevel + ", 剩余金币: " + coins + ", 能量已恢复至: " + energy);

            updateCoinLabel();
            updateCannonDisplay();
            updateUpgradeButton();
            showMessage("升级成功! 当前等级: " + cannonLevel + "\n能量已恢复!");

            showUpgradeEffect();
        } else {
            showMessage("金币不足! 需要 " + upgradeCost + " 金币");
            System.out.println("金币不足 - 需要: " + upgradeCost + ", 拥有: " + coins);
        }
    }

    private void showUpgradeEffect() {
        // Cannon scale animation
        ScaleTransition scaleUp = new ScaleTransition(Duration.millis(200), cannonImageView);
        scaleUp.setToX(1.3);
        scaleUp.setToY(1.3);

        ScaleTransition scaleDown = new ScaleTransition(Duration.millis(200), cannonImageView);
        scaleDown.setToX(1.0);
        scaleDown.setToY(1.0);

        // Cannon rotation animation
        RotateTransition rotate = new RotateTransition(Duration.millis(400), cannonImageView);
        rotate.setByAngle(360);

        // Create glow effect circles around cannon
        for (int i = 0; i < 3; i++) {
            Circle glowCircle = new Circle(cannonImageView.getLayoutX() + 50,
                                          cannonImageView.getLayoutY() + 50,
                                          20 + i * 15);
            glowCircle.setFill(javafx.scene.paint.Color.TRANSPARENT);
            glowCircle.setStroke(javafx.scene.paint.Color.rgb(76, 175, 80, 0.8 - i * 0.2));
            glowCircle.setStrokeWidth(3);
            gamePane.getChildren().add(glowCircle);

            // Animate glow circles
            ScaleTransition glowScale = new ScaleTransition(Duration.millis(600), glowCircle);
            glowScale.setToX(2.5);
            glowScale.setToY(2.5);

            FadeTransition glowFade = new FadeTransition(Duration.millis(600), glowCircle);
            glowFade.setToValue(0);

            ParallelTransition glowAnimation = new ParallelTransition(glowScale, glowFade);
            glowAnimation.setDelay(Duration.millis(i * 100));
            glowAnimation.setOnFinished(e -> gamePane.getChildren().remove(glowCircle));
            glowAnimation.play();
        }

        SequentialTransition upgradeAnimation = new SequentialTransition(scaleUp, scaleDown);
        ParallelTransition fullAnimation = new ParallelTransition(upgradeAnimation, rotate);
        fullAnimation.play();

        // Button bounce effect
        if (upgradeButton != null) {
            TranslateTransition bounce = new TranslateTransition(Duration.millis(100), upgradeButton);
            bounce.setByY(-10);
            bounce.setAutoReverse(true);
            bounce.setCycleCount(2);
            bounce.play();
        }
    }

    private void updateCannonDisplay() {
        String cannonPath = "/com/example/fish/images/cannon/cannon-" + cannonLevel + "/cannon" + cannonLevel + "-1.png";
        try {
            Image cannonImage = new Image(getClass().getResourceAsStream(cannonPath));
            cannonImageView.setImage(cannonImage);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void updateUpgradeButton() {
        if (upgradeButton == null) return;

        System.out.println("更新升级按钮状态 - 等级: " + cannonLevel + ", 金币: " + coins + ", 费用: " + upgradeCost);

        // Clear all style classes first
        upgradeButton.getStyleClass().removeAll("upgrade-btn", "upgrade-btn-disabled", "upgrade-btn-max-level");

        if (cannonLevel >= MAX_CANNON_LEVEL) {
            upgradeButton.setText("⭐ 最高级");
            upgradeButton.setDisable(true);
            upgradeButton.getStyleClass().add("upgrade-btn-max-level");
            if (upgradeButton.getTooltip() != null) {
                upgradeButton.getTooltip().setText("恭喜！您已达到最高炮台等级！");
            }
            // Stop any animation
            upgradeButton.getTransforms().clear();
        } else {
            upgradeButton.setText(String.format("⚡ 升级 (%d💰)", upgradeCost));
            boolean canAfford = coins >= upgradeCost;
            upgradeButton.setDisable(!canAfford);

            // Update tooltip with detailed info
            if (upgradeButton.getTooltip() != null) {
                String tooltipText;
                if (canAfford) {
                    tooltipText = String.format(
                        "升级到等级 %d\n" +
                        "费用: %d 金币\n" +
                        "当前金币: %d\n" +
                        "✓ 提升捕鱼能力\n" +
                        "✓ 恢复满能量",
                        cannonLevel + 1, upgradeCost, coins
                    );
                } else {
                    int needed = upgradeCost - coins;
                    tooltipText = String.format(
                        "升级到等级 %d\n" +
                        "费用: %d 金币\n" +
                        "当前金币: %d\n" +
                        "还需: %d 金币",
                        cannonLevel + 1, upgradeCost, coins, needed
                    );
                }
                upgradeButton.getTooltip().setText(tooltipText);
            }

            if (canAfford) {
                upgradeButton.getStyleClass().add("upgrade-btn");
                // Add pulsing glow animation to attract attention
                addPulsingAnimation(upgradeButton);
                System.out.println("按钮状态: 可升级 (绿色发光)");
            } else {
                upgradeButton.getStyleClass().add("upgrade-btn-disabled");
                // Stop animation if not affordable
                upgradeButton.getTransforms().clear();
                System.out.println("按钮状态: 金币不足 (灰色)");
            }
        }
    }

    private void addPulsingAnimation(Button button) {
        // Remove any existing animation
        button.getTransforms().clear();

        // Create a subtle pulsing glow effect
        FadeTransition fadeOut = new FadeTransition(Duration.millis(800), button);
        fadeOut.setFromValue(1.0);
        fadeOut.setToValue(0.85);

        FadeTransition fadeIn = new FadeTransition(Duration.millis(800), button);
        fadeIn.setFromValue(0.85);
        fadeIn.setToValue(1.0);

        SequentialTransition pulseAnimation = new SequentialTransition(fadeOut, fadeIn);
        pulseAnimation.setCycleCount(Animation.INDEFINITE);
        pulseAnimation.play();
    }

    private void showMessage(String text) {
        Label message = new Label(text);
        message.setStyle(
                "-fx-background-color: rgba(0,0,0,0.9); " +
                        "-fx-text-fill: white; " +
                        "-fx-padding: 15px; " +
                        "-fx-background-radius: 10px; " +
                        "-fx-font-size: 18px; " +
                        "-fx-font-weight: bold; " +
                        "-fx-border-color: #FFD700; " +
                        "-fx-border-width: 2; " +
                        "-fx-border-radius: 10px; " +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.5), 10, 0, 2, 2);"
        );
        message.setLayoutX(gamePane.getWidth()/2 - 150);
        message.setLayoutY(gamePane.getHeight()/2);
        gamePane.getChildren().add(message);

        FadeTransition fadeOut = new FadeTransition(Duration.millis(2000), message);
        fadeOut.setFromValue(1.0);
        fadeOut.setToValue(0.0);
        fadeOut.setOnFinished(e -> gamePane.getChildren().remove(message));
        fadeOut.play();
    }

    private void fireBullet(double startX, double startY, double targetX, double targetY) {
        SoundManager.getInstance().playFireSound();

        String bulletPath = "/com/example/fish/images/bullet/bullet" + cannonLevel + ".png";
        try {
            Image bulletImg = new Image(getClass().getResourceAsStream(bulletPath));
            Bullet bullet = new Bullet(bulletImg, startX, startY, targetX, targetY, cannonLevel);
            bullet.addToPane(gamePane);
            bullets.add(bullet);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private FishingNet createFishingNetAndReturn(double x, double y, int power) {
        String netPath = "/com/example/fish/images/web/web" + power + ".png";
        Image netImg;
        try {
            InputStream netStream = getClass().getResourceAsStream(netPath);
            if (netStream != null) {
                netImg = new Image(netStream);
            } else {
                netImg = netImage;
            }
        } catch (Exception e) {
            netImg = netImage;
        }
        FishingNet net = new FishingNet(netImg, x, y, power);
        net.addToPane(gamePane);
        fishingNets.add(net);
        return net;
    }

    private void createFishingNet(double x, double y, int power) {
        createFishingNetAndReturn(x, y, power);
    }

    private void initEnergySystem() {
        energyBarImage = new ImageView(new Image(getClass().getResourceAsStream("/com/example/fish/images/energy-bar.png")));
        energyBarImage.setFitWidth(200);
        energyBarImage.setFitHeight(30);
        energyBarImage.setLayoutX(400);
        energyBarImage.setLayoutY(20);
        gamePane.getChildren().add(energyBarImage);

        energyBar = new ProgressBar(1.0);
        energyBar.setPrefWidth(180);
        energyBar.setPrefHeight(20);
        energyBar.setLayoutX(410);
        energyBar.setLayoutY(25);
        energyBar.setStyle("-fx-accent: #00ff00;");
        gamePane.getChildren().add(energyBar);

        energyLabel = new Label("300/300");
        energyLabel.setLayoutX(480);
        energyLabel.setLayoutY(25);
        energyLabel.setStyle(
                "-fx-text-fill: white; " +
                        "-fx-font-weight: bold; " +
                        "-fx-font-size: 14px; " +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.8), 2, 0, 1, 1);"
        );
        gamePane.getChildren().add(energyLabel);

        updateEnergyDisplay();

        // Ensure energy UI stays on top layer
        energyBarImage.toFront();
        energyBar.toFront();
        energyLabel.toFront();
    }

    private void updateEnergyDisplay() {
        energyBar.setProgress(energy / maxEnergy);
        energyLabel.setText(String.format("%.0f/%.0f", energy, maxEnergy));
        if (energy > 180) {
            energyBar.setStyle("-fx-accent: #00ff00;");
        } else if (energy > 90) {
            energyBar.setStyle("-fx-accent: #ffff00;");
        } else {
            energyBar.setStyle("-fx-accent: #ff0000;");
        }
        updateRestoreEnergyButton();
    }

    private void initRestoreEnergyButton() {
        if (restoreEnergyButton == null) return;

        // Add informative tooltip
        Tooltip tooltip = new Tooltip();
        tooltip.setStyle("-fx-font-size: 12px; -fx-background-color: rgba(0,0,0,0.9); -fx-text-fill: white; -fx-padding: 8px;");
        restoreEnergyButton.setTooltip(tooltip);

        // Add hover animation
        restoreEnergyButton.setOnMouseEntered(e -> {
            if (!restoreEnergyButton.isDisabled()) {
                ScaleTransition st = new ScaleTransition(Duration.millis(150), restoreEnergyButton);
                st.setToX(1.08);
                st.setToY(1.08);
                st.play();
            }
        });

        restoreEnergyButton.setOnMouseExited(e -> {
            if (!restoreEnergyButton.isDisabled()) {
                ScaleTransition st = new ScaleTransition(Duration.millis(150), restoreEnergyButton);
                st.setToX(1.0);
                st.setToY(1.0);
                st.play();
            }
        });

        restoreEnergyButton.setOnAction(event -> restoreEnergy());

        updateRestoreEnergyButton();

        // Ensure button stays on top layer
        restoreEnergyButton.toFront();
    }

    private int calculateRestoreEnergyCost() {
        // Base cost is 50, increases by 30 per cannon level
        return 50 + (cannonLevel - 1) * 30;
    }

    private void restoreEnergy() {
        if (gameEnded) return;

        int restoreCost = calculateRestoreEnergyCost();

        if (energy >= maxEnergy) {
            showMessage("能量已满!");
            return;
        }

        if (coins >= restoreCost) {
            coins -= restoreCost;
            double previousEnergy = energy;
            energy = maxEnergy;
            double restored = energy - previousEnergy;

            updateEnergyDisplay();
            updateCoinLabel();
            updateRestoreEnergyButton();

            showMessage(String.format("能量恢复! +%.0f 能量", restored));
            showRestoreEnergyEffect();

            System.out.println("能量恢复成功 - 花费: " + restoreCost + " 金币, 恢复: " + String.format("%.0f", restored) + " 能量, 剩余金币: " + coins);
        } else {
            showMessage("金币不足! 需要 " + restoreCost + " 金币");
            System.out.println("金币不足 - 需要: " + restoreCost + ", 拥有: " + coins);
        }
    }

    private void showRestoreEnergyEffect() {
        // Create pulsing circles around energy bar
        for (int i = 0; i < 3; i++) {
            Circle energyGlow = new Circle(energyBar.getLayoutX() + energyBar.getPrefWidth() / 2,
                                          energyBar.getLayoutY() + energyBar.getPrefHeight() / 2,
                                          15 + i * 10);
            energyGlow.setFill(javafx.scene.paint.Color.TRANSPARENT);
            energyGlow.setStroke(javafx.scene.paint.Color.rgb(33, 150, 243, 0.8 - i * 0.2));
            energyGlow.setStrokeWidth(3);
            gamePane.getChildren().add(energyGlow);

            // Animate glow circles
            ScaleTransition glowScale = new ScaleTransition(Duration.millis(600), energyGlow);
            glowScale.setToX(2.0);
            glowScale.setToY(2.0);

            FadeTransition glowFade = new FadeTransition(Duration.millis(600), energyGlow);
            glowFade.setToValue(0);

            ParallelTransition glowAnimation = new ParallelTransition(glowScale, glowFade);
            glowAnimation.setDelay(Duration.millis(i * 100));
            glowAnimation.setOnFinished(e -> gamePane.getChildren().remove(energyGlow));
            glowAnimation.play();
        }

        // Energy bar flash effect
        FadeTransition flash = new FadeTransition(Duration.millis(200), energyBar);
        flash.setFromValue(1.0);
        flash.setToValue(0.5);
        flash.setAutoReverse(true);
        flash.setCycleCount(4);
        flash.play();

        // Button bounce effect
        if (restoreEnergyButton != null) {
            TranslateTransition bounce = new TranslateTransition(Duration.millis(100), restoreEnergyButton);
            bounce.setByY(-10);
            bounce.setAutoReverse(true);
            bounce.setCycleCount(2);
            bounce.play();
        }
    }

    private void updateRestoreEnergyButton() {
        if (restoreEnergyButton == null) return;

        int restoreCost = calculateRestoreEnergyCost();

        // Clear all style classes first
        restoreEnergyButton.getStyleClass().removeAll("restore-energy-btn", "restore-energy-btn-disabled");

        boolean energyFull = energy >= maxEnergy;
        boolean canAfford = coins >= restoreCost;
        boolean canUse = !energyFull && canAfford;

        restoreEnergyButton.setDisable(!canUse);

        // Update tooltip with detailed info
        if (restoreEnergyButton.getTooltip() != null) {
            String tooltipText;
            if (energyFull) {
                tooltipText = "能量已满，无需恢复";
            } else if (canAfford) {
                tooltipText = String.format(
                    "恢复能量到满值\n" +
                    "费用: %d 金币\n" +
                    "当前金币: %d\n" +
                    "当前能量: %.0f/%.0f\n" +
                    "✓ 立即恢复满能量",
                    restoreCost, coins, energy, maxEnergy
                );
            } else {
                int needed = restoreCost - coins;
                tooltipText = String.format(
                    "恢复能量到满值\n" +
                    "费用: %d 金币\n" +
                    "当前金币: %d\n" +
                    "还需: %d 金币",
                    restoreCost, coins, needed
                );
            }
            restoreEnergyButton.getTooltip().setText(tooltipText);
        }

        if (canUse) {
            restoreEnergyButton.setText(String.format("⚡ 恢复 (%d💰)", restoreCost));
            restoreEnergyButton.getStyleClass().add("restore-energy-btn");

            // Add pulsing animation if energy is low
            if (energy < maxEnergy * 0.5) {
                addPulsingAnimation(restoreEnergyButton);
            }
        } else {
            restoreEnergyButton.setText(String.format("⚡ 恢复 (%d💰)", restoreCost));
            restoreEnergyButton.getStyleClass().add("restore-energy-btn-disabled");
            // Stop animation
            restoreEnergyButton.getTransforms().clear();
        }
    }

    private void startGameLoop() {
        gameLoop = new AnimationTimer() {
            private long lastUIUpdateTime = 0;
            private final long UI_UPDATE_INTERVAL = 500_000_000L; // 0.5 seconds

            @Override
            public void handle(long now) {
                if (gameEnded) return;

                if (isMousePressed) {
                    attemptToFire();
                }

                if (now - lastFishTime > fishSpawnInterval) {
                    spawnFish();
                    spawnFishSchool();
                    spawnFish();
                    spawnFishSchool();
                    spawnFish();
                    lastFishTime = now;
                    // Bring UI elements to front after spawning fish
                    bringUIElementsToFront();
                }

                // Periodically ensure UI elements stay on top
                if (now - lastUIUpdateTime > UI_UPDATE_INTERVAL) {
                    bringUIElementsToFront();
                    lastUIUpdateTime = now;
                }

                for (Fish fish : new ArrayList<>(fishList)) {
                    fish.move();
                    if (isFishOutofBounds(fish)) {
                        fish.removeFromPane(gamePane);
                        fishList.remove(fish);
                    }
                }

                updateBullets();
                updateFishingNets();
                gainEnergy(0.02);
            }
        };
        gameLoop.start();
    }

    private void updateBullets() {
        for (int i = bullets.size() - 1; i >= 0; i--) {
            Bullet bullet = bullets.get(i);
            bullet.move();

            if (bullet.isOutOfBounds(gamePane)) {
                bullet.removeFromPane(gamePane);
                bullets.remove(i);
                continue;
            }

            boolean bulletHit = false;
            for (int j = fishList.size() - 1; j >= 0; j--) {
                Fish fish = fishList.get(j);
                if (!fish.isCaught && isFishVisible(fish) && bullet.intersects(fish)) {
                    System.out.println("子弹击中鱼: 类型=" + fish.type + ", 位置=(" + fish.getView().getTranslateX() + "," + fish.getView().getTranslateY() + ")");

                    double netX = bullet.getView().getTranslateX() + bullet.getView().getFitWidth()/2;
                    double netY = bullet.getView().getTranslateY() + bullet.getView().getFitHeight()/2;

                    FishingNet net = createFishingNetAndReturn(netX, netY, bullet.getPower());

                    List<Fish> fishesInNet = net.getFishInRange(fishList);
                    System.out.println("渔网范围内的鱼数量: " + fishesInNet.size());

                    for (Fish netFish : fishesInNet) {
                        System.out.println("检查渔网内的鱼: 类型=" + netFish.type + ", isCaught=" + netFish.isCaught + ", isVisible=" + isFishVisible(netFish));
                        if (!netFish.isCaught && isFishVisible(netFish)) {
                            // Use probability-based capture instead of HP damage
                            boolean captured = netFish.tryCapture(cannonLevel);

                            if (captured) {
                                showDamagePopup(netFish.getView().getTranslateX(),
                                        netFish.getView().getTranslateY() - 30,
                                        "捕获!");
                                captureFish(netFish);
                            } else {
                                showDamagePopup(netFish.getView().getTranslateX(),
                                        netFish.getView().getTranslateY() - 30,
                                        "未捕获");
                            }
                        }
                    }

                    bullet.removeFromPane(gamePane);
                    bullets.remove(i);
                    bulletHit = true;
                    break;
                }
            }
            if (bulletHit) break;
        }
    }

    private void captureFish(Fish fish) {
        int fishScore = fish.getScore();
        score += fishScore;
        updateScore();

        spawnCoins(fish);

        double energyGain = calculateEnergyGain(fish);
        gainEnergy(energyGain);

        showScorePopup(fish.getView().getTranslateX(), fish.getView().getTranslateY(),
                "捕获成功!\n+" + fishScore + " 分\n+" + String.format("%.1f", energyGain) + " 能量");

        fish.removeFromPane(gamePane);
        fishList.remove(fish);
    }


    private void spawnCoins(Fish fish) {
        int coinValue = fish.getScore() / 2;
        int goldCoins = coinValue / 10;
        int silverCoins = coinValue % 10;

        double fishX = fish.getView().getTranslateX() + fish.getView().getFitWidth() / 2;
        double fishY = fish.getView().getTranslateY() + fish.getView().getFitHeight() / 2;

        for (int i = 0; i < goldCoins; i++) {
            double offsetX = (random.nextDouble() - 0.5) * 40;
            double offsetY = (random.nextDouble() - 0.5) * 40;
            Coin goldCoin = new Coin(true, fishX + offsetX, fishY + offsetY);
            goldCoin.addToPane(gamePane);
            coinObjects.add(goldCoin);

            if (i == 0) {
                SoundManager.getInstance().playCoinSound();
            }

            double targetX = coinLabel.getLayoutX() + coinLabel.getWidth() / 2;
            double targetY = coinLabel.getLayoutY() + coinLabel.getHeight() / 2;

            PauseTransition delay = new PauseTransition(Duration.millis(random.nextInt(500)));
            delay.setOnFinished(e -> {
                goldCoin.moveToScoreArea(gamePane, targetX, targetY, () -> {
                    coins += 10;
                    System.out.println("获得金币: +10, 总计: " + coins);
                    updateCoinLabel();
                    coinObjects.remove(goldCoin);
                });
            });
            delay.play();
        }

        for (int i = 0; i < silverCoins; i++) {
            double offsetX = (random.nextDouble() - 0.5) * 40;
            double offsetY = (random.nextDouble() - 0.5) * 40;
            Coin silverCoin = new Coin(false, fishX + offsetX, fishY + offsetY);
            silverCoin.addToPane(gamePane);
            coinObjects.add(silverCoin);

            if (goldCoins == 0 && i == 0) {
                SoundManager.getInstance().playCoinSound();
            }

            double targetX = coinLabel.getLayoutX() + coinLabel.getWidth() / 2;
            double targetY = coinLabel.getLayoutY() + coinLabel.getHeight() / 2;

            PauseTransition delay = new PauseTransition(Duration.millis(random.nextInt(500)));
            delay.setOnFinished(e -> {
                silverCoin.moveToScoreArea(gamePane, targetX, targetY, () -> {
                    coins += 1;
                    System.out.println("获得金币: +1, 总计: " + coins);
                    updateCoinLabel();
                    coinObjects.remove(silverCoin);
                });
            });
            delay.play();
        }
    }

    private void showScorePopup(double x, double y, String text) {
        Label scorePopup = new Label(text);
        scorePopup.setStyle(
                "-fx-text-fill: #FFD700; " +
                        "-fx-font-size: 16px; " +
                        "-fx-font-weight: bold; " +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.8), 2, 0, 1, 1);"
        );
        scorePopup.setTranslateX(x);
        scorePopup.setTranslateY(y);
        gamePane.getChildren().add(scorePopup);

        TranslateTransition tt = new TranslateTransition(Duration.millis(1000), scorePopup);
        tt.setByY(-30);

        FadeTransition ft = new FadeTransition(Duration.millis(1000), scorePopup);
        ft.setFromValue(1.0);
        ft.setToValue(0.0);

        ParallelTransition pt = new ParallelTransition(tt, ft);
        pt.setOnFinished(e -> gamePane.getChildren().remove(scorePopup));
        pt.play();
    }

    private void spawnFishSchool() {
        int schoolSize = MIN_SCHOOL_SIZE + (int) (Math.random() * (MAX_SCHOOL_SIZE - MIN_SCHOOL_SIZE + 1));
        boolean schoolDirection = Math.random() < 0.5;
        double centerX = schoolDirection ? -100 : gamePane.getWidth() + 100;

        double fishTypeRoll = Math.random();
        Fish.FishType schoolType;

        double specialSharkChance = 0.002 + (cannonLevel * 0.001);
        double normalSharkChance = 0.01 + (cannonLevel * 0.005);
        double bigFishChance = 0.30 + (cannonLevel * 0.05);

        if (fishTypeRoll < specialSharkChance) {
            schoolType = Fish.FishType.SHARK_SPECIAL;
        } else if (fishTypeRoll < specialSharkChance + normalSharkChance) {
            schoolType = Fish.FishType.SHARK_NORMAL;
        } else if (fishTypeRoll < specialSharkChance + normalSharkChance + bigFishChance) {
            schoolType = Fish.FishType.NORMAL_BIG;
        } else {
            schoolType = Fish.FishType.NORMAL_SMALL;
        }

        double screenHeight = gamePane.getHeight();
        double centerY;
        if (schoolType == Fish.FishType.SHARK_SPECIAL ||
            schoolType == Fish.FishType.SHARK_NORMAL) {
            centerY = Math.random() * (screenHeight * 0.25);
        } else if (schoolType == Fish.FishType.NORMAL_BIG) {
            centerY = Math.random() * (screenHeight * 0.6);
        } else {
            centerY = (screenHeight * 0.4) + Math.random() * (screenHeight * 0.6);
        }

        for (int i = 0; i < schoolSize; i++) {
            Fish fish;

            switch (schoolType) {
                case SHARK_SPECIAL:
                    fish = FishFactory.createShark(true);
                    break;
                case SHARK_NORMAL:
                    fish = FishFactory.createShark(false);
                    break;
                case NORMAL_BIG:
                    fish = FishFactory.createNormalFish(true);
                    break;
                default:
                    fish = FishFactory.createNormalFish(false);
                    break;
            }

            if (fish == null) continue;

            double offsetX = (Math.random() - 0.5) * POSITION_OFFSET;
            double offsetY = (Math.random() - 0.5) * POSITION_OFFSET;
            double startX = centerX + offsetX;
            double startY = centerY + offsetY;
            fish.getView().setScaleX(schoolDirection ? 1 : -1);
            double baseSpeed = fish.getSpeed();
            double actualSpeed = baseSpeed * (1 + (Math.random() - 0.5) * 2 * SPEED_VARIATION);
            fish.setSpeed(schoolDirection ? actualSpeed : -actualSpeed);

            if (schoolDirection) {
                startX = Math.min(startX, -fish.getView().getBoundsInLocal().getWidth());
            } else {
                startX = Math.max(startX, gamePane.getWidth());
            }

            fish.getView().setTranslateX(startX);
            fish.getView().setTranslateY(startY);
            fish.addToPane(gamePane);
            fishList.add(fish);
        }
    }

    private void positionCannonAtBottom() {
        Platform.runLater(() -> {
            double paneWidth = gamePane.getWidth();
            double paneHeight = gamePane.getHeight();
            if (paneWidth <= 0) paneWidth = gamePane.getPrefWidth();
            if (paneHeight <= 0) paneHeight = gamePane.getPrefHeight();
            cannonImageView.setLayoutX((paneWidth / 2) - (cannonImageView.getFitWidth() / 2));
            cannonImageView.setLayoutY(paneHeight - cannonImageView.getFitHeight() - 10);
        });
    }

    private double calculateSpawnY(Fish fish, double screenHeight, double fishHeight) {
        double usableHeight = screenHeight - fishHeight;

        if (fish.type == Fish.FishType.SHARK_SPECIAL ||
            fish.type == Fish.FishType.SHARK_NORMAL) {
            return Math.random() * (usableHeight * 0.25);
        } else if (fish.type == Fish.FishType.NORMAL_BIG) {
            return Math.random() * (usableHeight * 0.6);
        } else {
            double minY = usableHeight * 0.4;
            return minY + Math.random() * (usableHeight * 0.6);
        }
    }

    private void spawnFish() {
        Fish fish = FishFactory.createRandomFishByLevel(cannonLevel);
        if (fish == null) {
            return;
        }

        boolean movingRight = Math.random() < 0.5;
        double screenWidth = gamePane.getWidth();
        double screenHeight = gamePane.getHeight();
        double fishWidth = fish.getView().getBoundsInLocal().getWidth();
        double fishHeight = fish.getView().getBoundsInLocal().getHeight();
        double startY = calculateSpawnY(fish, screenHeight, fishHeight);

        if (movingRight) {
            double startX = -fishWidth;
            fish.getView().setTranslateX(startX);
            fish.getView().setTranslateY(startY);
            fish.getView().setScaleX(1);
            fish.setSpeed(Math.abs(fish.getSpeed()));
        } else {
            double startX = screenWidth;
            fish.getView().setTranslateX(startX);
            fish.getView().setTranslateY(startY);
            fish.getView().setScaleX(-1);
            fish.setSpeed(-Math.abs(fish.getSpeed()));
        }

        fish.addToPane(gamePane);
        fishList.add(fish);
    }

    private void showDamagePopup(double x, double y, String text) {
        Label damagePopup = new Label(text);
        damagePopup.setStyle(
                "-fx-text-fill: #FF3333; " +
                        "-fx-font-size: 14px; " +
                        "-fx-font-weight: bold; " +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.8), 2, 0, 1, 1);"
        );
        damagePopup.setTranslateX(x);
        damagePopup.setTranslateY(y);
        gamePane.getChildren().add(damagePopup);

        TranslateTransition tt = new TranslateTransition(Duration.millis(800), damagePopup);
        tt.setByY(-20);

        FadeTransition ft = new FadeTransition(Duration.millis(800), damagePopup);
        ft.setFromValue(1.0);
        ft.setToValue(0.0);

        ParallelTransition pt = new ParallelTransition(tt, ft);
        pt.setOnFinished(e -> gamePane.getChildren().remove(damagePopup));
        pt.play();
    }

    private void updateFishingNets() {
        for (int i = fishingNets.size() - 1; i >= 0; i--) {
            FishingNet net = fishingNets.get(i);
            if (!net.isActive()) {
                net.removeFromPane(gamePane);
                fishingNets.remove(i);
            }
        }
    }

    private double calculateEnergyGain(Fish fish) {
        switch (fish.type) {
            case NORMAL_SMALL:
                return 3.0 + Math.random() * 1.0;
            case NORMAL_BIG:
                return 5.0 + Math.random() * 2.0;
            case SHARK_NORMAL:
                return 10.0 + Math.random() * 3.0;
            case SHARK_SPECIAL:
                return 15.0 + Math.random() * 5.0;
            default:
                return 3.0;
        }
    }

    private void gainEnergy(double amount) {
        energy = Math.min(energy + amount, maxEnergy);
        updateEnergyDisplay();
    }

    private void gameOver() {
        gameOver("游戏结束");
    }

    private void gameOver(String reason) {
        if (gameEnded) return;

        gameEnded = true;
        isMousePressed = false;

        if (gameLoop != null) {
            gameLoop.stop();
        }

        VBox gameOverBox = new VBox(15);
        gameOverBox.setAlignment(Pos.CENTER);
        gameOverBox.setStyle(
                "-fx-background-color: rgba(0,0,0,0.9); " +
                        "-fx-padding: 30; " +
                        "-fx-background-radius: 20; " +
                        "-fx-border-color: #FFD700; " +
                        "-fx-border-width: 3; " +
                        "-fx-border-radius: 20; " +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.8), 15, 0, 3, 3);"
        );
        gameOverBox.setPrefWidth(450);
        gameOverBox.setPrefHeight(400);
        gameOverBox.setLayoutX((gamePane.getWidth() - 450) / 2);
        gameOverBox.setLayoutY((gamePane.getHeight() - 400) / 2);

        Label gameOverLabel = new Label(reason);
        gameOverLabel.setStyle(
                "-fx-text-fill: #FF5252; " +
                        "-fx-font-size: 36; " +
                        "-fx-font-weight: bold; " +
                        "-fx-font-family: 'Microsoft YaHei';"
        );

        Label scoreLabel = new Label("最终得分: " + score);
        scoreLabel.setStyle(
                "-fx-text-fill: white; " +
                        "-fx-font-size: 24; " +
                        "-fx-font-family: 'Microsoft YaHei';"
        );

        Label coinsLabel = new Label("获得金币: " + coins);
        coinsLabel.setStyle(
                "-fx-text-fill: #FFD700; " +
                        "-fx-font-size: 20; " +
                        "-fx-font-family: 'Microsoft YaHei';"
        );

        Label energyLabel = new Label("剩余能量: " + String.format("%.0f", energy));
        energyLabel.setStyle(
                "-fx-text-fill: #00FF00; " +
                        "-fx-font-size: 18; " +
                        "-fx-font-family: 'Microsoft YaHei';"
        );

        Button mainMenuButton = new Button("返回主菜单");
        mainMenuButton.setPrefWidth(200);
        mainMenuButton.setPrefHeight(50);
        mainMenuButton.setStyle(
                "-fx-font-size: 18px; " +
                        "-fx-background-color: #4CAF50; " +
                        "-fx-text-fill: white; " +
                        "-fx-font-weight: bold; " +
                        "-fx-background-radius: 15; " +
                        "-fx-border-radius: 15; " +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.5), 8, 0, 2, 2);"
        );
        mainMenuButton.setOnAction(e -> {
            try {
                onGametoMainButtonClick(new ActionEvent());
            } catch (IOException ex) {
                ex.printStackTrace();
            }
        });

        gameOverBox.getChildren().addAll(gameOverLabel, scoreLabel, coinsLabel, energyLabel, mainMenuButton);
        gamePane.getChildren().add(gameOverBox);
    }

    private void updateScore() {
        String formattedScore = String.format("%,d", score);
        scoreLabel.setText("🏆 " + formattedScore);

        ScaleTransition scaleUp = new ScaleTransition(Duration.millis(100), scoreLabel);
        scaleUp.setToX(1.1);
        scaleUp.setToY(1.1);

        ScaleTransition scaleDown = new ScaleTransition(Duration.millis(100), scoreLabel);
        scaleDown.setToX(1.0);
        scaleDown.setToY(1.0);

        SequentialTransition scoreAnimation = new SequentialTransition(scaleUp, scaleDown);
        scoreAnimation.play();
    }

    private void updateCoinLabel() {
        String formattedCoins = String.format("%,d", coins);
        coinLabel.setText("💰 " + formattedCoins);
        updateUpgradeButton();
        updateRestoreEnergyButton();
        System.out.println("金币更新: " + coins + ", 升级费用: " + upgradeCost);

        ScaleTransition scaleUp = new ScaleTransition(Duration.millis(100), coinLabel);
        scaleUp.setToX(1.1);
        scaleUp.setToY(1.1);

        ScaleTransition scaleDown = new ScaleTransition(Duration.millis(100), coinLabel);
        scaleDown.setToX(1.0);
        scaleDown.setToY(1.0);

        SequentialTransition coinAnimation = new SequentialTransition(scaleUp, scaleDown);
        coinAnimation.play();
    }

    private boolean isFishOutofBounds(Fish fish) {
        ImageView view = fish.getView();
        double fishWidth = view.getBoundsInLocal().getWidth();
        double fishHeight = view.getBoundsInLocal().getHeight();
        return view.getTranslateX() > gamePane.getWidth() ||
                view.getTranslateX() + fishWidth < 0 ||
                view.getTranslateY() > gamePane.getHeight() ||
                view.getTranslateY() + fishHeight < 0;
    }

    private boolean isFishVisible(Fish fish) {
        ImageView view = fish.getView();
        double fishX = view.getTranslateX();
        double fishWidth = view.getBoundsInLocal().getWidth();
        double fishY = view.getTranslateY();
        double fishHeight = view.getBoundsInLocal().getHeight();

        boolean horizontallyVisible = (fishX + fishWidth > 0) && (fishX < gamePane.getWidth());

        boolean verticallyVisible = (fishY + fishHeight > 0) && (fishY < gamePane.getHeight());

        return horizontallyVisible && verticallyVisible;
    }
}
