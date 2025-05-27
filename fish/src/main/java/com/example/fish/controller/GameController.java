package com.example.fish.controller;

import com.example.fish.model.Fish;
import com.example.fish.util.FishFactory;
import com.example.fish.util.FishResource;
import com.example.fish.util.FishResourceManager;
import com.example.fish.util.WaterEffect;
import javafx.animation.AnimationTimer;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;
import javafx.scene.input.MouseEvent;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class GameController {
    private WaterEffect waterEffect;

    private static final int MIN_SCHOOL_SIZE = 3;   // 鱼群最小数量
    private static final int MAX_SCHOOL_SIZE = 5;   // 鱼群最大数量
    private static final double POSITION_OFFSET = 50.0; // 鱼群内位置偏移范围（像素）
    private static final double SPEED_VARIATION = 0.3; // 速度波动比例（如0.3表示±30%）

    @FXML
    private Pane gamePane;

    @FXML
    private Label scoreLabel;

    @FXML
    private ImageView playerNet;

    private List<Fish> fishList=new ArrayList<>();
    private long lastFishTime=0;
    private long fishSpawnInterval=2_000_000_000L;
    private int score=0;
    private AnimationTimer gameLoop;

    @FXML
    private Button GametoMainButton;

    @FXML
    protected void onGametoMainButtonClick(ActionEvent event)throws IOException {
        backgroundController.getInstance().stopEffect();
        Stage stage = (Stage) GametoMainButton.getScene().getWindow();
        FXMLLoader fxmlLoader=new FXMLLoader(getClass().getResource("/com/example/fish/views/hello-view.fxml"));
        Scene scene=new Scene(fxmlLoader.load());

        HelloController controller=fxmlLoader.getController();
        controller.initMainBackground();
        stage.setScene(scene);
    }

    @FXML
    public void initGameBackground(){
        backgroundController.getInstance().loadGameBackground(getClass().getResource("/com/example/fish/images/game-background-1.jpg").toExternalForm());
        backgroundController.getInstance().applyWaterEffect(gamePane);
    }

    @FXML
    private void initialize(){
        Image backImage=new Image(getClass().getResourceAsStream("/com/example/fish/images/backtoMain.png"));
        ImageView imageView=new ImageView(backImage);
        imageView.setFitWidth(30);
        imageView.setFitHeight(30);
        GametoMainButton.setGraphic(imageView);

        FishResourceManager.getInstance().preloadAllResources();
        FishResourceManager.getInstance().printLoadedResources(); // 打印加载的资源

        playerNet.setFitWidth(100);
        playerNet.setFitHeight(100);
        playerNet.setVisible(true);

        gamePane.setOnMouseMoved(this::handleMouseMove);
        gamePane.setOnMouseClicked(this::handleMouseClick);

        GametoMainButton.setOnAction(event -> {
            System.out.println("退出按钮被点击！");
            try {
                onGametoMainButtonClick(event);
            } catch (IOException e) {
                e.printStackTrace();
            }
        });

        startGameLoop();
    }

    private void handleMouseMove(MouseEvent event){
        playerNet.setTranslateX(event.getX()-playerNet.getFitWidth()/2);
        playerNet.setTranslateY(event.getY()-playerNet.getFitHeight()/2);
    }

    private void handleMouseClick(MouseEvent event){
        double mouseX=event.getX();
        double mouseY= event.getY();

        for(Fish fish: new ArrayList<>(fishList)){
            if(fish.getView().contains(mouseX,mouseY)&&!fish.isCaught){
                fish.setCaught(true);
                fish.removeFromPane(gamePane);
                score+=fish.getScore();
                updateScore();
                break;
            }
        }
    }

    private void startGameLoop(){
        gameLoop=new AnimationTimer() {
            @Override
            public void handle(long now) {
                if(now-lastFishTime>fishSpawnInterval){
                    double num=Math.random();
                    spawnFish();
                    spawnFishSchool();
                    spawnFish();
                    spawnFishSchool();
                    spawnFish();
                    lastFishTime=now;
                }
                for(Fish fish: new ArrayList<>(fishList)){
                    fish.move();
                    if(isFishOutofBounds(fish)){
                        fish.removeFromPane(gamePane);
                        fishList.remove(fish);
                    }
                }
            }
        };
        gameLoop.start();
    }


    private void spawnFishSchool() {
        int schoolSize = MIN_SCHOOL_SIZE + (int) (Math.random() * (MAX_SCHOOL_SIZE - MIN_SCHOOL_SIZE + 1)); // 随机鱼群大小
        boolean schoolDirection = Math.random() < 0.5; // 鱼群整体方向：true=向右，false=向左

        // 计算鱼群中心点（水平方向在屏幕外，垂直方向随机）
        double centerX = schoolDirection ? -100 : gamePane.getWidth() + 100; // 中心点在屏幕左侧或右侧外
        double centerY = Math.random() * gamePane.getHeight();

        for (int i = 0; i < schoolSize; i++) {
            Fish fish = FishFactory.createRandomFish();
            if (fish == null) continue;

            // 计算鱼在鱼群内的随机偏移量
            double offsetX = (Math.random() - 0.5) * POSITION_OFFSET; // -50 到 +50 像素
            double offsetY = (Math.random() - 0.5) * POSITION_OFFSET;

            // 鱼的初始位置 = 中心点 + 偏移量
            double startX = centerX + offsetX;
            double startY = centerY + offsetY;

            // 调整方向和速度（鱼群整体方向一致，个体速度随机波动）
            fish.getView().setScaleX(schoolDirection ? 1 : -1); // 统一朝向
            double baseSpeed = fish.getSpeed();
            double actualSpeed = baseSpeed * (1 + (Math.random() - 0.5) * 2 * SPEED_VARIATION); // 速度波动±30%
            fish.setSpeed(schoolDirection ? actualSpeed : -actualSpeed);

            // 确保鱼完全在屏幕外开始移动
            if (schoolDirection) {
                startX = Math.min(startX, -fish.getView().getBoundsInLocal().getWidth()); // 左侧鱼群
            } else {
                startX = Math.max(startX, gamePane.getWidth()); // 右侧鱼群
            }

            fish.getView().setTranslateX(startX);
            fish.getView().setTranslateY(startY);
            fish.addToPane(gamePane);
            fishList.add(fish);

            System.out.println("鱼群成员生成: 方向=" + (schoolDirection ? "右" : "左") +
                    ", 位置: (" + startX + ", " + startY + ")" +
                    ", 速度: " + fish.getSpeed());
        }
    }
    private void spawnFish(){
        Fish fish= FishFactory.createRandomFish();
        if(fish==null){
            System.out.println("无法创建鱼对象，可能是资源加载失败");
            return;
        }

        // 随机决定鱼的方向（true=向右移动，false=向左移动）
        boolean movingRight = Math.random() < 0.5;

        double screenWidth = gamePane.getWidth();
        double screenHeight = gamePane.getHeight();

        // 获取鱼的实际尺寸
        double fishWidth = fish.getView().getBoundsInLocal().getWidth();
        double fishHeight = fish.getView().getBoundsInLocal().getHeight();

        // 随机生成垂直位置
        double startY = Math.random() * (screenHeight - fishHeight);


        // 设置鱼的初始位置和方向
        if (movingRight) {
            // 从左侧进入，向右移动
            double startX = -fishWidth; // 完全在屏幕左侧外部
            fish.getView().setTranslateX(startX);
            fish.getView().setTranslateY(startY);
            fish.getView().setScaleX(1); // 确保鱼面朝右
            fish.setSpeed(Math.abs(fish.getSpeed())); // 确保速度为正
        } else {
            // 从右侧进入，向左移动
            double startX = screenWidth; // 完全在屏幕右侧外部
            fish.getView().setTranslateX(startX);
            fish.getView().setTranslateY(startY);
            fish.getView().setScaleX(-1); // 水平翻转鱼图像，使其面朝左
            fish.setSpeed(-Math.abs(fish.getSpeed())); // 确保速度为负
        }

        fish.addToPane(gamePane);
        fishList.add(fish);
        System.out.println("鱼已添加到场景: " + fish.type +
                ", 方向: " + (movingRight ? "右" : "左") +
                ", 位置: (" + fish.getView().getTranslateX() + ", " + fish.getView().getTranslateY() + ")" +
                ", 速度: " + fish.getSpeed() +
                ", 尺寸: " + fishWidth + "x" + fishHeight);

    }
    private void updateScore(){
        scoreLabel.setText(""+score);
    }
    private boolean isFishOutofBounds(Fish fish){
        ImageView view=fish.getView();
        double fishWidth = view.getBoundsInLocal().getWidth();
        double fishHeight = view.getBoundsInLocal().getHeight();

        return view.getTranslateX() > gamePane.getWidth() ||  // 完全移出右侧
                view.getTranslateX() + fishWidth < 0 ||       // 完全移出左侧
                view.getTranslateY() > gamePane.getHeight() || // 完全移出底部
                view.getTranslateY() + fishHeight < 0;        // 完全移出顶部
    }
}
