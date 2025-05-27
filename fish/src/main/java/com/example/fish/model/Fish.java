package com.example.fish.model;

import com.example.fish.util.FishResource;
import javafx.animation.AnimationTimer;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;

public abstract class Fish {
    public ImageView fishView;
    public double speed;
    public  boolean isCaught=false;
    public FishType type;
    public FishResource resource;
    public AnimationTimer animationTimer;
    public long lastUpdateTime=0;
    public long animationInterval=150_000_000L;
    public int currentPose=1;

    public enum FishType{
        NORMAL,SHARK,SPECIAL
    }

    public Fish(FishResource resource,double speed,FishType type){
        this.resource=resource;
        this.speed=speed;
        this.type=type;

        System.out.println("创建鱼: " + type + ", 资源: " + resource.getFishType() + "-" + resource.getVariant());

        fishView=new ImageView(resource.getPose(1));
        fishView.setPreserveRatio(true);
        fishView.setFitWidth(fishView.getImage().getWidth()*0.7);

        if (fishView.getImage() == null) {
            System.err.println("警告: 鱼的图片未加载成功!");
        } else {
            System.out.println("鱼的初始尺寸: " + fishView.getImage().getWidth() + "x" + fishView.getImage().getHeight());
        }

        startAnimation();
        startAnimation();
    }

    private void startAnimation(){
        animationTimer=new AnimationTimer() {
            @Override
            public void handle(long now) {
                if(now-lastUpdateTime>animationInterval){
                    updateAnimation();
                    lastUpdateTime=now;
                }
            }
        };
        animationTimer.start();
    }

    private void updateAnimation(){
        currentPose=(currentPose%resource.getTotalPoses())+1;
        fishView.setImage(resource.getPose(currentPose));
    }

    public ImageView getView(){
        return fishView;
    }

    public double getSpeed(){
        return speed;
    }

    public void setSpeed(double speed){
        this.speed=speed;
    }

    public void setCaught(boolean caught){
        this.isCaught=true;
    }

    public void removeFromPane(Pane gamePane){
        if(gamePane.getChildren().contains(fishView)){
            gamePane.getChildren().remove(fishView);
        }
    }

    public void addToPane(Pane gamePane){
        if(!gamePane.getChildren().contains(fishView)){
            gamePane.getChildren().add(fishView);
        }
    }

    public abstract void move();
    public abstract int getScore();
    public abstract boolean canBeCaught(double x,double y);

}
