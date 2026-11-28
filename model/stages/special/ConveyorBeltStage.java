package Ap.Sut.model.stages.special;

import Ap.Sut.model.game.Game;
import Ap.Sut.model.game.Wave;
import Ap.Sut.model.stages.Stage;
import Ap.Sut.model.plants.PlantFactory;
import Ap.Sut.model.user.User;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

public class ConveyorBeltStage extends Stage {

    private List<String> availablePlants;
    private Random random;
    private int plantTimer;
    private static final int PLANT_INTERVAL = 400; // زمان آمدن کارت جدید روی نوار
    private int maxPlantsOnBelt;
    private Game gameRef;
    private User currentUser;

    public ConveyorBeltStage(String name, int waveCount, int difficulty) {
        super(name, waveCount, difficulty);
        this.availablePlants = new ArrayList<>();
        this.random = new Random();
        this.plantTimer = 0;
        this.maxPlantsOnBelt = 6;
        this.gameRef = null;
        this.currentUser = null;
    }

    @Override
    public void setupGame(Game game) {
        this.game = game;
        this.gameRef = game;
        this.currentUser = game.getCurrentUser();

        game.setConveyorBelt(true);
        game.setConveyorBeltStage(this);

        // ۱. دریافت فقط و فقط گیاهان آنلاک‌شده کاربر
        List<String> pool = getUnlockedPlantsPool();

        // ۲. انتخاب تصادفی ۲ کارت از گیاهان آنلاک‌شده برای شروع
        availablePlants.clear();
        for (int i = 0; i < 2 && !pool.isEmpty(); i++) {
            String plant = pool.get(random.nextInt(pool.size()));
            availablePlants.add(plant);
        }

        // ۳. تنظیم لیست در Game
        game.setAvailablePlants(new ArrayList<>(availablePlants));

        // ۴. ساخت امواج زامبی
        String chapterName = game.getChapterName();
        int baseCost = 100 * game.getDifficulty();
        for (int i = 0; i < waveCount; i++) {
            boolean isFinal = (i == waveCount - 1);
            float multiplier = 1.0f;
            for (int j = 0; j < i; j++) {
                multiplier *= 1.25f;
            }
            if (isFinal) {
                multiplier *= 2.0f;
            }
            int currentWaveCost = (int) (baseCost * multiplier);
            Wave wave = new Wave(i + 1, currentWaveCost, isFinal, chapterName);
            game.addWave(wave);
        }
    }

    // متد اختصاصی برای گرفتن گیاهان آنلاک‌شده کاربر
    private List<String> getUnlockedPlantsPool() {
        if (currentUser == null || currentUser.getUnlockedPlants() == null) {
            return new ArrayList<>();
        }

        // فیلتر: فقط گیاهانی که کاربر آنلاک کرده و در دیتابیس بازی وجود دارند (بدون Sunflower)
        return currentUser.getUnlockedPlants().stream()
            .filter(currentUser::isPlantUnlocked)
            .filter(p -> !p.equalsIgnoreCase("Sunflower") && !p.equalsIgnoreCase("TwinSunflower"))
            .collect(Collectors.toList());
    }
    public List<String> getAvailablePlants() {
        if (gameRef != null) {
            return gameRef.getAvailablePlants();
        }
        return availablePlants;
    }

    public String getBeltStatus() {
        if (gameRef == null) {
            return "🌱 Belt status unavailable";
        }
        List<String> currentBelt = gameRef.getAvailablePlants();
        if (currentBelt == null || currentBelt.isEmpty()) {
            return "🌱 Belt is empty";
        }
        return "🌱 Plants on belt: " + String.join(", ", currentBelt);
    }
    public void updateConveyorBelt() {
        if (gameRef == null) return;

        plantTimer++;
        if (plantTimer >= PLANT_INTERVAL) {
            plantTimer = 0;
            List<String> currentBelt = gameRef.getAvailablePlants();
            if (currentBelt.size() < maxPlantsOnBelt) {
                List<String> pool = getUnlockedPlantsPool();
                if (!pool.isEmpty()) {
                    String newPlant = pool.get(random.nextInt(pool.size()));
                    currentBelt.add(newPlant);
                    availablePlants = new ArrayList<>(currentBelt);
                    System.out.println("📦 New plant on conveyor belt: " + newPlant);
                }
            }
        }
    }

    public boolean usePlantFromBelt(String plantName) {
        if (availablePlants.contains(plantName)) {
            availablePlants.remove(plantName);
            if (gameRef != null) {
                gameRef.getAvailablePlants().remove(plantName);
            }
            return true;
        }
        return false;
    }

    @Override
    public String getStageType() {
        return "ConveyorBelt";
    }
}
