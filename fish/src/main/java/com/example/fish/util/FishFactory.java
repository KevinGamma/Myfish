package com.example.fish.util;

import com.example.fish.model.Fish;
import com.example.fish.model.NormalFish;
import com.example.fish.model.Shark;

import java.util.List;
import java.util.Random;

public class FishFactory {
    private static Random random=new Random();
    private static FishResourceManager resourceManager =FishResourceManager.getInstance();

    public static Fish createRandomFish(){
        List<String> fishTypes =resourceManager.getALlFishTypes();
        if(fishTypes.isEmpty()){
            return null;
        }
        boolean isShark=random.nextDouble()<0.1;

        List<String> filteredTypes= fishTypes.stream().filter(type->isShark ? type.startsWith("shark") : type.startsWith("fish")).toList();

        if(filteredTypes.isEmpty()){
            filteredTypes=fishTypes;
        }
        String fishType=filteredTypes.get(random.nextInt(filteredTypes.size()));

        FishResource resource=resourceManager.getRandomResource(fishType);
        if(resource==null){
            return null;
        }

        double speed;
        if(isShark){
            speed=(2+random.nextDouble()*3)/5;
        }
        else {
            speed=(1+random.nextDouble()*2)/5;
        }

        if(isShark){
            return new Shark(resource,speed);
        }
        else {
            return new NormalFish(resource,speed);
        }
    }
}
