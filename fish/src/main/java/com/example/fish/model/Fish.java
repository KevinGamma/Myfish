package com.example.fish.model;

import com.example.fish.util.FishResource;
import javafx.animation.AnimationTimer;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;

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

            double baseWidth = fishView.getImage().getWidth();
            double scaleFactor;
            double minWidth;

            switch (type) {
                case SHARK_SPECIAL:
                    scaleFactor = 0.9;
                    minWidth = 110;
                    break;
                case SHARK_NORMAL:
                    scaleFactor = 0.75;
                    minWidth = 90;
                    break;
                case NORMAL_BIG:
                    scaleFactor = 0.8;
                    minWidth = 80;
                    break;
                case NORMAL_SMALL:
                default:
                    scaleFactor = 0.6;
                    minWidth = 40;
                    break;
            }

            double targetWidth = Math.max(baseWidth * scaleFactor, minWidth);
            fishView.setFitWidth(targetWidth);

            System.out.println("鱼的初始尺寸: " + fishView.getImage().getWidth() + "x" + fishView.getImage().getHeight() +
                             " -> 缩放后: " + targetWidth + " (类型: " + type + ")");
        }
        initializeScore();

        startAnimation();
    }

    private void initializeScore() {
        switch (type) {
            case NORMAL_SMALL:
                this.score = 20;
                break;
            case NORMAL_BIG:
                this.score = 40;
                break;
            case SHARK_NORMAL:
                this.score = 500;
                break;
            case SHARK_SPECIAL:
                this.score = 1500;
                break;
        }
        System.out.println("鱼类型: " + type + ", 分数: " + score);
    }

    /**
     * Calculate capture probability based on fish type and cannon level
     * @param cannonLevel The level of the cannon (1-7)
     * @return Capture probability (0.0 to 1.0)
     */
    public double calculateCaptureChance(int cannonLevel) {
        // Base capture rates for each fish type with level 1 cannon
        double baseCaptureRate;

        switch (type) {
            case NORMAL_SMALL:
                baseCaptureRate = 0.70; // 70% base chance for small fish
                break;
            case NORMAL_BIG:
                baseCaptureRate = 0.25; // 25% base chance for big fish (reduced for better balance)
                break;
            case SHARK_NORMAL:
                baseCaptureRate = 0.15; // 15% base chance for normal shark
                break;
            case SHARK_SPECIAL:
                baseCaptureRate = 0.05; // 5% base chance for special shark
                break;
            default:
                baseCaptureRate = 0.50;
        }

        // Cannon level multiplier: each level adds a scaling bonus
        // Level 1: 1.0x, Level 2: 1.3x, Level 3: 1.6x, Level 4: 1.9x
        // Level 5: 2.2x, Level 6: 2.5x, Level 7: 2.8x
        double cannonMultiplier = 1.0 + ((cannonLevel - 1) * 0.3);

        // Calculate final probability
        double captureChance = baseCaptureRate * cannonMultiplier;

        // Cap at 95% to keep some challenge even at max level
        captureChance = Math.min(captureChance, 0.95);

        System.out.println("捕获概率计算: 鱼类型=" + type + ", 炮台等级=" + cannonLevel +
                         ", 基础概率=" + String.format("%.1f%%", baseCaptureRate * 100) +
                         ", 最终概率=" + String.format("%.1f%%", captureChance * 100));

        return captureChance;
    }

    /**
     * Try to capture the fish using probability check
     * @param cannonLevel The level of the cannon
     * @return true if fish was captured, false otherwise
     */
    public boolean tryCapture(int cannonLevel) {
        double captureChance = calculateCaptureChance(cannonLevel);
        double roll = Math.random();

        boolean captured = roll < captureChance;

        System.out.println("捕获尝试: 鱼类型=" + type + ", 掷骰=" + String.format("%.3f", roll) +
                         ", 需要<" + String.format("%.3f", captureChance) + ", 结果=" +
                         (captured ? "成功" : "失败"));

        if (captured) {
            setCaught(true);
        }

        return captured;
    }


    private void startAnimation() {
        animationTimer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (now - lastUpdateTime > animationInterval) {
                    updateAnimation();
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
        }
    }

    public void removeFromPane(Pane gamePane) {
        if (gamePane.getChildren().contains(fishView)) {
            gamePane.getChildren().remove(fishView);
        }
    }

    public void addToPane(Pane gamePane) {
        if (!gamePane.getChildren().contains(fishView)) {
            gamePane.getChildren().add(fishView);
        }
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public abstract void move();
}