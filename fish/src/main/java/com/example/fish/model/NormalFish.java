package com.example.fish.model;

import com.example.fish.util.FishResource;

public class NormalFish extends Fish{
    public NormalFish(FishResource resource, double speed, FishType type){
        super(resource, speed, type);
    }

    // For backward compatibility - defaults to NORMAL_SMALL
    public NormalFish(FishResource resource, double speed){
        this(resource, speed, FishType.NORMAL_SMALL);
    }

    @Override
    public void move(){
        fishView.setTranslateX(fishView.getTranslateX()+speed);
        fishView.setTranslateY(fishView.getTranslateY()+(Math.random()*2-1));

        // Don't reverse direction - let the fish swim through naturally
        // The GameController will remove it when it goes out of bounds
    }

    @Override
    public int getScore() {
        return super.getScore();
    }
}