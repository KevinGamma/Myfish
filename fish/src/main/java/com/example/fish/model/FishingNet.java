package com.example.fish.model;

import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;

public class FishingNet {
    private ImageView netImageView;
    private double x;
    private double y;
    private double radius;
    private boolean active = true;

    public int getPower() {
        return power;
    }

    private int power;

    public FishingNet(Image netImage, double x, double y, int power) {
        this.x = x;
        this.y = y;
        this.power = power;
        this.radius = 50 + (power * 10);

        netImageView = new ImageView(netImage);
        netImageView.setFitWidth(radius * 2);
        netImageView.setFitHeight(radius * 2);
        netImageView.setTranslateX(x - radius);
        netImageView.setTranslateY(y - radius);
    }

    public void addToPane(Pane pane) {
        if (!pane.getChildren().contains(netImageView)) {
            pane.getChildren().add(netImageView);
            playAnimation(pane);
        }
    }

    public void playAnimation(Pane pane) {
        ScaleTransition scaleTransition = new ScaleTransition(Duration.millis(300), netImageView);
        scaleTransition.setFromX(0.2);
        scaleTransition.setFromY(0.2);
        scaleTransition.setToX(1.0);
        scaleTransition.setToY(1.0);
        FadeTransition fadeTransition = new FadeTransition(Duration.millis(700), netImageView);
        fadeTransition.setFromValue(1.0);
        fadeTransition.setToValue(0.0);
        fadeTransition.setDelay(Duration.millis(300));
        fadeTransition.setOnFinished(e -> {
            pane.getChildren().remove(netImageView);
            active = false;
        });
        scaleTransition.play();
        fadeTransition.play();
    }

    public boolean isActive() {
        return active;
    }


    public List<Fish> getFishInRange(List<Fish> fishes) {
        List<Fish> fishesInRange = new ArrayList<>();

        for (Fish fish : fishes) {
            if (isInRange(fish)) {
                fishesInRange.add(fish);
            }
        }

        return fishesInRange;
    }

    public boolean isInRange(Fish fish) {
        double fishCenterX = fish.getView().getTranslateX() + fish.getView().getFitWidth() / 2;
        // Use actual bounds height instead of getFitHeight() which may be 0 when preserveRatio is true
        double fishCenterY = fish.getView().getTranslateY() + fish.getView().getBoundsInLocal().getHeight() / 2;

        double distance = Math.sqrt(
                Math.pow(fishCenterX - x, 2) +
                        Math.pow(fishCenterY - y, 2)
        );

        return distance <= radius * 1.2;
    }

    public void removeFromPane(Pane pane) {
        if (pane.getChildren().contains(netImageView)) {
            pane.getChildren().remove(netImageView);
        }
    }


}
