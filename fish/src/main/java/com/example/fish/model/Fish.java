package com.example.fish.model;

import com.example.fish.util.FishResource;
import javafx.animation.AnimationTimer;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

public abstract class Fish {
    public ImageView fishView;
    public double speed;
    public boolean isCaught = false;
    public FishType type;
    public FishResource resource;
    public AnimationTimer animationTimer;
    public long lastUpdateTime = 0;
    public long animationInterval = 150_000_000L;
    public int currentPose = 1;
    protected int score;
    protected int maxHealth;
    protected int currentHealth;
    protected Rectangle healthBar;
    protected Rectangle healthBarBackground;
    protected boolean healthBarVisible = false;

    public enum FishType {
        NORMAL_SMALL,
        NORMAL_BIG,
        SHARK_NORMAL,
        SHARK_SPECIAL
    }

    public Fish(FishResource resource, double speed, FishType type) {
        this.resource = resource;
        this.speed = speed;
        this.type = type;

        System.out.println("创建鱼: " + type + ", 资源: " + resource.getFishType() + "-" + resource.getVariant());

        fishView = new ImageView(resource.getPose(1));

        if (fishView.getImage() == null) {
            System.err.println("警告: 鱼的图片未加载成功! 使用默认大小");
            fishView.setFitWidth(50);
            fishView.setFitHeight(30);
        } else {
            fishView.setPreserveRatio(true);
            fishView.setFitWidth(fishView.getImage().getWidth() * 0.7);
            System.out.println("鱼的初始尺寸: " + fishView.getImage().getWidth() + "x" + fishView.getImage().getHeight());
        }
        initializeScoreAndHealth();
        createHealthBar();

        startAnimation();
    }

    private void initializeScoreAndHealth() {
        switch (type) {
            case NORMAL_SMALL:
                this.maxHealth = 2;
                this.score = 20;
                break;
            case NORMAL_BIG:
                this.maxHealth = 4;
                this.score = 40;
                break;
            case SHARK_NORMAL:
                this.maxHealth = 8;
                this.score = 100;
                break;
            case SHARK_SPECIAL:
                this.maxHealth = 12;
                this.score = 200;
                break;
        }
        this.currentHealth = this.maxHealth;
        System.out.println("鱼类型: " + type + ", 血量: " + currentHealth + "/" + maxHealth + ", 分数: " + score);
    }

    private void createHealthBar() {
        double barWidth = Math.max(60, fishView.getFitWidth() * 0.8);
        double barHeight = 8;
        healthBarBackground = new Rectangle(barWidth, barHeight);
        healthBarBackground.setFill(Color.DARKGRAY);
        healthBarBackground.setStroke(Color.BLACK);
        healthBarBackground.setStrokeWidth(1);
        healthBar = new Rectangle(barWidth, barHeight);
        healthBar.setFill(Color.LIME);
        healthBar.setVisible(false);
        healthBarBackground.setVisible(false);

        updateHealthBar();
    }

    private void updateHealthBar() {
        if (healthBar == null || healthBarBackground == null) return;

        double healthPercentage = (double) currentHealth / maxHealth;
        double maxWidth = healthBarBackground.getWidth();
        healthBar.setWidth(maxWidth * healthPercentage);
        if (healthPercentage > 0.6) {
            healthBar.setFill(Color.LIME);
        } else if (healthPercentage > 0.3) {
            healthBar.setFill(Color.YELLOW);
        } else {
            healthBar.setFill(Color.RED);
        }
    }
    public boolean takeDamage(int damage) {
        currentHealth -= damage;
        if (currentHealth < 0) currentHealth = 0;
        healthBarVisible = true;

        updateHealthBar();
        updateHealthBarPosition();

        System.out.println("鱼受到 " + damage + " 点伤害，剩余血量: " + currentHealth + "/" + maxHealth);
        if (currentHealth <= 0) {
            setCaught(true);
            return true;
        }
        return false;
    }

    private void startAnimation() {
        animationTimer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (now - lastUpdateTime > animationInterval) {
                    updateAnimation();
                    updateHealthBarPosition();
                    lastUpdateTime = now;
                }
            }
        };
        animationTimer.start();
    }

    private void updateAnimation() {
        currentPose = (currentPose % resource.getTotalPoses()) + 1;
        fishView.setImage(resource.getPose(currentPose));
    }

    public ImageView getView() {
        return fishView;
    }

    public double getSpeed() {
        return speed;
    }

    public void setSpeed(double speed) {
        this.speed = speed;
    }

    public void setCaught(boolean caught) {
        this.isCaught = caught;
        if (caught) {
            if (animationTimer != null) {
                animationTimer.stop();
            }
            healthBarVisible = false;
            if (healthBar != null) healthBar.setVisible(false);
            if (healthBarBackground != null) healthBarBackground.setVisible(false);
        }
    }

    public void removeFromPane(Pane gamePane) {
        if (gamePane.getChildren().contains(fishView)) {
            gamePane.getChildren().remove(fishView);
        }
        if (healthBar != null && gamePane.getChildren().contains(healthBar)) {
            gamePane.getChildren().remove(healthBar);
        }
        if (healthBarBackground != null && gamePane.getChildren().contains(healthBarBackground)) {
            gamePane.getChildren().remove(healthBarBackground);
        }
    }

    public void addToPane(Pane gamePane) {
        if (!gamePane.getChildren().contains(fishView)) {
            gamePane.getChildren().add(fishView);
        }
        if (healthBarBackground != null && !gamePane.getChildren().contains(healthBarBackground)) {
            gamePane.getChildren().add(healthBarBackground);
        }
        if (healthBar != null && !gamePane.getChildren().contains(healthBar)) {
            gamePane.getChildren().add(healthBar);
        }
        updateHealthBarPosition();
    }
    public void updateHealthBarPosition() {
        if (healthBar == null || healthBarBackground == null) return;

        double fishX = fishView.getTranslateX();
        double fishY = fishView.getTranslateY();
        double fishWidth = fishView.getFitWidth();
        double barX = fishX + (fishWidth - healthBarBackground.getWidth()) / 2;
        double barY = fishY - 20;

        healthBarBackground.setTranslateX(barX);
        healthBarBackground.setTranslateY(barY);
        healthBar.setTranslateX(barX);
        healthBar.setTranslateY(barY);
        boolean shouldShow = healthBarVisible && !isCaught;
        healthBar.setVisible(shouldShow);
        healthBarBackground.setVisible(shouldShow);
    }
    public int getScore() {
        return score;
    }
    public void setScore(int score) {
        this.score = score;
    }
    public int getMaxHealth() {
        return maxHealth;
    }
    public int getCurrentHealth() {
        return currentHealth;
    }
    public abstract void move();
}