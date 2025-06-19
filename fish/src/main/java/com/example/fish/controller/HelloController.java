package com.example.fish.controller;

import com.example.fish.HelloApplication;
import com.example.fish.util.UIAnimationManager;
import javafx.animation.*;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.effect.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;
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
    private VBox buttonContainer;
    private UIAnimationManager animationManager;

    private static boolean isInitialized = false;

    @FXML
    protected void onToGameButtonClick(ActionEvent event) throws IOException {
        animationManager.buttonClick(toGameButton);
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
        animationManager.buttonClick(introductionButton);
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
        animationManager.buttonClick(musicButton);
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
        animationManager = UIAnimationManager.getInstance();
        
        if (mainPane != null) {
            backgroundController.getInstance().loadMainBackground(getClass().getResource("/com/example/fish/images/game-background-1.jpg").toExternalForm());
            backgroundController.getInstance().applyMainBackground(mainPane);
            
            // 添加现代化样式
            mainPane.getStyleClass().add("main-menu-root");
            
            // 添加半透明遮罩
            Rectangle overlay = new Rectangle();
            overlay.widthProperty().bind(mainPane.widthProperty());
            overlay.heightProperty().bind(mainPane.heightProperty());
            overlay.setFill(Color.rgb(0, 0, 0, 0.4));
            overlay.getStyleClass().add("main-menu-overlay");
            mainPane.getChildren().add(0, overlay);
        }

        try {
            stopMusic();
            initializeUIElements();
            createModernGameTitle();
            createModernButtonLayout();
            if (!isInitialized) {
                createEnhancedOceanEffects();
                isInitialized = true;
            }
            initBackgroundMusic();
            startEnhancedEntranceAnimations();

        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("初始化UI元素或音乐时出错: " + e.getMessage());
        }
    }

    private void initializeUIElements() {
        try {
            // 加载图标
            Image beginGameImage = new Image(getClass().getResourceAsStream("/com/example/fish/images/begin-game.png"));
            Image introductionImage = new Image(getClass().getResourceAsStream("/com/example/fish/images/begin-game.png"));
            musicOnImage = new Image(getClass().getResourceAsStream("/com/example/fish/images/music-on.png"));
            musicOffImage = new Image(getClass().getResourceAsStream("/com/example/fish/images/music-off.png"));

            // 设置音乐按钮
            ImageView musicIcon = new ImageView(musicOnImage);
            musicIcon.setFitWidth(24);
            musicIcon.setFitHeight(24);
            musicButton.setGraphic(musicIcon);
            musicButton.getStyleClass().add("circular-button");
            
            // 添加工具提示
            Tooltip musicTooltip = new Tooltip("点击切换背景音乐");
            musicTooltip.getStyleClass().add("tooltip");
            Tooltip.install(musicButton, musicTooltip);

        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("加载UI图标时出错: " + e.getMessage());
        }
    }

    private void createModernGameTitle() {
        // 移除旧的标题
        mainPane.getChildren().removeIf(node -> node instanceof Label &&
                (node.equals(gameTitle) || node.equals(gameSubtitle)));

        // 创建标题容器
        VBox titleContainer = new VBox(10);
        titleContainer.setAlignment(Pos.CENTER);
        titleContainer.setLayoutX(200);
        titleContainer.setLayoutY(100);
        titleContainer.setPrefWidth(400);

        // 主标题
        gameTitle = new Label("深海捕鱼大师");
        gameTitle.getStyleClass().add("game-title");
        try {
            gameTitle.setFont(Font.font("Microsoft YaHei", FontWeight.BOLD, 52));
        } catch (Exception e) {
            gameTitle.setFont(Font.font("Arial", FontWeight.BOLD, 52));
        }

        // 副标题
        gameSubtitle = new Label("Ocean Fishing Master");
        gameSubtitle.getStyleClass().add("game-subtitle");
        gameSubtitle.setFont(Font.font("Arial", FontWeight.NORMAL, 20));

        titleContainer.getChildren().addAll(gameTitle, gameSubtitle);
        mainPane.getChildren().add(titleContainer);
    }

    private void createModernButtonLayout() {
        // 移除旧按钮
        mainPane.getChildren().removeIf(node -> 
            node.equals(toGameButton) || node.equals(introductionButton));

        // 创建按钮容器
        buttonContainer = new VBox(20);
        buttonContainer.setAlignment(Pos.CENTER);
        buttonContainer.setLayoutX(300);
        buttonContainer.setLayoutY(280);
        buttonContainer.setPrefWidth(200);

        // 重新创建按钮
        createModernButton(toGameButton, "开始游戏", "modern-button success-button", 
            "开始你的深海捕鱼冒险", this::onToGameButtonClick);
        
        createModernButton(introductionButton, "鱼类图鉴", "modern-button", 
            "查看各种鱼类的详细信息", this::onIntroductionButtonClick);

        buttonContainer.getChildren().addAll(toGameButton, introductionButton);
        mainPane.getChildren().add(buttonContainer);

        // 重新定位音乐按钮
        musicButton.setLayoutX(740);
        musicButton.setLayoutY(540);
        musicButton.setPrefSize(60, 60);
    }

    private void createModernButton(Button button, String text, String styleClass, 
                                  String tooltipText, javafx.event.EventHandler<ActionEvent> action) {
        button.setText(text);
        button.getStyleClass().clear();
        button.getStyleClass().add(styleClass);
        button.setPrefWidth(200);
        button.setPrefHeight(50);
        button.setOnAction(action);

        // 添加工具提示
        Tooltip tooltip = new Tooltip(tooltipText);
        tooltip.getStyleClass().add("tooltip");
        Tooltip.install(button, tooltip);

        // 添加悬浮效果
        button.setOnMouseEntered(e -> animationManager.hoverEffect(button, true));
        button.setOnMouseExited(e -> animationManager.hoverEffect(button, false));
    }

    private void createEnhancedOceanEffects() {
        // 创建更多气泡效果
        for (int i = 0; i < 8; i++) {
            createEnhancedBubble(i * 1500);
        }
        
        // 创建浮动装饰
        createFloatingDecorations();
        
        // 创建光线效果
        createEnhancedLightRays();
        
        // 创建粒子效果
        createParticleEffect();
    }

    private void createEnhancedBubble(int delay) {
        Circle bubble = new Circle();
        double size = 6 + Math.random() * 12;
        bubble.setRadius(size);
        
        // 渐变填充
        RadialGradient gradient = new RadialGradient(
            0, 0, 0.3, 0.3, 0.8, true, null,
            new javafx.scene.paint.Stop(0, Color.rgb(255, 255, 255, 0.8)),
            new javafx.scene.paint.Stop(1, Color.rgb(173, 216, 230, 0.3))
        );
        bubble.setFill(gradient);
        bubble.setStroke(Color.rgb(255, 255, 255, 0.6));
        bubble.setStrokeWidth(1);

        double startX = Math.random() * 800;
        bubble.setLayoutX(startX);
        bubble.setLayoutY(650);
        mainPane.getChildren().add(bubble);

        // 上升动画
        Timeline bubbleRise = new Timeline(
            new KeyFrame(Duration.ZERO,
                new KeyValue(bubble.layoutYProperty(), 650),
                new KeyValue(bubble.opacityProperty(), 0)
            ),
            new KeyFrame(Duration.seconds(1),
                new KeyValue(bubble.opacityProperty(), 0.8)
            ),
            new KeyFrame(Duration.seconds(12),
                new KeyValue(bubble.layoutYProperty(), -50),
                new KeyValue(bubble.opacityProperty(), 0)
            )
        );

        bubbleRise.setDelay(Duration.millis(delay));
        bubbleRise.setOnFinished(e -> mainPane.getChildren().remove(bubble));
        bubbleRise.play();
        animations.add(bubbleRise);

        // 摆动动画
        Timeline bubbleSwing = new Timeline(
            new KeyFrame(Duration.ZERO, new KeyValue(bubble.layoutXProperty(), startX)),
            new KeyFrame(Duration.seconds(4), new KeyValue(bubble.layoutXProperty(), startX + 25)),
            new KeyFrame(Duration.seconds(8), new KeyValue(bubble.layoutXProperty(), startX - 20)),
            new KeyFrame(Duration.seconds(12), new KeyValue(bubble.layoutXProperty(), startX))
        );
        bubbleSwing.setDelay(Duration.millis(delay));
        bubbleSwing.play();
        animations.add(bubbleSwing);
    }

    private void createFloatingDecorations() {
        // 创建多条鱼游过
        String[] fishEmojis = {"🐠", "🐟", "🦈", "🐡"};
        for (int i = 0; i < fishEmojis.length; i++) {
            Label fish = new Label(fishEmojis[i]);
            fish.setFont(Font.font(18 + Math.random() * 10));
            fish.setTextFill(Color.rgb(100, 200, 255, 0.7 + Math.random() * 0.3));
            fish.setLayoutX(-40);
            fish.setLayoutY(150 + i * 80 + Math.random() * 50);

            mainPane.getChildren().add(fish);

            Timeline fishSwim = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(fish.layoutXProperty(), -40)),
                new KeyFrame(Duration.seconds(15 + i * 2), new KeyValue(fish.layoutXProperty(), 850))
            );
            fishSwim.setDelay(Duration.seconds(i * 3));
            fishSwim.setOnFinished(e -> mainPane.getChildren().remove(fish));
            fishSwim.play();
            animations.add(fishSwim);
        }
    }

    private void createEnhancedLightRays() {
        for (int i = 0; i < 4; i++) {
            Rectangle lightRay = new Rectangle(3, 600);
            LinearGradient gradient = new LinearGradient(
                0, 0, 1, 0, true, null,
                new javafx.scene.paint.Stop(0, Color.rgb(255, 255, 255, 0)),
                new javafx.scene.paint.Stop(0.5, Color.rgb(255, 255, 255, 0.15)),
                new javafx.scene.paint.Stop(1, Color.rgb(255, 255, 255, 0))
            );
            lightRay.setFill(gradient);
            lightRay.setLayoutX(150 + i * 150);
            lightRay.setLayoutY(0);
            lightRay.setRotate(10 + i * 3);

            mainPane.getChildren().add(lightRay);

            // 光线摆动动画
            RotateTransition rayRotate = new RotateTransition(Duration.seconds(8 + i), lightRay);
            rayRotate.setByAngle(20);
            rayRotate.setCycleCount(Timeline.INDEFINITE);
            rayRotate.setAutoReverse(true);
            rayRotate.play();
            animations.add(rayRotate);
        }
    }

    private void createParticleEffect() {
        // 创建漂浮的小粒子
        for (int i = 0; i < 15; i++) {
            Circle particle = new Circle(1 + Math.random() * 2);
            particle.setFill(Color.rgb(255, 255, 255, 0.4 + Math.random() * 0.4));
            particle.setLayoutX(Math.random() * 800);
            particle.setLayoutY(Math.random() * 600);

            mainPane.getChildren().add(particle);

            // 粒子漂浮动画
            Timeline particleFloat = new Timeline(
                new KeyFrame(Duration.ZERO,
                    new KeyValue(particle.layoutXProperty(), particle.getLayoutX()),
                    new KeyValue(particle.layoutYProperty(), particle.getLayoutY()),
                    new KeyValue(particle.opacityProperty(), 0)
                ),
                new KeyFrame(Duration.seconds(2),
                    new KeyValue(particle.opacityProperty(), 1)
                ),
                new KeyFrame(Duration.seconds(10),
                    new KeyValue(particle.layoutXProperty(), particle.getLayoutX() + (Math.random() - 0.5) * 100),
                    new KeyValue(particle.layoutYProperty(), particle.getLayoutY() - 50),
                    new KeyValue(particle.opacityProperty(), 0)
                )
            );
            particleFloat.setDelay(Duration.millis(Math.random() * 5000));
            particleFloat.setCycleCount(Timeline.INDEFINITE);
            particleFloat.play();
            animations.add(particleFloat);
        }
    }

    private void startEnhancedEntranceAnimations() {
        // 主面板淡入
        mainPane.setOpacity(0);
        animationManager.fadeIn(mainPane, Duration.seconds(1.5), null);

        // 标题动画
        if (gameTitle != null) {
            animationManager.slideIn(gameTitle, Duration.seconds(1), -50, null);
        }
        if (gameSubtitle != null) {
            animationManager.slideIn(gameSubtitle, Duration.seconds(1.2), -30, null);
        }

        // 按钮容器动画
        if (buttonContainer != null) {
            animationManager.scaleIn(buttonContainer, Duration.seconds(1.5), null);
        }

        // 音乐按钮动画
        animationManager.scaleIn(musicButton, Duration.seconds(1.8), () -> {
            if (isMusicPlaying) {
                startMusicRotation();
            }
        });
    }

    private void createPageTransition(Runnable onComplete) {
        stopAllAnimations();
        animationManager.fadeOut(mainPane, Duration.millis(500), () -> {
            stopMusic();
            onComplete.run();
        });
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