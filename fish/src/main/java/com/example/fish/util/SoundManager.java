package com.example.fish.util;

import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.util.Duration;

import java.net.URL;
import java.util.HashMap;
import java.util.Map;

public class SoundManager {
    private static SoundManager instance;
    private Map<String, Media> soundCache;
    private boolean soundEnabled = true;
    private double volume = 0.5;

    private SoundManager() {
        soundCache = new HashMap<>();
        loadSounds();
    }

    public static SoundManager getInstance() {
        if (instance == null) {
            instance = new SoundManager();
        }
        return instance;
    }

    private void loadSounds() {
        try {
            URL fireUrl = getClass().getResource("/com/example/fish/music/fire.mp3");
            if (fireUrl != null) {
                Media fireMedia = new Media(fireUrl.toExternalForm());
                soundCache.put("fire", fireMedia);
                System.out.println("开火音效加载成功");
            } else {
                System.err.println("开火音效文件未找到: /com/example/fish/music/fire.mp3");
            }
            URL coinUrl = getClass().getResource("/com/example/fish/music/coin.mp3");
            if (coinUrl != null) {
                Media coinMedia = new Media(coinUrl.toExternalForm());
                soundCache.put("coin", coinMedia);
                System.out.println("硬币音效加载成功");
            } else {
                System.err.println("硬币音效文件未找到: /com/example/fish/music/coin.mp3");
            }

        } catch (Exception e) {
            System.err.println("音效加载失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void playSound(String soundName) {
        if (!soundEnabled) return;

        try {
            Media media = soundCache.get(soundName);
            if (media != null) {
                MediaPlayer player = new MediaPlayer(media);
                player.setVolume(volume);

                player.setOnEndOfMedia(() -> {
                    player.dispose();
                });
                player.setOnError(() -> {
                    System.err.println("音效播放错误: " + player.getError().getMessage());
                    player.dispose();
                });

                player.play();
            } else {
                System.err.println("音效未找到: " + soundName);
            }
        } catch (Exception e) {
            System.err.println("播放音效时出错: " + e.getMessage());
        }
    }

    public void playFireSound() {
        playSound("fire");
    }

    public void playCoinSound() {
        playSound("coin");
    }

    public void setSoundEnabled(boolean enabled) {
        this.soundEnabled = enabled;
    }

    public boolean isSoundEnabled() {
        return soundEnabled;
    }

    public void setVolume(double volume) {
        this.volume = Math.max(0.0, Math.min(1.0, volume));
    }

    public double getVolume() {
        return volume;
    }

    public void preloadSounds() {
        for (String soundName : soundCache.keySet()) {
            try {
                Media media = soundCache.get(soundName);
                MediaPlayer testPlayer = new MediaPlayer(media);
                testPlayer.setVolume(0);
                testPlayer.play();
                testPlayer.seek(Duration.ZERO);
                testPlayer.stop();
                testPlayer.dispose();
            } catch (Exception e) {
                System.err.println("预加载音效失败: " + soundName);
            }
        }
    }
}