package com.example.fish.util;

import javafx.animation.AnimationTimer;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.effect.BlendMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class WaterEffect {
    private Pane parentPane;
    private Canvas canvas;
    private GraphicsContext gc;
    private Image backgroundImage;
    private AnimationTimer animationTimer;
    private double waveTime = 0;
    private double waveSpeed = 0.08;
    private double waveAmplitude = 8;
    private double waveFrequency = 0.05;
    private Random random = new Random();

    private List<Bubble> bubbles = new ArrayList<>();
    private long lastBubbleSpawn = 0;
    private long bubbleSpawnInterval = 300_000_000L;

    private double causticTime = 0;
    private double causticSpeed = 0.03;

    public WaterEffect(Pane parentPane, Image backgroundImage) {
        this.parentPane = parentPane;
        this.backgroundImage = backgroundImage;
        initCanvas();
        initBubbles();
    }

    public void initCanvas() {
        canvas = new Canvas(parentPane.getPrefWidth(), parentPane.getPrefHeight());
        gc = canvas.getGraphicsContext2D();
        parentPane.getChildren().add(0, canvas);

        parentPane.widthProperty().addListener((obs, oldVal, newVal) ->
                canvas.setWidth(newVal.doubleValue()));
        parentPane.heightProperty().addListener((obs, oldVal, newVal) ->
                canvas.setHeight(newVal.doubleValue()));
    }

    private void initBubbles() {
        for (int i = 0; i < 15; i++) {
            bubbles.add(new Bubble(
                random.nextDouble() * parentPane.getPrefWidth(),
                random.nextDouble() * parentPane.getPrefHeight(),
                2 + random.nextDouble() * 4
            ));
        }
    }

    public void startEffect() {
        if (animationTimer != null) {
            animationTimer.stop();
        }

        animationTimer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                waveTime += waveSpeed;
                causticTime += causticSpeed;

                if (now - lastBubbleSpawn > bubbleSpawnInterval) {
                    spawnBubble();
                    lastBubbleSpawn = now;
                }

                updateBubbles();
                renderWaterEffect();
            }
        };
        animationTimer.start();
    }

    private void spawnBubble() {
        double width = canvas.getWidth();
        double height = canvas.getHeight();
        bubbles.add(new Bubble(
            random.nextDouble() * width,
            height + 20,
            2 + random.nextDouble() * 4
        ));
    }

    private void updateBubbles() {
        double height = canvas.getHeight();

        for (int i = bubbles.size() - 1; i >= 0; i--) {
            Bubble bubble = bubbles.get(i);
            bubble.update();

            if (bubble.y < -20) {
                bubbles.remove(i);
            }
        }

        while (bubbles.size() < 15) {
            spawnBubble();
        }
    }

    private void renderWaterEffect() {
        double width = canvas.getWidth();
        double height = canvas.getHeight();

        gc.clearRect(0, 0, width, height);
        gc.drawImage(backgroundImage, 0, 0, width, height);

        gc.setFill(Color.rgb(0, 50, 100, 0.08));
        gc.fillRect(0, 0, width, height);

        renderCaustics(width, height);

        renderWaves(width, height);

        renderBubbles();

        gc.setFill(Color.rgb(0, 30, 60, 0.15));
        gc.fillRect(0, height * 0.7, width, height * 0.3);
    }

    private void renderCaustics(double width, double height) {
        gc.setGlobalAlpha(0.15);
        gc.setStroke(Color.rgb(200, 230, 255, 0.6));
        gc.setLineWidth(1.5);

        for (int layer = 0; layer < 3; layer++) {
            double layerOffset = layer * 2.0;
            double layerSpeed = 1.0 + layer * 0.3;

            for (int x = 0; x < width; x += 40) {
                for (int y = 0; y < height; y += 40) {
                    double wave1 = Math.sin((causticTime * layerSpeed + x * 0.02 + y * 0.02 + layerOffset)) * 15;
                    double wave2 = Math.cos((causticTime * layerSpeed * 0.7 + x * 0.015 + y * 0.025 + layerOffset)) * 15;

                    double x1 = x + wave1;
                    double y1 = y + wave2;
                    double x2 = x + wave2;
                    double y2 = y + wave1;

                    gc.strokeLine(x1, y1, x2, y2);
                }
            }
        }

        gc.setGlobalAlpha(1.0);
    }

    private void renderWaves(double width, double height) {
        gc.setLineWidth(1.5);
        for (int i = 0; i < height; i += 15) {
            double depthFactor = i / height;

            double wave1 = Math.sin(waveTime * waveFrequency + i * 0.08) * waveAmplitude;
            double wave2 = Math.sin(waveTime * waveFrequency * 0.6 + i * 0.12) * waveAmplitude * 0.6;
            double wave3 = Math.cos(waveTime * waveFrequency * 1.4 + i * 0.05) * waveAmplitude * 0.3;

            double y = i + wave1 + wave2 + wave3;

            int blue = (int)(180 + 75 * depthFactor);
            int alpha = (int)(20 + 30 * depthFactor);
            gc.setStroke(Color.rgb(100, 180, blue, alpha / 255.0));
            gc.strokeLine(0, y, width, y);
        }

        gc.setLineWidth(1);
        for (int i = 0; i < height; i += 25) {
            double wave = Math.sin(waveTime * waveFrequency * 2 + i * 0.15) * waveAmplitude * 0.4;
            double y = i + wave;

            gc.setStroke(Color.rgb(150, 200, 255, 0.1));
            gc.strokeLine(0, y, width, y);
        }
    }

    private void renderBubbles() {
        gc.setGlobalAlpha(0.5);

        for (Bubble bubble : bubbles) {
            gc.setFill(Color.rgb(200, 230, 255, 0.3));
            gc.fillOval(bubble.x - bubble.size * 1.5, bubble.y - bubble.size * 1.5,
                       bubble.size * 3, bubble.size * 3);

            gc.setFill(Color.rgb(220, 240, 255, 0.6));
            gc.fillOval(bubble.x - bubble.size, bubble.y - bubble.size,
                       bubble.size * 2, bubble.size * 2);

            gc.setFill(Color.rgb(255, 255, 255, 0.8));
            gc.fillOval(bubble.x - bubble.size * 0.4, bubble.y - bubble.size * 0.4,
                       bubble.size * 0.6, bubble.size * 0.6);
        }

        gc.setGlobalAlpha(1.0);
    }

    public void stopEffect() {
        if (animationTimer != null) {
            animationTimer.stop();
        }

        if (parentPane.getChildren().contains(canvas)) {
            parentPane.getChildren().remove(canvas);
        }
    }

    private class Bubble {
        double x;
        double y;
        double size;
        double speedY;
        double wobbleSpeed;
        double wobbleAmount;
        double wobbleOffset;

        Bubble(double x, double y, double size) {
            this.x = x;
            this.y = y;
            this.size = size;
            this.speedY = 0.5 + random.nextDouble() * 1.0;
            this.wobbleSpeed = 0.02 + random.nextDouble() * 0.03;
            this.wobbleAmount = 0.5 + random.nextDouble() * 1.5;
            this.wobbleOffset = random.nextDouble() * Math.PI * 2;
        }

        void update() {
            y -= speedY;
            x += Math.sin(waveTime * wobbleSpeed + wobbleOffset) * wobbleAmount;
        }
    }
}
