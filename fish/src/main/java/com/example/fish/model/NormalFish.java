package com.example.fish.model;

import com.example.fish.util.FishResource;

public class NormalFish extends Fish{
    public NormalFish(FishResource resource, double speed){
        super(resource, speed, FishType.NORMAL_SMALL);
    }

    @Override
    public void move(){
        fishView.setTranslateX(fishView.getTranslateX()+speed);
        fishView.setTranslateY(fishView.getTranslateY()+(Math.random()*2-1));

        if(fishView.getTranslateX()>800||fishView.getTranslateX()<0){
            speed=-speed;
            fishView.setScaleX(-fishView.getScaleX());
        }
        updateHealthBarPosition();
    }

    @Override
    public int getScore() {
        return super.getScore();
    }
}