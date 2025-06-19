package com.example.fish.util;

import javafx.animation.*;
import javafx.scene.Node;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.effect.Glow;
import javafx.util.Duration;

public class UIAnimationManager {
    private static UIAnimationManager instance;
    
    private UIAnimationManager() {}
    
    public static UIAnimationManager getInstance() {
        if (instance == null) {
            instance = new UIAnimationManager();
        }
        return instance;
    }
    
    // 淡入动画
    public void fadeIn(Node node, Duration duration, Runnable onFinished) {
        FadeTransition fade = new FadeTransition(duration, node);
        fade.setFromValue(0.0);
        fade.setToValue(1.0);
        if (onFinished != null) {
            fade.setOnFinished(e -> onFinished.run());
        }
        fade.play();
    }
    
    // 淡出动画
    public void fadeOut(Node node, Duration duration, Runnable onFinished) {
        FadeTransition fade = new FadeTransition(duration, node);
        fade.setFromValue(1.0);
        fade.setToValue(0.0);
        if (onFinished != null) {
            fade.setOnFinished(e -> onFinished.run());
        }
        fade.play();
    }
    
    // 滑入动画
    public void slideIn(Node node, Duration duration, double fromY, Runnable onFinished) {
        TranslateTransition slide = new TranslateTransition(duration, node);
        slide.setFromY(fromY);
        slide.setToY(0);
        
        FadeTransition fade = new FadeTransition(duration, node);
        fade.setFromValue(0.0);
        fade.setToValue(1.0);
        
        ParallelTransition parallel = new ParallelTransition(slide, fade);
        if (onFinished != null) {
            parallel.setOnFinished(e -> onFinished.run());
        }
        parallel.play();
    }
    
    // 缩放动画
    public void scaleIn(Node node, Duration duration, Runnable onFinished) {
        ScaleTransition scale = new ScaleTransition(duration, node);
        scale.setFromX(0.8);
        scale.setFromY(0.8);
        scale.setToX(1.0);
        scale.setToY(1.0);
        
        FadeTransition fade = new FadeTransition(duration, node);
        fade.setFromValue(0.0);
        fade.setToValue(1.0);
        
        ParallelTransition parallel = new ParallelTransition(scale, fade);
        if (onFinished != null) {
            parallel.setOnFinished(e -> onFinished.run());
        }
        parallel.play();
    }
    
    // 按钮点击动画
    public void buttonClick(Node button) {
        ScaleTransition scaleDown = new ScaleTransition(Duration.millis(100), button);
        scaleDown.setToX(0.95);
        scaleDown.setToY(0.95);
        
        ScaleTransition scaleUp = new ScaleTransition(Duration.millis(100), button);
        scaleUp.setToX(1.0);
        scaleUp.setToY(1.0);
        
        SequentialTransition sequence = new SequentialTransition(scaleDown, scaleUp);
        sequence.play();
    }
    
    // 悬浮效果
    public void hoverEffect(Node node, boolean isHovering) {
        ScaleTransition scale = new ScaleTransition(Duration.millis(200), node);
        if (isHovering) {
            scale.setToX(1.05);
            scale.setToY(1.05);
        } else {
            scale.setToX(1.0);
            scale.setToY(1.0);
        }
        scale.play();
    }
    
    // 脉冲动画
    public void pulse(Node node, Duration duration) {
        ScaleTransition scaleUp = new ScaleTransition(duration.divide(2), node);
        scaleUp.setToX(1.1);
        scaleUp.setToY(1.1);
        
        ScaleTransition scaleDown = new ScaleTransition(duration.divide(2), node);
        scaleDown.setToX(1.0);
        scaleDown.setToY(1.0);
        
        SequentialTransition pulse = new SequentialTransition(scaleUp, scaleDown);
        pulse.setCycleCount(Timeline.INDEFINITE);
        pulse.play();
    }
    
    // 发光效果
    public void glowEffect(Node node, boolean enable) {
        if (enable) {
            Glow glow = new Glow(0.8);
            node.setEffect(glow);
        } else {
            node.setEffect(null);
        }
    }
    
    // 模糊效果
    public void blurEffect(Node node, double radius) {
        if (radius > 0) {
            GaussianBlur blur = new GaussianBlur(radius);
            node.setEffect(blur);
        } else {
            node.setEffect(null);
        }
    }
    
    // 页面转场动画
    public void pageTransition(Node oldPage, Node newPage, Duration duration, Runnable onFinished) {
        // 旧页面淡出
        FadeTransition fadeOut = new FadeTransition(duration.divide(2), oldPage);
        fadeOut.setToValue(0.0);
        
        // 新页面淡入
        FadeTransition fadeIn = new FadeTransition(duration.divide(2), newPage);
        fadeIn.setFromValue(0.0);
        fadeIn.setToValue(1.0);
        
        SequentialTransition transition = new SequentialTransition(fadeOut, fadeIn);
        if (onFinished != null) {
            transition.setOnFinished(e -> onFinished.run());
        }
        transition.play();
    }
    
    // 数字滚动动画
    public void numberRoll(javafx.scene.control.Label label, int fromValue, int toValue, Duration duration) {
        Timeline timeline = new Timeline();
        int difference = toValue - fromValue;
        
        for (int i = 0; i <= 20; i++) {
            int currentValue = fromValue + (difference * i / 20);
            KeyFrame keyFrame = new KeyFrame(
                duration.multiply(i / 20.0),
                e -> label.setText(String.valueOf(currentValue))
            );
            timeline.getKeyFrames().add(keyFrame);
        }
        
        timeline.play();
    }
    
    // 震动效果
    public void shake(Node node, Duration duration) {
        TranslateTransition shake = new TranslateTransition(Duration.millis(50), node);
        shake.setFromX(0);
        shake.setToX(5);
        shake.setCycleCount(6);
        shake.setAutoReverse(true);
        shake.play();
    }
}