package com.example.fish.controller;

import com.example.fish.util.WaterEffect;
import javafx.scene.image.Image;
import javafx.scene.layout.Background;
import javafx.scene.layout.Pane;
import javafx.scene.paint.ImagePattern;

public class backgroundController {
    private static backgroundController instance;
    private Image mainbackgroundImage;
    private Image gamebackgroundImage;
    private WaterEffect waterEffect;
    private Pane backgroundPane;

    private backgroundController(){}

    public static backgroundController getInstance(){
        if(instance==null){
            instance=new backgroundController();
        }
        return instance;
    }
    public void applyMainBackground(Pane pane){
        if(mainbackgroundImage!=null){
            pane.setStyle("-fx-background-image:url("+mainbackgroundImage.getUrl()+");"+"-fx-background-size:cover");
            this.backgroundPane=pane;
        }
    }

    public void loadMainBackground(String imagePath){
        mainbackgroundImage=new Image(imagePath);
    }
    public void loadGameBackground(String imagePath){
        gamebackgroundImage=new Image(imagePath);
    }

    public void applyWaterEffect(Pane pane){
        if(gamebackgroundImage!=null&&pane!=null){
            if(waterEffect==null){
                waterEffect=new WaterEffect(pane,gamebackgroundImage);
            }
            waterEffect.startEffect();
            this.backgroundPane=pane;
        }
        else{
            System.out.println("Game-loading failed");
        }
    }
    public void stopEffect(){
        if(waterEffect!=null){
            waterEffect.stopEffect();
            waterEffect=null;
        }
    }
}
