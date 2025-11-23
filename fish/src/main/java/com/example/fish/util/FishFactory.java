package com.example.fish.util;

import com.example.fish.model.Fish;
import com.example.fish.model.NormalFish;
import com.example.fish.model.Shark;

import java.util.List;
import java.util.Random;

public class FishFactory {
    private static final Random random = new Random();
    private static final FishResourceManager resourceManager = FishResourceManager.getInstance();

    public static Fish createRandomFishByLevel(int cannonLevel) {
        List<String> fishTypes = resourceManager.getALlFishTypes();
        if (fishTypes.isEmpty()) {
            return null;
        }

        double specialSharkChance = 0.003 + (cannonLevel * 0.001);
        double normalSharkChance = 0.015 + (cannonLevel * 0.005);
        double bigFishChance = 0.30 + (cannonLevel * 0.045);

        double fishTypeRoll = random.nextDouble();
        boolean isSpecialShark = fishTypeRoll < specialSharkChance;
        boolean isNormalShark = !isSpecialShark && fishTypeRoll < (specialSharkChance + normalSharkChance);
        boolean isBigFish = !isSpecialShark && !isNormalShark &&
                           fishTypeRoll < (specialSharkChance + normalSharkChance + bigFishChance);

        List<String> filteredTypes;
        Fish.FishType fishType;

        if (isSpecialShark) {
            filteredTypes = fishTypes.stream()
                    .filter(type -> type.startsWith("goldenshark") || type.equals("shark2"))
                    .toList();
            fishType = Fish.FishType.SHARK_SPECIAL;
        } else if (isNormalShark) {
            filteredTypes = fishTypes.stream()
                    .filter(type -> type.equals("shark1"))
                    .toList();
            fishType = Fish.FishType.SHARK_NORMAL;
        } else if (isBigFish) {
            filteredTypes = fishTypes.stream()
                    .filter(type -> {
                        if (type.startsWith("fish")) {
                            int num = Integer.parseInt(type.substring(4));
                            return num >= 6 && num <= 10;
                        }
                        return false;
                    })
                    .toList();
            fishType = Fish.FishType.NORMAL_BIG;
        } else {
            filteredTypes = fishTypes.stream()
                    .filter(type -> {
                        if (type.startsWith("fish")) {
                            int num = Integer.parseInt(type.substring(4));
                            return num >= 1 && num <= 5;
                        }
                        return false;
                    })
                    .toList();
            fishType = Fish.FishType.NORMAL_SMALL;
        }

        if (filteredTypes.isEmpty()) {
            if (isSpecialShark || isNormalShark) {
                filteredTypes = fishTypes.stream()
                        .filter(type -> type.startsWith("shark"))
                        .toList();
                fishType = isSpecialShark ? Fish.FishType.SHARK_SPECIAL : Fish.FishType.SHARK_NORMAL;
            } else {
                filteredTypes = fishTypes.stream()
                        .filter(type -> type.startsWith("fish"))
                        .toList();
                fishType = isBigFish ? Fish.FishType.NORMAL_BIG : Fish.FishType.NORMAL_SMALL;
            }
        }

        if (filteredTypes.isEmpty()) {
            return null;
        }

        String selectedFishType = filteredTypes.get(random.nextInt(filteredTypes.size()));
        FishResource resource = resourceManager.getRandomResource(selectedFishType);
        if (resource == null) {
            return null;
        }

        double speed;
        if (fishType == Fish.FishType.SHARK_NORMAL || fishType == Fish.FishType.SHARK_SPECIAL) {
            speed = (2 + random.nextDouble() * 3) / 5;
        } else if (fishType == Fish.FishType.NORMAL_BIG) {
            speed = (1.5 + random.nextDouble() * 2) / 5;
        } else {
            speed = (1 + random.nextDouble() * 2) / 5;
        }

        Fish fish;
        if (fishType == Fish.FishType.SHARK_NORMAL || fishType == Fish.FishType.SHARK_SPECIAL) {
            fish = new Shark(resource, speed, fishType);
        } else {
            fish = new NormalFish(resource, speed, fishType);
        }

        return fish;
    }

    public static Fish createRandomFish() {
        List<String> fishTypes = resourceManager.getALlFishTypes();
        if (fishTypes.isEmpty()) {
            return null;
        }
        double fishTypeRoll = random.nextDouble();
        boolean isShark = fishTypeRoll < 0.15;
        boolean isSpecialShark = isShark && random.nextDouble() < 0.3;
        boolean isBigFish = !isShark && random.nextDouble() < 0.4;

        List<String> filteredTypes;
        Fish.FishType fishType;

        if (isSpecialShark) {
            filteredTypes = fishTypes.stream()
                    .filter(type -> type.startsWith("goldenshark") || type.equals("shark2"))
                    .toList();
            fishType = Fish.FishType.SHARK_SPECIAL;
        } else if (isShark) {
            filteredTypes = fishTypes.stream()
                    .filter(type -> type.equals("shark1"))
                    .toList();
            fishType = Fish.FishType.SHARK_NORMAL;
        } else if (isBigFish) {
            filteredTypes = fishTypes.stream()
                    .filter(type -> {
                        if (type.startsWith("fish")) {
                            int num = Integer.parseInt(type.substring(4));
                            return num >= 6 && num <= 10;
                        }
                        return false;
                    })
                    .toList();
            fishType = Fish.FishType.NORMAL_BIG;
        } else {
            filteredTypes = fishTypes.stream()
                    .filter(type -> {
                        if (type.startsWith("fish")) {
                            int num = Integer.parseInt(type.substring(4));
                            return num >= 1 && num <= 5;
                        }
                        return false;
                    })
                    .toList();
            fishType = Fish.FishType.NORMAL_SMALL;
        }
        if (filteredTypes.isEmpty()) {
            if (isShark) {
                filteredTypes = fishTypes.stream()
                        .filter(type -> type.startsWith("shark"))
                        .toList();
                fishType = Fish.FishType.SHARK_NORMAL;
            } else {
                filteredTypes = fishTypes.stream()
                        .filter(type -> type.startsWith("fish"))
                        .toList();
                fishType = Fish.FishType.NORMAL_SMALL;
            }
        }
        if (filteredTypes.isEmpty()) {
            return null;
        }

        String selectedFishType = filteredTypes.get(random.nextInt(filteredTypes.size()));
        FishResource resource = resourceManager.getRandomResource(selectedFishType);
        if (resource == null) {
            return null;
        }
        double speed;
        if (fishType == Fish.FishType.SHARK_NORMAL || fishType == Fish.FishType.SHARK_SPECIAL) {
            speed = (2 + random.nextDouble() * 3) / 5;
        } else if (fishType == Fish.FishType.NORMAL_BIG) {
            speed = (1.5 + random.nextDouble() * 2) / 5;
        } else {
            speed = (1 + random.nextDouble() * 2) / 5;
        }
        Fish fish;
        if (fishType == Fish.FishType.SHARK_NORMAL || fishType == Fish.FishType.SHARK_SPECIAL) {
            fish = new Shark(resource, speed, fishType);
        } else {
            fish = new NormalFish(resource, speed, fishType);
        }

        return fish;
    }

    public static Fish createNormalFish(boolean isBigFish) {
        List<String> fishTypes = resourceManager.getALlFishTypes();
        if (fishTypes.isEmpty()) {
            return null;
        }

        List<String> filteredTypes;
        if (isBigFish) {
            filteredTypes = fishTypes.stream()
                    .filter(type -> {
                        if (type.startsWith("fish")) {
                            int num = Integer.parseInt(type.substring(4));
                            return num >= 6 && num <= 10;
                        }
                        return false;
                    })
                    .toList();
        } else {
            filteredTypes = fishTypes.stream()
                    .filter(type -> {
                        if (type.startsWith("fish")) {
                            int num = Integer.parseInt(type.substring(4));
                            return num >= 1 && num <= 5;
                        }
                        return false;
                    })
                    .toList();
        }

        if (filteredTypes.isEmpty()) {
            filteredTypes = fishTypes.stream()
                    .filter(type -> type.startsWith("fish"))
                    .toList();
        }

        if (filteredTypes.isEmpty()) {
            return null;
        }

        String fishType = filteredTypes.get(random.nextInt(filteredTypes.size()));
        FishResource resource = resourceManager.getRandomResource(fishType);
        if (resource == null) {
            return null;
        }

        double speed = (1 + random.nextDouble() * 2) / 5;
        Fish.FishType type = isBigFish ? Fish.FishType.NORMAL_BIG : Fish.FishType.NORMAL_SMALL;
        Fish fish = new NormalFish(resource, speed, type);
        return fish;
    }

    public static Fish createShark(boolean isSpecial) {
        List<String> fishTypes = resourceManager.getALlFishTypes();
        if (fishTypes.isEmpty()) {
            return null;
        }

        List<String> filteredTypes;
        if (isSpecial) {
            filteredTypes = fishTypes.stream()
                    .filter(type -> type.startsWith("goldenshark") || type.equals("shark2"))
                    .toList();
        } else {
            filteredTypes = fishTypes.stream()
                    .filter(type -> type.equals("shark1"))
                    .toList();
        }

        if (filteredTypes.isEmpty()) {
            filteredTypes = fishTypes.stream()
                    .filter(type -> type.startsWith("shark"))
                    .toList();
        }

        if (filteredTypes.isEmpty()) {
            return null;
        }

        String fishType = filteredTypes.get(random.nextInt(filteredTypes.size()));
        FishResource resource = resourceManager.getRandomResource(fishType);
        if (resource == null) {
            return null;
        }

        double speed = (2 + random.nextDouble() * 3) / 5;
        Fish.FishType type = isSpecial ? Fish.FishType.SHARK_SPECIAL : Fish.FishType.SHARK_NORMAL;
        Fish fish = new Shark(resource, speed, type);
        return fish;
    }
}