package com.example.fish.util;

import javafx.animation.AnimationTimer;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.effect.BlendMode;
import javafx.scene.image.Image;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;

public class WaterEffect {
    private Pane parentPane;
    private Canvas canvas;
    private GraphicsContext gc;
    private Image backgroundImage;
    private AnimationTimer animationTimer;
    private double waveTime=0;
    private double waveSpeed=0.15;
    private double waveAmlitude=15;
    private double waveFrequency=0.08;

    public WaterEffect(Pane parentPane,Image backgroundImage){
        this.parentPane=parentPane;
        this.backgroundImage=backgroundImage;
        initCanvas();
    }

    public void initCanvas(){
        canvas=new Canvas(parentPane.getPrefWidth(),parentPane.getPrefHeight());
        gc=canvas.getGraphicsContext2D();
        parentPane.getChildren().add(0,canvas);

        parentPane.widthProperty().addListener((obs,oldVal,newVal)->
                canvas.setWidth(newVal.doubleValue()));
        parentPane.heightProperty().addListener((obs,oldVal,newVal)->
                canvas.setHeight(newVal.doubleValue()));
    }

    public void startEffect(){
        if(animationTimer!=null){
            animationTimer.stop();
        }

        animationTimer=new AnimationTimer() {
            @Override
            public void handle(long l) {
                waveTime+=waveSpeed;
                renderWaterEffect();
            }
        };
        animationTimer.start();
    }
    private void renderWaterEffect(){
        double width= canvas.getWidth();
        double height=canvas.getHeight();
        gc.clearRect(0,0,width,height);
        gc.drawImage(backgroundImage,0,0,width,height);
        for(int i=0;i<height;i+=10){
            double y=i+Math.sin(waveTime*waveFrequency+i*0.1)*waveAmlitude+Math.sin(waveTime*waveFrequency*0.5+i*0.2)*waveAmlitude*0.5;
            gc.setStroke(Color.rgb(51,153,255,0.2));
            gc.setLineWidth(2);
            gc.strokeLine(0,y,width,y);
        }
    }

    public void stopEffect(){
        if(animationTimer!=null){
            animationTimer.stop();
        }

        if(parentPane.getChildren().contains(canvas)){
            parentPane.getChildren().remove(canvas);
        }
    }
}
