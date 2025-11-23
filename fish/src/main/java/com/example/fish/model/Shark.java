package com.example.fish.model;

import com.example.fish.util.FishResource;

public class Shark extends Fish{
    public Shark(FishResource resource, double speed, FishType type){
        super(resource, speed, type);
    }

    // For backward compatibility - defaults to SHARK_NORMAL
    public Shark(FishResource resource, double speed){
        this(resource, speed, FishType.SHARK_NORMAL);
    }

    @Override
    public void move(){
        fishView.setTranslateX(fishView.getTranslateX()+speed);
        fishView.setTranslateY(fishView.getTranslateY()+(Math.random()*4-2));

        // Don't reverse direction - let the shark swim through naturally
        // The GameController will remove it when it goes out of bounds
        if(fishView.getTranslateY()>550||fishView.getTranslateY()<50){
            fishView.setTranslateY(Math.max(50,Math.min(550,fishView.getTranslateY())));
        }
    }

    @Override
    public int getScore() {
        return super.getScore();
    }
}