package com.example.fish.model;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;

public class Bullet {
    private ImageView bulletView;
    private double speed;

    public double getX() {
        return directionX;
    }

    public double getY() {
        return directionY;
    }

    private double directionX;
    private double directionY;
    private int power;
    private int damage;

    public Bullet(Image bulletImage, double startX, double startY, double targetX, double targetY, int power) {
        this.bulletView = new ImageView(bulletImage);
        double bulletSize = 20 + (power * 2);
        this.bulletView.setFitWidth(bulletSize);
        this.bulletView.setFitHeight(bulletSize);
        this.bulletView.setTranslateX(startX - bulletSize/2);
        this.bulletView.setTranslateY(startY - bulletSize/2);
        this.power = power;

        double length = Math.sqrt(Math.pow(targetX - startX, 2) + Math.pow(targetY - startY, 2));
        this.directionX = (targetX - startX) / length;
        this.directionY = (targetY - startY) / length;

        double angleDeg = Math.toDegrees(Math.atan2(targetY - startY, targetX - startX));
        this.bulletView.setRotate(angleDeg + 90);

        this.speed = 8.0 + (power * 0.5);
        this.damage = power;
    }

    public void move() {
        bulletView.setTranslateX(bulletView.getTranslateX() + directionX * speed);
        bulletView.setTranslateY(bulletView.getTranslateY() + directionY * speed);
    }

    public boolean isOutOfBounds(Pane pane) {
        return bulletView.getTranslateX() < 0 ||
                bulletView.getTranslateX() > pane.getWidth() ||
                bulletView.getTranslateY() < 0 ||
                bulletView.getTranslateY() > pane.getHeight();
    }

    public boolean intersects(Fish fish) {
        // Use position and dimensions for collision detection instead of visual bounds
        // This fixes issues with fish that have transparent areas (like turtles)
        double bulletX = bulletView.getTranslateX();
        double bulletY = bulletView.getTranslateY();
        double bulletW = bulletView.getFitWidth();
        double bulletH = bulletView.getFitHeight();

        double fishX = fish.getView().getTranslateX();
        double fishY = fish.getView().getTranslateY();
        double fishW = fish.getView().getFitWidth();
        // Use actual bounds height instead of getFitHeight() which may be 0 when preserveRatio is true
        double fishH = fish.getView().getBoundsInLocal().getHeight();

        // Rectangle intersection test
        return !(bulletX + bulletW < fishX ||
                 fishX + fishW < bulletX ||
                 bulletY + bulletH < fishY ||
                 fishY + fishH < bulletY);
    }

    public ImageView getView() {
        return bulletView;
    }

    public int getPower() {
        return power;
    }

    public void addToPane(Pane pane) {
        if (!pane.getChildren().contains(bulletView)) {
            pane.getChildren().add(bulletView);
        }
    }

    public void removeFromPane(Pane pane) {
        pane.getChildren().remove(bulletView);
    }

    public int getDamage() {
        return damage;
    }
}