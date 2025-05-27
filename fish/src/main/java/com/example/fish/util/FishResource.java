package com.example.fish.util;

import javafx.scene.image.Image;

import java.util.HashMap;
import java.util.Map;

public class FishResource {
    private String fishType;
    private int variant;
    private Map<Integer, Image> poses;

    public FishResource(String fishType,int variant){
        this.fishType=fishType;
        this.variant=variant;
        this.poses=new HashMap<>();
    }

    public void addPose(int poseId,Image image){
        poses.put(poseId,image);
    }

    public Image getPose(int poseId){
        return poses.get(poseId);
    }

    public String getFishType(){
        return fishType;
    }

    public int getVariant(){
        return variant;
    }

    public int getTotalPoses(){
        return poses.size();
    }

}
