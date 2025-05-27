package com.example.fish.model;

import com.example.fish.util.FishResource;

public class NormalFish extends Fish{
    public NormalFish(FishResource resource,double speed){
        super(resource,speed,FishType.NORMAL);
    }

    @Override
    public void move(){
        fishView.setTranslateX(fishView.getTranslateX()+speed);
        fishView.setTranslateY(fishView.getTranslateY()+(Math.random()*2-1));

        if(fishView.getTranslateX()>800||fishView.getTranslateX()<0){
            speed=-speed;
            fishView.setScaleX(-fishView.getScaleX());
        }
    }

    @Override
    public int getScore() {
        String fishType= resource.getFishType();
        int typeNumber=Integer.parseInt(fishType.replaceAll("\\D+",""));
        return 10+(typeNumber*2);
    }

    @Override
    public boolean canBeCaught(double x,double y){
        return fishView.contains(x,y)&&Math.random()<0.7;
    }

}
