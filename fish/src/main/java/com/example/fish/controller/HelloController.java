package com.example.fish.controller;

import com.example.fish.HelloApplication;
import javafx.animation.*;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.util.Duration;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class HelloController {
    @FXML
    private AnchorPane mainPane;

    @FXML
    private ImageView backgroundImageView;

    @FXML
    private Button toGameButton;

    @FXML
    private Button introductionButton;

    @FXML
    private Button musicButton;

    private MediaPlayer mediaPlayer;
    private boolean isMusicPlaying = true;
    private Image musicOnImage;
    private Image musicOffImage;

    private List<Animation> animations = new ArrayList<>();
    private Label gameTitle;
    private Label gameSubtitle;
    private RotateTransition musicRotateAnimation;

    private static boolean isInitialized = false;

    @FXML
    protected void onToGameButtonClick(ActionEvent event) throws IOException {
        createPageTransition(() -> {
            try {
                Stage stage = (Stage) toGameButton.getScene().getWindow();
                FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("/com/example/fish/views/game-view.fxml"));
                Parent gameloader = fxmlLoader.load();
                GameController gameController = fxmlLoader.getController();
                gameController.initGameBackground();
                Scene scene = new Scene(gameloader, 800, 600);
                stage.setScene(scene);
            } catch (IOException e) {
                e.printStackTrace();
            }
        });
    }

    @FXML
    protected void onIntroductionButtonClick(ActionEvent event) throws IOException {
        createPageTransition(() -> {
            try {
                Stage stage = (Stage) introductionButton.getScene().getWindow();
                FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("/com/example/fish/views/introduction-view.fxml"));
                Parent introductionloader = fxmlLoader.load();
                IntroductionController introductionController = fxmlLoader.getController();
                introductionController.initGameBackground();
                Scene scene = new Scene(introductionloader, 800, 600);
                stage.setScene(scene);
            } catch (IOException e) {
                e.printStackTrace();
            }
        });
    }

    @FXML
    protected void onMusicButtonClick(ActionEvent event) {
        if (mediaPlayer != null) {
            if (isMusicPlaying) {
                mediaPlayer.pause();
                updateMusicButton(false);
                stopMusicRotation();
            } else {
                mediaPlayer.play();
                updateMusicButton(true);
                startMusicRotation();
            }
            isMusicPlaying = !isMusicPlaying;
        }
        createMusicButtonClickAnimation();
    }

    private void updateMusicButton(boolean isPlaying) {
        ImageView icon = new ImageView(isPlaying ? musicOnImage : musicOffImage);
        icon.setFitWidth(24);
        icon.setFitHeight(24);
        musicButton.setGraphic(icon);
    }

    private void startMusicRotation() {
        if (musicRotateAnimation != null) {
            musicRotateAnimation.stop();
        }
        musicRotateAnimation = new RotateTransition(Duration.seconds(3), musicButton);
        musicRotateAnimation.setByAngle(360);
        musicRotateAnimation.setCycleCount(Timeline.INDEFINITE);
        musicRotateAnimation.play();
        animations.add(musicRotateAnimation);
    }

    private void stopMusicRotation() {
        if (musicRotateAnimation != null) {
            musicRotateAnimation.stop();
            animations.remove(musicRotateAnimation);
        }
    }

    @FXML
    public void initMainBackground() {
        backgroundController.getInstance().loadGameBackground(getClass().getResource("/com/example/fish/images/game-background-1.jpg").toExternalForm());
    }

    @FXML
    public void initialize() {
        if (mainPane != null) {
            backgroundController.getInstance().loadMainBackground(getClass().getResource("/com/example/fish/images/game-background-1.jpg").toExternalForm());
            backgroundController.getInstance().applyMainBackground(mainPane);
        } else {
            System.out.println("MainPane is null");
        }

        try {
            stopMusic();
            initializeUIElements();
            createGameTitle();
            enhanceButtons();
            if (!isInitialized) {
                createOceanEffects();
                isInitialized = true;
            }
            initBackgroundMusic();
            startEntranceAnimations();

        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("初始化UI元素或音乐时出错: " + e.getMessage());
        }
    }

    private void initializeUIElements() {
        try {
            Image beginGameImage = new Image(getClass().getResourceAsStream("/com/example/fish/images/begin-game.png"));
            ImageView beginGameView = new ImageView(beginGameImage);
            beginGameView.setFitWidth(30);
            beginGameView.setFitHeight(30);
            toGameButton.setGraphic(beginGameView);
            Image introductionImage = new Image(getClass().getResourceAsStream("/com/example/fish/images/begin-game.png"));
            ImageView introductionView = new ImageView(introductionImage);
            introductionView.setFitWidth(30);
            introductionView.setFitHeight(30);
            introductionButton.setGraphic(introductionView);
            musicOnImage = new Image(getClass().getResourceAsStream("/com/example/fish/images/music-on.png"));
            musicOffImage = new Image(getClass().getResourceAsStream("/com/example/fish/images/music-off.png"));
            ImageView musicIcon = new ImageView(musicOnImage);
            musicIcon.setFitWidth(24);
            musicIcon.setFitHeight(24);
            musicButton.setPrefSize(50, 50);
            musicButton.setMaxSize(50, 50);
            musicButton.setGraphic(musicIcon);

        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("加载UI图标时出错: " + e.getMessage());
        }
    }

    private void createGameTitle() {
        mainPane.getChildren().removeIf(node -> node instanceof Label &&
                (node.equals(gameTitle) || node.equals(gameSubtitle)));
        gameTitle = new Label("深海捕鱼大师");
        gameTitle.setLayoutX(200);
        gameTitle.setLayoutY(120);
        gameTitle.setPrefWidth(400);
        gameTitle.setAlignment(javafx.geometry.Pos.CENTER);
        try {
            gameTitle.setFont(Font.font("Microsoft YaHei", FontWeight.BOLD, 48));
        } catch (Exception e) {
            gameTitle.setFont(Font.font("Arial", FontWeight.BOLD, 48));
        }
        gameTitle.setTextFill(Color.WHITE);
        DropShadow dropShadow = new DropShadow();
        dropShadow.setRadius(15);
        dropShadow.setSpread(0.3);
        dropShadow.setOffsetY(5);
        dropShadow.setOffsetX(2);
        dropShadow.setColor(Color.rgb(0, 0, 0, 0.8));
        InnerShadow innerShadow = new InnerShadow();
        innerShadow.setRadius(8);
        innerShadow.setChoke(0.4);
        innerShadow.setColor(Color.rgb(255, 215, 0, 0.6));
        Glow glow = new Glow();
        glow.setLevel(0.3);
        dropShadow.setInput(innerShadow);
        glow.setInput(dropShadow);
        gameTitle.setEffect(glow);
        mainPane.getChildren().add(gameTitle);
        gameSubtitle = new Label("Ocean Fishing Master");
        gameSubtitle.setLayoutX(250);
        gameSubtitle.setLayoutY(180);
        gameSubtitle.setPrefWidth(300);
        gameSubtitle.setAlignment(javafx.geometry.Pos.CENTER);
        gameSubtitle.setFont(Font.font("Arial", FontWeight.NORMAL, 18));
        gameSubtitle.setTextFill(Color.rgb(200, 230, 255));

        DropShadow subtitleShadow = new DropShadow();
        subtitleShadow.setRadius(5);
        subtitleShadow.setOffsetY(2);
        subtitleShadow.setColor(Color.rgb(0, 0, 0, 0.6));
        gameSubtitle.setEffect(subtitleShadow);
        mainPane.getChildren().add(gameSubtitle);
    }
    private void enhanceButtons() {
        enhanceButton(toGameButton, "开始游戏", 300, 280, Color.rgb(46, 204, 113));
        enhanceButton(introductionButton, "鱼类图鉴", 300, 340, Color.rgb(52, 152, 219));
        enhanceMusicButton();
    }

    private void enhanceButton(Button button, String text, double x, double y, Color baseColor) {
        button.setLayoutX(x);
        button.setLayoutY(y);
        button.setPrefWidth(200);
        button.setPrefHeight(45);
        button.setText(text);
        button.setFont(Font.font("Microsoft YaHei", FontWeight.BOLD, 16));
        button.setTextFill(Color.WHITE);
        Color hoverColor = baseColor.darker();
        String baseStyle = String.format(
                "-fx-background-color: linear-gradient(to bottom, %s, %s); " +
                        "-fx-background-radius: 22; " +
                        "-fx-border-radius: 22; " +
                        "-fx-border-color: rgba(255,255,255,0.3); " +
                        "-fx-border-width: 2; " +
                        "-fx-cursor: hand;",
                toRgbString(baseColor.brighter()),
                toRgbString(baseColor)
        );
        String hoverStyle = String.format(
                "-fx-background-color: linear-gradient(to bottom, %s, %s); " +
                        "-fx-background-radius: 22; " +
                        "-fx-border-radius: 22; " +
                        "-fx-border-color: rgba(255,255,255,0.5); " +
                        "-fx-border-width: 2; " +
                        "-fx-cursor: hand;",
                toRgbString(hoverColor.brighter()),
                toRgbString(hoverColor)
        );
        button.setStyle(baseStyle);
        DropShadow buttonShadow = new DropShadow();
        buttonShadow.setRadius(10);
        buttonShadow.setOffsetY(5);
        buttonShadow.setColor(Color.rgb(0, 0, 0, 0.3));
        button.setEffect(buttonShadow);
        button.setOnMouseEntered(e -> {
            button.setStyle(hoverStyle);
            ScaleTransition scaleIn = new ScaleTransition(Duration.millis(150), button);
            scaleIn.setToX(1.05);
            scaleIn.setToY(1.05);
            scaleIn.play();
        });

        button.setOnMouseExited(e -> {
            button.setStyle(baseStyle);
            ScaleTransition scaleOut = new ScaleTransition(Duration.millis(150), button);
            scaleOut.setToX(1.0);
            scaleOut.setToY(1.0);
            scaleOut.play();
        });
        button.setOnMousePressed(e -> {
            ScaleTransition scaleDown = new ScaleTransition(Duration.millis(100), button);
            scaleDown.setToX(0.95);
            scaleDown.setToY(0.95);
            scaleDown.play();
        });
        button.setOnMouseReleased(e -> {
            ScaleTransition scaleUp = new ScaleTransition(Duration.millis(100), button);
            scaleUp.setToX(1.0);
            scaleUp.setToY(1.0);
            scaleUp.play();
        });
    }

    private void enhanceMusicButton() {
        musicButton.setLayoutX(740);
        musicButton.setLayoutY(540);
        musicButton.setPrefSize(50, 50);
        musicButton.setMaxSize(50, 50);
        musicButton.setStyle(
                "-fx-background-color: rgba(255,255,255,0.2); " +
                        "-fx-background-radius: 25; " +
                        "-fx-border-radius: 25; " +
                        "-fx-border-color: rgba(255,255,255,0.4); " +
                        "-fx-border-width: 2; " +
                        "-fx-cursor: hand;"
        );
        if (isMusicPlaying) {
            startMusicRotation();
        }
    }

    private String toRgbString(Color color) {
        return String.format("rgb(%d,%d,%d)",
                (int)(color.getRed() * 255),
                (int)(color.getGreen() * 255),
                (int)(color.getBlue() * 255));
    }

    private void createOceanEffects() {
        for (int i = 0; i < 3; i++) {
            createBubble(i * 2000);
        }
        createFloatingDecorations();
        createLightRays();
    }

    private void createBubble(int delay) {
        Circle bubble = new Circle();
        double size = 8 + Math.random() * 15;
        bubble.setRadius(size);
        bubble.setFill(Color.rgb(255, 255, 255, 0.3));
        bubble.setStroke(Color.rgb(255, 255, 255, 0.5));
        bubble.setStrokeWidth(1);
        double startX = Math.random() * 800;
        bubble.setLayoutX(startX);
        bubble.setLayoutY(650);
        mainPane.getChildren().add(bubble);
        Timeline bubbleRise = new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(bubble.layoutYProperty(), 650),
                        new KeyValue(bubble.opacityProperty(), 0)
                ),
                new KeyFrame(Duration.seconds(1),
                        new KeyValue(bubble.opacityProperty(), 0.6)
                ),
                new KeyFrame(Duration.seconds(10),
                        new KeyValue(bubble.layoutYProperty(), -50),
                        new KeyValue(bubble.opacityProperty(), 0)
                )
        );

        bubbleRise.setDelay(Duration.millis(delay));
        bubbleRise.setCycleCount(1);
        bubbleRise.setOnFinished(e -> mainPane.getChildren().remove(bubble));
        bubbleRise.play();
        animations.add(bubbleRise);
        Timeline bubbleSwing = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(bubble.layoutXProperty(), startX)),
                new KeyFrame(Duration.seconds(3), new KeyValue(bubble.layoutXProperty(), startX + 20)),
                new KeyFrame(Duration.seconds(6), new KeyValue(bubble.layoutXProperty(), startX - 15)),
                new KeyFrame(Duration.seconds(10), new KeyValue(bubble.layoutXProperty(), startX))
        );
        bubbleSwing.setDelay(Duration.millis(delay));
        bubbleSwing.setCycleCount(1);
        bubbleSwing.play();
        animations.add(bubbleSwing);
    }

    private void createFloatingDecorations() {
        Label fish = new Label("🐠");
        fish.setFont(Font.font(20));
        fish.setTextFill(Color.rgb(100, 200, 255, 0.7));
        fish.setLayoutX(-30);
        fish.setLayoutY(180);

        mainPane.getChildren().add(fish);
        Timeline fishSwim = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(fish.layoutXProperty(), -30)),
                new KeyFrame(Duration.seconds(15), new KeyValue(fish.layoutXProperty(), 830))
        );
        fishSwim.setCycleCount(1);
        fishSwim.setOnFinished(e -> mainPane.getChildren().remove(fish));
        fishSwim.play();
        animations.add(fishSwim);
    }

    private void createLightRays() {
        for (int i = 0; i < 2; i++) {
            Rectangle lightRay = new Rectangle(2, 600);
            lightRay.setFill(Color.rgb(255, 255, 255, 0.1));
            lightRay.setLayoutX(200 + i * 300);
            lightRay.setLayoutY(0);
            lightRay.setRotate(15 + i * 5);

            mainPane.getChildren().add(lightRay);
        }
    }

    private void startEntranceAnimations() {
        mainPane.setOpacity(0);
        FadeTransition fadeIn = new FadeTransition(Duration.seconds(1.5), mainPane);
        fadeIn.setToValue(1.0);
        fadeIn.play();
        animations.add(fadeIn);
        if (gameTitle != null) {
            gameTitle.setTranslateY(-50);
            gameTitle.setOpacity(0);

            Timeline titleAnimation = new Timeline(
                    new KeyFrame(Duration.seconds(0.5),
                            new KeyValue(gameTitle.translateYProperty(), 0),
                            new KeyValue(gameTitle.opacityProperty(), 1)
                    )
            );
            titleAnimation.play();
            animations.add(titleAnimation);
        }
        animateButtonEntrance(toGameButton, 0.8);
        animateButtonEntrance(introductionButton, 1.0);
        animateButtonEntrance(musicButton, 1.2);
    }

    private void animateButtonEntrance(Button button, double delay) {
        button.setTranslateY(50);
        button.setOpacity(0);

        Timeline buttonAnimation = new Timeline(
                new KeyFrame(Duration.seconds(delay),
                        new KeyValue(button.translateYProperty(), 0),
                        new KeyValue(button.opacityProperty(), 1)
                )
        );
        buttonAnimation.play();
        animations.add(buttonAnimation);
    }

    private void createPageTransition(Runnable onComplete) {
        stopAllAnimations();
        FadeTransition fadeOut = new FadeTransition(Duration.millis(500), mainPane);
        fadeOut.setToValue(0);
        fadeOut.setOnFinished(e -> {
            stopMusic();
            onComplete.run();
        });
        fadeOut.play();
    }

    private void createMusicButtonClickAnimation() {
        ScaleTransition clickAnim = new ScaleTransition(Duration.millis(150), musicButton);
        clickAnim.setToX(0.8);
        clickAnim.setToY(0.8);
        clickAnim.setAutoReverse(true);
        clickAnim.setCycleCount(2);
        clickAnim.play();
    }

    private void stopAllAnimations() {
        for (Animation animation : animations) {
            if (animation != null) {
                animation.stop();
            }
        }
        animations.clear();
        stopMusicRotation();
    }

    private void initBackgroundMusic() {
        try {
            stopMusic();
            URL musicUrl = getClass().getResource("/com/example/fish/music/bgm.mp3");
            if (musicUrl == null) {
                System.err.println("背景音乐文件未找到！");
                return;
            }

            Media media = new Media(musicUrl.toExternalForm());
            mediaPlayer = new MediaPlayer(media);
            mediaPlayer.setCycleCount(MediaPlayer.INDEFINITE);
            mediaPlayer.setVolume(0.3);
            mediaPlayer.play();
            startMusicRotation();
            mediaPlayer.statusProperty().addListener((observable, oldValue, newValue) -> {
                System.out.println("音乐状态: " + newValue);
            });
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("播放背景音乐时出错: " + e.getMessage());
        }
    }

    public void stopMusic() {
        if (mediaPlayer != null) {
            mediaPlayer.stop();
            mediaPlayer.dispose();
            mediaPlayer = null;
        }
        stopMusicRotation();
    }
}