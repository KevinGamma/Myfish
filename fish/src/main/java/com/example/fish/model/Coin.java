package com.example.fish.model;

import javafx.animation.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.shape.MoveTo;
import javafx.scene.shape.Path;
import javafx.scene.shape.QuadCurveTo;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;

public class Coin {
    private ImageView coinView;
    private boolean isGold;
    private List<Image> animationFrames;
    private int currentFrame = 0;
    private AnimationTimer animationTimer;
    private long lastFrameTime = 0;
    private long frameInterval = 50_000_000L;
    private boolean isCollected = false;

    public Coin(boolean isGold, double x, double y) {
        this.isGold = isGold;
        loadAnimationFrames();

        coinView = new ImageView(animationFrames.get(0));
        coinView.setFitWidth(30);
        coinView.setFitHeight(30);
        coinView.setTranslateX(x);
        coinView.setTranslateY(y);
        startAnimation();
    }

    private void loadAnimationFrames() {
        animationFrames = new ArrayList<>();
        String prefix = isGold ? "coinAni2-" : "coinAni1-";
        String basePath = isGold ? "/com/example/fish/images/coinAni-2/" : "/com/example/fish/images/coinAni-1/";
        for (int i = 1; i <= 10; i++) {
            String path = basePath + prefix + i + ".png";
            try {
                Image frame = new Image(getClass().getResourceAsStream(path));
                animationFrames.add(frame);
            } catch (Exception e) {
                System.err.println("无法加载硬币图片: " + path);
                e.printStackTrace();
            }
        }
    }

    private void startAnimation() {
        animationTimer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (now - lastFrameTime > frameInterval) {
                    updateFrame();
                    lastFrameTime = now;
                }
            }
        };
        animationTimer.start();
    }

    private void updateFrame() {
        if (animationFrames.isEmpty()) return;

        currentFrame = (currentFrame + 1) % animationFrames.size();
        coinView.setImage(animationFrames.get(currentFrame));
    }

    public void addToPane(Pane pane) {
        if (!pane.getChildren().contains(coinView)) {
            pane.getChildren().add(coinView);
        }
    }

    public void removeFromPane(Pane pane) {
        pane.getChildren().remove(coinView);
    }

    public void moveToScoreArea(Pane pane, double targetX, double targetY, Runnable onCollected) {
        if (isCollected) return;
        double startX = coinView.getTranslateX();
        double startY = coinView.getTranslateY();
        double controlX = startX + (targetX - startX) * 0.5;
        double controlY = startY - 100;
        Path path = new Path();
        path.getElements().add(new MoveTo(startX, startY));
        path.getElements().add(new QuadCurveTo(controlX, controlY, targetX, targetY));

        PathTransition pathTransition = new PathTransition(Duration.millis(800), path, coinView);
        ScaleTransition scaleTransition = new ScaleTransition(Duration.millis(800), coinView);
        scaleTransition.setFromX(1.0);
        scaleTransition.setFromY(1.0);
        scaleTransition.setToX(0.3);
        scaleTransition.setToY(0.3);
        ParallelTransition parallelTransition = new ParallelTransition(pathTransition, scaleTransition);
        parallelTransition.setOnFinished(e -> {
            isCollected = true;
            if (animationTimer != null) {
                animationTimer.stop();
            }
            removeFromPane(pane);
            if (onCollected != null) {
                onCollected.run();
            }
        });
        parallelTransition.play();
    }

    public boolean isGold() {
        return isGold;
    }

    public ImageView getView() {
        return coinView;
    }
}