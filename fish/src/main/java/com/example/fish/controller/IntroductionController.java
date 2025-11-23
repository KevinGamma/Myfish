package com.example.fish.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class IntroductionController {

    @FXML
    private Button backButton;

    @FXML
    private BorderPane introductionPane;

    @FXML
    private VBox contentContainer;

    @FXML
    protected void onBackButtonClick(ActionEvent event) throws IOException {
        backgroundController.getInstance().stopEffect();
        Stage stage = (Stage) backButton.getScene().getWindow();
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/com/example/fish/views/hello-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load());

        HelloController controller = fxmlLoader.getController();
        controller.initMainBackground();
        stage.setScene(scene);
    }

    @FXML
    public void initGameBackground() {
        backgroundController.getInstance().loadGameBackground(getClass().getResource("/com/example/fish/images/game-background-2.jpg").toExternalForm());
        backgroundController.getInstance().applyWaterEffect(introductionPane);
    }

    public void initialize() {
        try {
            Image backImage = new Image(getClass().getResourceAsStream("/com/example/fish/images/backtoMain.png"));
            ImageView imageView = new ImageView(backImage);
            imageView.setFitWidth(32);
            imageView.setFitHeight(32);
            imageView.setPreserveRatio(true);
            imageView.setSmooth(true);
            backButton.setGraphic(imageView);
        } catch (Exception e) {
            Label backLabel = new Label("←");
            backLabel.setStyle("-fx-text-fill: white; -fx-font-size: 24px; -fx-font-weight: bold;");
            backButton.setGraphic(backLabel);
        }

        loadGameIntroduction();
        loadFishGallery();
    }

    private void loadGameIntroduction() {
        VBox introSection = new VBox(15);
        introSection.setStyle("-fx-background-color: rgba(0, 0, 0, 0.6); " +
                "-fx-background-radius: 15; " +
                "-fx-padding: 25;");

        Label titleLabel = new Label("🌊 海底捕手：深海探险");
        titleLabel.setFont(Font.font("Microsoft YaHei", FontWeight.BOLD, 28));
        titleLabel.setTextFill(Color.web("#00E5FF"));
        titleLabel.setStyle("-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.8), 3, 0.5, 1, 1);");

        StringBuilder introText = new StringBuilder();
        introText.append("欢迎来到《海底捕手》，一款刺激而轻松的捕鱼冒险游戏！\n\n");
        introText.append("在这片神秘的海域中，各种珍稀鱼类等待着勇敢的捕手。你将操控先进的捕鱼炮台，");
        introText.append("展示你的瞄准技巧，捕获海洋生物获取丰厚奖励。\n\n");

        Label introLabel = new Label(introText.toString());
        introLabel.setFont(Font.font("Microsoft YaHei", 16));
        introLabel.setTextFill(Color.WHITE);
        introLabel.setWrapText(true);
        introLabel.setMaxWidth(650);
        introLabel.setStyle("-fx-line-spacing: 3px;");

        Label featuresTitle = new Label("🎮 游戏特色");
        featuresTitle.setFont(Font.font("Microsoft YaHei", FontWeight.BOLD, 22));
        featuresTitle.setTextFill(Color.web("#FFD700"));
        featuresTitle.setStyle("-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.8), 3, 0.5, 1, 1); -fx-padding: 15 0 10 0;");

        VBox featuresBox = new VBox(8);
        featuresBox.setStyle("-fx-padding: 0 0 0 20;");

        String[] features = {
                "🐠 多样化海洋生物：从普通小鱼到凶猛鲨鱼，再到稀有的黄金鲨鱼",
                "⚡ 升级系统：使用捕获所得的金币升级你的炮台，大幅提升捕获概率，升级时能量全满",
                "🎯 概率捕获：每次射击都是一次挑战！炮台等级越高，捕获成功率越高",
                "💎 能量管理：每次射击都消耗能量，成功捕获鱼类可以回复能量",
                "🌊 梦幻水波效果：享受流动的海水动画，沉浸在海底世界的氛围中"
        };

        for (String feature : features) {
            Label featureLabel = new Label(feature);
            featureLabel.setFont(Font.font("Microsoft YaHei", 14));
            featureLabel.setTextFill(Color.web("#E8F5E8"));
            featureLabel.setWrapText(true);
            featureLabel.setMaxWidth(630);
            featuresBox.getChildren().add(featureLabel);
        }

        Label goalTitle = new Label("🏆 游戏目标");
        goalTitle.setFont(Font.font("Microsoft YaHei", FontWeight.BOLD, 22));
        goalTitle.setTextFill(Color.web("#FF6B35"));
        goalTitle.setStyle("-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.8), 3, 0.5, 1, 1); -fx-padding: 15 0 10 0;");

        StringBuilder goalText = new StringBuilder();
        goalText.append("瞄准、射击、捕获！积累高分并升级你的装备，成为最出色的海底捕手。\n\n");
        goalText.append("每种鱼都有不同的捕获难度和价值：\n");
        goalText.append("• 小型鱼（20分）：低级炮台捕获率70%，容易捕获，适合新手练习\n");
        goalText.append("• 中大型鱼（40分）：低级炮台捕获率25%，需要升级炮台才能有效捕获\n");
        goalText.append("• 蓝色鲨鱼（500分）：低级炮台捕获率15%，需要高级炮台和耐心\n");
        goalText.append("• 黄金鲨鱼（1500分）：低级炮台捕获率仅5%，是终极挑战！\n\n");
        goalText.append("升级炮台将大幅提升所有鱼类的捕获概率，并立即恢复能量至满值！\n");
        goalText.append("每次射击都有机会捕获，但需要运气和技巧的完美结合。\n\n");
        goalText.append("🚀 准备好你的炮台，深海冒险即将开始！");

        Label goalLabel = new Label(goalText.toString());
        goalLabel.setFont(Font.font("Microsoft YaHei", 16));
        goalLabel.setTextFill(Color.WHITE);
        goalLabel.setWrapText(true);
        goalLabel.setMaxWidth(650);
        goalLabel.setStyle("-fx-line-spacing: 3px;");

        Label controlTitle = new Label("🎮 操作指南");
        controlTitle.setFont(Font.font("Microsoft YaHei", FontWeight.BOLD, 22));
        controlTitle.setTextFill(Color.web("#4CAF50"));
        controlTitle.setStyle("-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.8), 3, 0.5, 1, 1); -fx-padding: 15 0 10 0;");

        VBox controlsBox = new VBox(8);
        controlsBox.setStyle("-fx-padding: 0 0 0 20;");

        String[] controls = {
                "🖱️ 鼠标移动：瞄准目标鱼类",
                "🖱️ 鼠标点击：发射捕鱼网",
                "💰 金币收集：自动收集捕获奖励"
        };

        for (String control : controls) {
            Label controlLabel = new Label(control);
            controlLabel.setFont(Font.font("Microsoft YaHei", 14));
            controlLabel.setTextFill(Color.web("#E8F5E8"));
            controlLabel.setWrapText(true);
            controlLabel.setMaxWidth(630);
            controlsBox.getChildren().add(controlLabel);
        }

        introSection.getChildren().addAll(
                titleLabel,
                introLabel,
                featuresTitle,
                featuresBox,
                goalTitle,
                goalLabel,
                controlTitle,
                controlsBox
        );

        contentContainer.getChildren().add(introSection);
    }
    private void loadFishGallery() {
        VBox gallerySection = new VBox(20);
        gallerySection.setStyle("-fx-background-color: rgba(0, 0, 0, 0.6); " +
                "-fx-background-radius: 15; " +
                "-fx-padding: 25;");

        Label galleryTitle = new Label("🐠鱼类图鉴");
        galleryTitle.setFont(Font.font("Microsoft YaHei", FontWeight.BOLD, 26));
        galleryTitle.setTextFill(Color.web("#4FC3F7"));
        galleryTitle.setStyle("-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.8), 3, 0.5, 1, 1);");

        FlowPane fishFlowPane = new FlowPane(15, 15);
        fishFlowPane.setMaxWidth(700);
        fishFlowPane.setPrefWrapLength(700);

        List<FishInfo> fishList = createFishList();
        for (FishInfo fish : fishList) {
            fishFlowPane.getChildren().add(createFishCard(fish));
        }

        gallerySection.getChildren().addAll(galleryTitle, fishFlowPane);
        contentContainer.getChildren().add(gallerySection);
    }

    private VBox createFishCard(FishInfo fish) {
        VBox card = new VBox(12);
        card.setMaxWidth(320);
        card.setPrefWidth(320);
        card.setStyle("-fx-background-color: rgba(255, 255, 255, 0.15);" +
                "-fx-padding: 18;" +
                "-fx-background-radius: 12;" +
                "-fx-border-color: rgba(255, 255, 255, 0.3);" +
                "-fx-border-width: 1;" +
                "-fx-border-radius: 12;" +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.4), 8, 0.3, 0, 3);");

        try {
            Image fishImage = new Image(getClass().getResourceAsStream(fish.getImagePath()));
            ImageView fishImageView = new ImageView(fishImage);
            fishImageView.setFitWidth(280);
            fishImageView.setFitHeight(140);
            fishImageView.setPreserveRatio(true);
            fishImageView.setSmooth(true);
            fishImageView.setStyle("-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 5, 0.3, 0, 2);");
            card.getChildren().add(fishImageView);
        } catch (Exception e) {
            Label placeholder = new Label("🐟");
            placeholder.setStyle("-fx-font-size: 60px; -fx-text-fill: white;");
            card.getChildren().add(placeholder);
        }

        Label nameLabel = new Label(fish.getName());
        nameLabel.setFont(Font.font("Microsoft YaHei", FontWeight.BOLD, 20));
        nameLabel.setTextFill(Color.web("#FFE082"));
        nameLabel.setStyle("-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.6), 2, 0.5, 1, 1);");

        Label descLabel = new Label(fish.getDescription());
        descLabel.setFont(Font.font("Microsoft YaHei", 14));
        descLabel.setTextFill(Color.web("#E0E0E0"));
        descLabel.setWrapText(true);
        descLabel.setMaxWidth(280);

        HBox statsBox = new HBox(15);

        Label scoreLabel = new Label("💰 " + fish.getScore() + " 分");
        scoreLabel.setFont(Font.font("Microsoft YaHei", FontWeight.BOLD, 14));
        scoreLabel.setTextFill(Color.web("#4CAF50"));

        Label energyLabel = new Label("⚡ " + fish.getEnergy());
        energyLabel.setFont(Font.font("Microsoft YaHei", FontWeight.BOLD, 14));
        energyLabel.setTextFill(Color.web("#FF9800"));

        statsBox.getChildren().addAll(scoreLabel, energyLabel);

        card.getChildren().addAll(nameLabel, descLabel, statsBox);
        return card;
    }

    private List<FishInfo> createFishList() {
        List<FishInfo> fishList = new ArrayList<>();

        fishList.add(new FishInfo(
                "金鱼",
                "/com/example/fish/images/fish1/1/fish1-1-1.png",
                "常见的小型鱼，游动缓慢，容易捕获。适合新手练习。",
                20,
                "基础捕获率: 70%"
        ));

        fishList.add(new FishInfo(
                "小丑鱼",
                "/com/example/fish/images/fish2/1/fish2-1-1.png",
                "色彩鲜艳的小型热带鱼，游动灵活，需要一定技巧捕获。",
                20,
                "基础捕获率: 70%"
        ));

        fishList.add(new FishInfo(
                "红色锦鲤",
                "/com/example/fish/images/fish3/1/fish3-1-1.png",
                "优雅的小型观赏鱼，游动优美，容易捕获。",
                20,
                "基础捕获率: 70%"
        ));

        fishList.add(new FishInfo(
                "黄鳍金枪鱼",
                "/com/example/fish/images/fish4/1/fish4-1-1.png",
                "小型海鱼，游速较快，需要精准瞄准。",
                20,
                "基础捕获率: 70%"
        ));

        fishList.add(new FishInfo(
                "河豚",
                "/com/example/fish/images/fish5/1/fish5-1-1.png",
                "圆滚滚的可爱小鱼，遇到危险会膨胀身体。",
                20,
                "基础捕获率: 70%"
        ));

        fishList.add(new FishInfo(
                "鹦鹉螺",
                "/com/example/fish/images/fish6/1/fish6-1-1.png",
                "古老的中型海洋生物，具有美丽的螺旋外壳，需要更强火力捕获。",
                40,
                "基础捕获率: 25%"
        ));

        fishList.add(new FishInfo(
                "水母",
                "/com/example/fish/images/fish7/1/fish7-1-1.png",
                "透明的中型海洋精灵，游动如梦如幻，捕获需要耐心和火力。",
                40,
                "基础捕获率: 25%"
        ));

        fishList.add(new FishInfo(
                "灯笼鱼",
                "/com/example/fish/images/fish8/1/fish8-1-1.png",
                "中型深海发光鱼类，头部有发光器官，价值较高。",
                40,
                "基础捕获率: 25%"
        ));

        fishList.add(new FishInfo(
                "魔鬼鱼",
                "/com/example/fish/images/fish9/1/fish9-1-1.png",
                "大型扁平鱼类，游动优雅，是海洋中的舞者，需要强力武器。",
                40,
                "基础捕获率: 25%"
        ));

        fishList.add(new FishInfo(
                "海龟",
                "/com/example/fish/images/fish10/1/fish10-1-1.png",
                "长寿的大型海洋爬行动物，游速缓慢但防御力强，回报丰厚。",
                40,
                "基础捕获率: 25%"
        ));

        fishList.add(new FishInfo(
                "蓝色鲨鱼",
                "/com/example/fish/images/shark1/1/shark1-1-1.png",
                "海洋霸主！速度极快，攻击力强，是最难捕获的目标之一。稀有且价值连城，值500分！",
                500,
                "基础捕获率: 15%"
        ));

        fishList.add(new FishInfo(
                "金色鲨鱼",
                "/com/example/fish/images/shark2/1/shark2-1-1.png",
                "传说中的黄金鲨鱼！极其稀有，价值连城的终极目标。捕获它可获得惊人的1500分大奖！",
                1500,
                "基础捕获率: 5%"
        ));

        return fishList;
    }

    private static class FishInfo {
        private String name;
        private String imagePath;
        private String description;
        private int score;
        private String energy;

        public FishInfo(String name, String imagePath, String description, int score, String energy) {
            this.name = name;
            this.imagePath = imagePath;
            this.description = description;
            this.score = score;
            this.energy = energy;
        }

        public String getName() { return name; }
        public String getImagePath() { return imagePath; }
        public String getDescription() { return description; }
        public int getScore() { return score; }
        public String getEnergy() { return energy; }
    }
}
