package com.example.fish.model;

import com.example.fish.util.FishResource;

public class Shark extends Fish{
    public Shark(FishResource resource, double speed){
        super(resource,speed, FishType.SHARK);
    }

    @Override
    public void move(){
        fishView.setTranslateX(fishView.getTranslateX()+speed);
        fishView.setTranslateY(fishView.getTranslateY()+(Math.random()*4-2));

        if(fishView.getTranslateX()>800||fishView.getTranslateX()<0){
            speed=-speed;
            fishView.setScaleX(-fishView.getScaleX());
        }
        if(fishView.getTranslateY()>550||fishView.getTranslateY()<50){
            fishView.setTranslateY(Math.max(50,Math.min(550,fishView.getTranslateY())));
        }
    }

    @Override
    public int getScore() {
        return 50;
    }

    @Override
    public boolean canBeCaught(double x,double y){
        return fishView.contains(x,y)&&Math.random()<0.3;
    }
}
