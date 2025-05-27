package com.example.fish.controller;

import com.example.fish.HelloApplication;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;

import java.io.IOException;

public class HelloController {
    @FXML
    private AnchorPane mainPane;

    @FXML
    private ImageView backgroundImageView;

    @FXML
    private Button toGameButton;

    @FXML
    protected void onToGameButtonClick(ActionEvent event) throws IOException {
        Stage stage=(Stage) toGameButton.getScene().getWindow();
        FXMLLoader fxmlLoader=new FXMLLoader(HelloApplication.class.getResource("/com/example/fish/views/game-view.fxml"));
        Parent gameloader=fxmlLoader.load();

        GameController gameController=fxmlLoader.getController();
        gameController.initGameBackground();

        Scene scene=new Scene(gameloader,800,600);
        stage.setScene(scene);
    }

    @FXML
    public void initMainBackground(){
        backgroundController.getInstance().loadGameBackground(getClass().getResource("/com/example/fish/images/game-background-1.jpg").toExternalForm());
    }

    @FXML
    public void initialize(){
        if(mainPane!=null){
            backgroundController.getInstance().loadMainBackground(getClass().getResource("/com/example/fish/images/game-background-1.jpg").toExternalForm());
            backgroundController.getInstance().applyMainBackground(mainPane);
        }
        else {
            System.out.println("MainPane is null");
        }
        Image backImage=new Image(getClass().getResourceAsStream("/com/example/fish/images/begin-game.png"));
        ImageView imageView=new ImageView(backImage);
        imageView.setFitWidth(30);
        imageView.setFitHeight(30);
        toGameButton.setGraphic(imageView);
    }
}