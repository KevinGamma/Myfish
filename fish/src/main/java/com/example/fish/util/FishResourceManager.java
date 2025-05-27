package com.example.fish.util;

import javafx.scene.image.Image;

import javax.management.relation.InvalidRelationTypeException;
import java.io.IOException;
import java.io.InputStream;
import java.net.JarURLConnection;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class FishResourceManager {
    private static FishResourceManager instance=new FishResourceManager();
    private Map<String, Map<Integer,FishResource>> resources=new HashMap<>();
    private Pattern Fish_pattern=Pattern.compile("(fish|shark)(\\d+)-(\\d+)-(\\d+)\\.png$");

    private FishResourceManager(){}

    public static FishResourceManager getInstance(){
        return instance;
    }
    public void loadResource(String imageName, Image image){
        String fileName=imageName.contains("/")? imageName.substring(imageName.lastIndexOf("/")+1):imageName;

        Matcher matcher=Fish_pattern.matcher(fileName+".png");
        if(matcher.matches()){
            String fishType=matcher.group(1)+matcher.group(2);
            int variant=Integer.parseInt(matcher.group(3));
            int pose= Integer.parseInt(matcher.group(4));

            resources.computeIfAbsent(fishType,k->new HashMap<>());

            Map<Integer,FishResource> variants=resources.get(fishType);
            variants.computeIfAbsent(variant,k->new FishResource(fishType,variant));

            variants.get(variant).addPose(pose,image);

            System.out.println("成功加载资源: " + fishType + ", 变种=" + variant + ", 姿态=" + pose);
        } else {
            System.err.println("无效的图片文件名: " + imageName + " (期望格式: fishX-Y-Z.png 或 sharkX-Y-Z.png)");
        }
    }

    public FishResource getRandomResource(String fishType){
        Map<Integer,FishResource> variants=resources.getOrDefault(fishType,new HashMap<>());
        if(variants.isEmpty()){
            return null;
        }
        Random random=new Random();
        List<Integer> variantsId=new ArrayList<>(variants.keySet());
        return variants.get(variantsId.get(random.nextInt(variantsId.size())));
    }

    public List<String> getALlFishTypes(){
        return new ArrayList<>(resources.keySet());
    }

    // 加载JAR包中的图片资源
    public void preloadAllResources() {
        try {
            URL resourceUrl = getClass().getResource("/com/example/fish/images");
            if (resourceUrl == null) {
                System.err.println("图片资源目录不存在: /com/example/fish/images");
                return;
            }

            if ("file".equals(resourceUrl.getProtocol())) {
                // 文件系统路径处理（保持不变）
                Path imagesPath = Paths.get(resourceUrl.toURI());
                Files.walk(imagesPath)
                        .filter(Files::isRegularFile)
                        .forEach(this::loadImageFile);
            }
            else if ("jar".equals(resourceUrl.getProtocol())) {
                // JAR包路径处理（修改为手动关闭资源）
                JarURLConnection conn = (JarURLConnection) resourceUrl.openConnection();
                JarFile jarFile = null;

                try {
                    jarFile = conn.getJarFile();
                    Enumeration<JarEntry> entries = jarFile.entries();

                    while (entries.hasMoreElements()) {
                        JarEntry entry = entries.nextElement();
                        if (entry.getName().startsWith("images/") && !entry.isDirectory()) {
                            loadImageResource(entry.getName());
                        }
                    }
                } finally {
                    // 手动关闭资源
                    if (jarFile != null) {
                        try {
                            jarFile.close();
                        } catch (IOException e) {
                            System.err.println("关闭JAR文件失败: " + e.getMessage());
                        }
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("加载图片资源时出错: " + e.getMessage());
            e.printStackTrace();
        }
    }
    // 加载文件系统中的图片（修改路径前缀）
    private void loadImageFile(Path filePath) {
        try {
            // 使用 Path 获取文件名（如 "fish1-1-1.png"）
            String fileName = filePath.getFileName().toString();
            System.out.println("处理文件: " + fileName);

            // 跳过非 PNG 文件
            if (!fileName.toLowerCase().endsWith(".png")) {
                System.out.println("跳过非 PNG 文件: " + fileName);
                return;
            }

            // 提取文件名（不含后缀）："fish1-1-1"
            String imageName = fileName.substring(0, fileName.length() - 4);

            // 加载图片
            Image image = new Image(filePath.toUri().toString());
            loadResource(imageName, image);
        } catch (Exception e) {
            System.err.println("加载文件失败: " + e.getMessage());
        }
    }

    // 加载JAR包中的图片（修改资源名解析）
    private void loadImageResource(String resourceName) {
        try {
            // resourceName 为 "com/example/fish/images/fish1/1/fish1-1-1.png"
            String fileName = resourceName.substring(resourceName.lastIndexOf("/") + 1); // 提取 "fish1-1-1.png"
            String imageName = fileName.substring(0, fileName.length() - 4); // "fish1-1-1"

            Image image = new Image(getClass().getResourceAsStream("/" + resourceName));
            loadResource(imageName, image);
        } catch (Exception e) {
            System.err.println("加载 JAR 资源失败: " + e.getMessage());
        }
    }

    public void printLoadedResources() {
        System.out.println("\n=== 已加载的鱼资源 ===");
        if (resources.isEmpty()) {
            System.out.println("警告：没有加载任何鱼资源！");
            return;
        }

        for (String fishType : resources.keySet()) {
            Map<Integer, FishResource> variants = resources.get(fishType);
            System.out.println("鱼类型: " + fishType);
            for (Integer variant : variants.keySet()) {
                FishResource resource = variants.get(variant);
                System.out.println("  变种 " + variant + ": " + resource.getTotalPoses() + " 个姿态");
            }
        }
    }

}
