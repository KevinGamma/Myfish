package com.example.fish.controller;

import com.example.fish.model.*;
import com.example.fish.util.FishFactory;
import com.example.fish.util.FishResourceManager;
import com.example.fish.util.SoundManager;
import com.example.fish.util.UIAnimationManager;
import javafx.animation.*;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.Tooltip;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.scene.input.MouseEvent;
import javafx.util.Duration;
import javafx.application.Platform;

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
    private Label energyLabel;
    private Random random = new Random();
    private boolean gameEnded = false;
    private UIAnimationManager animationManager;

    private boolean isMousePressed = false;
    private double currentMouseX = 0;
    private double currentMouseY = 0;
    private long continuousFireCooldown = 200_000_000L;

    // UI组件
    private VBox hudContainer;
    private HBox statsContainer;
    private VBox energyContainer;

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
        animationManager = UIAnimationManager.getInstance();
        
        initGameBackground();
        SoundManager.getInstance().preloadSounds();
        FishResourceManager.getInstance().preloadAllResources();
        FishResourceManager.getInstance().printLoadedResources();

        playerNet.setFitWidth(100);
        playerNet.setFitHeight(100);
        playerNet.setVisible(false);

        initCannon();
        initModernUI();

        try {
            bulletImage = new Image(getClass().getResourceAsStream("/com/example/fish/images/bullet/bullet1.png"));
            netImage = new Image(getClass().getResourceAsStream("/com/example/fish/images/web/web1.png"));
        } catch (Exception e) {
            e.printStackTrace();
        }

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

        startGameLoop();
        startEntranceAnimations();
    }

    private void initModernUI() {
        // 清理旧的UI元素
        gamePane.getChildren().removeIf(node -> 
            node instanceof VBox || node instanceof HBox || 
            (node instanceof Label && (node.equals(scoreLabel) || node.equals(coinLabel))));

        // 创建HUD容器
        createHUDContainer();
        createStatsContainer();
        createEnergySystem();
        createModernUpgradeButton();
        createModernBackButton();
    }

    private void createHUDContainer() {
        hudContainer = new VBox(15);
        hudContainer.getStyleClass().add("game-hud");
        hudContainer.setLayoutX(20);
        hudContainer.setLayoutY(20);
        hudContainer.setPrefWidth(300);
        gamePane.getChildren().add(hudContainer);
    }

    private void createStatsContainer() {
        statsContainer = new HBox(20);
        statsContainer.setAlignment(Pos.CENTER_LEFT);

        // 分数容器
        VBox scoreContainer = createStatContainer("分数", scoreLabel, "score-label");
        
        // 金币容器
        VBox coinContainer = createStatContainer("金币", coinLabel, "coin-label");

        statsContainer.getChildren().addAll(scoreContainer, coinContainer);
        hudContainer.getChildren().add(statsContainer);
    }

    private VBox createStatContainer(String title, Label valueLabel, String styleClass) {
        VBox container = new VBox(5);
        container.getStyleClass().add("stat-container");
        container.setAlignment(Pos.CENTER);
        container.setPrefWidth(120);

        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("stat-title");

        valueLabel.setText("0");
        valueLabel.getStyleClass().add(styleClass);

        container.getChildren().addAll(titleLabel, valueLabel);
        return container;
    }

    private void createEnergySystem() {
        energyContainer = new VBox(8);
        energyContainer.getStyleClass().add("energy-container");
        energyContainer.setAlignment(Pos.CENTER_LEFT);
        energyContainer.setPrefWidth(280);

        Label energyTitle = new Label("能量");
        energyTitle.getStyleClass().add("stat-title");

        energyBar = new ProgressBar(1.0);
        energyBar.getStyleClass().add("energy-bar");
        energyBar.setPrefWidth(250);
        energyBar.setPrefHeight(20);

        energyLabel = new Label("300/300");
        energyLabel.getStyleClass().add("energy-label");

        energyContainer.getChildren().addAll(energyTitle, energyBar, energyLabel);
        hudContainer.getChildren().add(energyContainer);

        updateEnergyDisplay();
    }

    private void createModernUpgradeButton() {
        if (upgradeButton != null && upgradeButton.getParent() != null) {
            ((Pane)upgradeButton.getParent()).getChildren().remove(upgradeButton);
        }

        upgradeButton = new Button("升级炮台");
        upgradeButton.getStyleClass().add("upgrade-button");
        upgradeButton.setLayoutX(50);
        upgradeButton.setLayoutY(520);
        upgradeButton.setPrefWidth(150);
        upgradeButton.setPrefHeight(45);

        // 添加工具提示
        Tooltip upgradeTooltip = new Tooltip("升级炮台以提高火力和捕获效率");
        upgradeTooltip.getStyleClass().add("tooltip");
        Tooltip.install(upgradeButton, upgradeTooltip);

        upgradeButton.setOnAction(event -> {
            animationManager.buttonClick(upgradeButton);
            upgradeCanon();
        });

        // 添加悬浮效果
        upgradeButton.setOnMouseEntered(e -> animationManager.hoverEffect(upgradeButton, true));
        upgradeButton.setOnMouseExited(e -> animationManager.hoverEffect(upgradeButton, false));

        gamePane.getChildren().add(upgradeButton);
        updateUpgradeButton();
    }

    private void createModernBackButton() {
        GametoMainButton.getStyleClass().clear();
        GametoMainButton.getStyleClass().add("circular-button");
        GametoMainButton.setLayoutX(20);
        GametoMainButton.setLayoutY(520);
        GametoMainButton.setPrefSize(60, 60);

        try {
            Image backImage = new Image(getClass().getResourceAsStream("/com/example/fish/images/backtoMain.png"));
            ImageView backImageView = new ImageView(backImage);
            backImageView.setFitWidth(30);
            backImageView.setFitHeight(30);
            GametoMainButton.setGraphic(backImageView);
        } catch (Exception e) {
            GametoMainButton.setText("←");
        }

        // 添加工具提示
        Tooltip backTooltip = new Tooltip("返回主菜单");
        backTooltip.getStyleClass().add("tooltip");
        Tooltip.install(GametoMainButton, backTooltip);

        // 添加悬浮效果
        GametoMainButton.setOnMouseEntered(e -> animationManager.hoverEffect(GametoMainButton, true));
        GametoMainButton.setOnMouseExited(e -> animationManager.hoverEffect(GametoMainButton, false));

        GametoMainButton.setOnAction(event -> {
            animationManager.buttonClick(GametoMainButton);
            try {
                onGametoMainButtonClick(event);
            } catch (IOException e) {
                e.printStackTrace();
            }
        });
    }

    private void startEntranceAnimations() {
        // HUD容器动画
        animationManager.slideIn(hudContainer, Duration.seconds(1), -50, null);
        
        // 升级按钮动画
        animationManager.scaleIn(upgradeButton, Duration.seconds(1.2), null);
        
        // 返回按钮动画
        animationManager.scaleIn(GametoMainButton, Duration.seconds(1.4), null);
        
        // 炮台动画
        animationManager.scaleIn(cannonImageView, Duration.seconds(1.6), null);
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
            // 能量不足时的视觉反馈
            animationManager.shake(energyContainer, Duration.millis(300));
            showMessage("能量不足！", "warning");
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
        cannonImageView.getStyleClass().add("cannon-img");
        positionCannonAtBottom();
        gamePane.widthProperty().addListener((obs, oldVal, newVal) -> positionCannonAtBottom());
        gamePane.heightProperty().addListener((obs, oldVal, newVal) -> positionCannonAtBottom());
    }

    private void upgradeCanon() {
        if (gameEnded) return;

        if (cannonLevel >= MAX_CANNON_LEVEL) {
            showMessage("已达到最高级别!", "info");
            return;
        }

        if (coins >= upgradeCost) {
            coins -= upgradeCost;
            cannonLevel++;
            upgradeCost = 100 * cannonLevel * cannonLevel;

            updateCoinLabel();
            updateCannonDisplay();
            updateUpgradeButton();
            showMessage("升级成功! 当前等级: " + cannonLevel, "success");

            showUpgradeEffect();
        } else {
            showMessage("金币不足! 需要 " + upgradeCost + " 金币", "warning");
            animationManager.shake(upgradeButton, Duration.millis(300));
        }
    }

    private void showUpgradeEffect() {
        // 升级特效
        animationManager.pulse(cannonImageView, Duration.millis(400));
        animationManager.glowEffect(cannonImageView, true);
        
        Timeline glowRemove = new Timeline(new KeyFrame(Duration.seconds(1), e -> 
            animationManager.glowEffect(cannonImageView, false)));
        glowRemove.play();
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

        if (cannonLevel >= MAX_CANNON_LEVEL) {
            upgradeButton.setText("最高级");
            upgradeButton.setDisable(true);
            upgradeButton.getStyleClass().clear();
            upgradeButton.getStyleClass().addAll("upgrade-button", "max-level");
        } else {
            upgradeButton.setText("升级 (" + upgradeCost + "金币)");
            boolean canAfford = coins >= upgradeCost;
            upgradeButton.setDisable(!canAfford);
            
            upgradeButton.getStyleClass().clear();
            upgradeButton.getStyleClass().add("upgrade-button");
            if (!canAfford) {
                upgradeButton.getStyleClass().add("disabled");
            }
        }
    }

    private void showMessage(String text, String type) {
        Label message = new Label(text);
        message.getStyleClass().addAll("message", type + "-message");
        
        // 根据类型设置样式
        String style = switch (type) {
            case "success" -> "-fx-background-color: rgba(76, 175, 80, 0.9); -fx-text-fill: white;";
            case "warning" -> "-fx-background-color: rgba(255, 152, 0, 0.9); -fx-text-fill: white;";
            case "error" -> "-fx-background-color: rgba(244, 67, 54, 0.9); -fx-text-fill: white;";
            default -> "-fx-background-color: rgba(33, 150, 243, 0.9); -fx-text-fill: white;";
        };
        
        message.setStyle(style + 
            "-fx-padding: 15px 25px; " +
            "-fx-background-radius: 25px; " +
            "-fx-font-size: 16px; " +
            "-fx-font-weight: bold; " +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.5), 10, 0.3, 0, 3);");
        
        message.setLayoutX(gamePane.getWidth()/2 - 100);
        message.setLayoutY(gamePane.getHeight()/2 - 100);
        gamePane.getChildren().add(message);

        // 动画效果
        animationManager.scaleIn(message, Duration.millis(300), null);
        
        Timeline removeMessage = new Timeline(new KeyFrame(Duration.seconds(2), e -> {
            animationManager.fadeOut(message, Duration.millis(300), () -> 
                gamePane.getChildren().remove(message));
        }));
        removeMessage.play();
    }

    private void fireBullet(double startX, double startY, double targetX, double targetY) {
        SoundManager.getInstance().playFireSound();

        // 炮台开火效果
        animationManager.pulse(cannonImageView, Duration.millis(200));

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

    private void createFishingNet(double x, double y, int power) {
        String netPath = "/com/example/fish/images/web/web" + power + ".png";
        Image netImg;
        try {
            netImg = new Image(getClass().getResourceAsStream(netPath));
        } catch (Exception e) {
            netImg = netImage;
        }
        FishingNet net = new FishingNet(netImg, x, y, power);
        net.addToPane(gamePane);
        fishingNets.add(net);
    }

    private void updateEnergyDisplay() {
        energyBar.setProgress(energy / maxEnergy);
        energyLabel.setText(String.format("%.0f/%.0f", energy, maxEnergy));
        
        // 根据能量水平更新样式
        energyBar.getStyleClass().removeAll("warning", "critical");
        if (energy <= 90) {
            energyBar.getStyleClass().add("critical");
        } else if (energy <= 180) {
            energyBar.getStyleClass().add("warning");
        }
    }

    private void startGameLoop() {
        gameLoop = new AnimationTimer() {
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
                if (!fish.isCaught && bullet.intersects(fish)) {
                    boolean caught = fish.takeDamage(bullet.getDamage());

                    showDamagePopup(fish.getView().getTranslateX(),
                            fish.getView().getTranslateY() - 30,
                            "-" + bullet.getDamage() + " HP");

                    createFishingNet(
                            bullet.getView().getTranslateX() + bullet.getView().getFitWidth()/2,
                            bullet.getView().getTranslateY() + bullet.getView().getFitHeight()/2,
                            bullet.getPower()
                    );

                    if (caught) {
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

                    bullet.removeFromPane(gamePane);
                    bullets.remove(i);
                    bulletHit = true;
                    break;
                }
            }
            if (bulletHit) break;
        }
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
        double centerY = Math.random() * gamePane.getHeight();

        double fishTypeRoll = Math.random();
        Fish.FishType schoolType;

        if (fishTypeRoll < 0.05) {
            schoolType = Fish.FishType.SHARK_SPECIAL;
        } else if (fishTypeRoll < 0.15) {
            schoolType = Fish.FishType.SHARK_NORMAL;
        } else if (fishTypeRoll < 0.40) {
            schoolType = Fish.FishType.NORMAL_BIG;
        } else {
            schoolType = Fish.FishType.NORMAL_SMALL;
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

    private void spawnFish() {
        Fish fish = FishFactory.createRandomFish();
        if (fish == null) {
            return;
        }

        boolean movingRight = Math.random() < 0.5;
        double screenWidth = gamePane.getWidth();
        double screenHeight = gamePane.getHeight();
        double fishWidth = fish.getView().getBoundsInLocal().getWidth();
        double fishHeight = fish.getView().getBoundsInLocal().getHeight();
        double startY = Math.random() * (screenHeight - fishHeight);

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

        VBox gameOverBox = new VBox(20);
        gameOverBox.getStyleClass().add("game-over-container");
        gameOverBox.setAlignment(Pos.CENTER);
        gameOverBox.setPrefWidth(500);
        gameOverBox.setPrefHeight(450);
        gameOverBox.setLayoutX((gamePane.getWidth() - 500) / 2);
        gameOverBox.setLayoutY((gamePane.getHeight() - 450) / 2);

        Label gameOverLabel = new Label(reason);
        gameOverLabel.getStyleClass().add("game-over-title");

        Label scoreLabel = new Label("最终得分: " + score);
        scoreLabel.getStyleClass().add("final-score");

        Label coinsLabel = new Label("获得金币: " + coins);
        coinsLabel.setStyle("-fx-text-fill: #FFD700; -fx-font-size: 22px; -fx-font-weight: bold;");

        Label energyLabel = new Label("剩余能量: " + String.format("%.0f", energy));
        energyLabel.setStyle("-fx-text-fill: #00FF00; -fx-font-size: 20px; -fx-font-weight: bold;");

        Button mainMenuButton = new Button("返回主菜单");
        mainMenuButton.getStyleClass().addAll("modern-button", "success-button");
        mainMenuButton.setPrefWidth(200);
        mainMenuButton.setPrefHeight(50);
        mainMenuButton.setOnAction(e -> {
            animationManager.buttonClick(mainMenuButton);
            try {
                onGametoMainButtonClick(new ActionEvent());
            } catch (IOException ex) {
                ex.printStackTrace();
            }
        });

        gameOverBox.getChildren().addAll(gameOverLabel, scoreLabel, coinsLabel, energyLabel, mainMenuButton);
        gamePane.getChildren().add(gameOverBox);

        // 游戏结束动画
        animationManager.scaleIn(gameOverBox, Duration.seconds(0.8), null);
    }

    private void updateScore() {
        animationManager.numberRoll(scoreLabel, 
            Integer.parseInt(scoreLabel.getText()), score, Duration.millis(500));
    }

    private void updateCoinLabel() {
        animationManager.numberRoll(coinLabel, 
            Integer.parseInt(coinLabel.getText()), coins, Duration.millis(500));
        updateUpgradeButton();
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
}