package Ap.Sut.model.stages.special;

import Ap.Sut.model.game.Game;
import Ap.Sut.model.game.Wave;
import Ap.Sut.model.stages.Stage;

public class LockedPlantsStage extends Stage {

    private String[] lockedPlants;

    public LockedPlantsStage(String name, int waveCount, int difficulty) {
        super(name, waveCount, difficulty);
        this.lockedPlants = new String[]{"Repeater", "SnowPea", "WallNut"};
    }

    @Override
    public void setupGame(Game game) {
        this.game = game;

        // ========== دریافت نام فصل ==========
        String chapterName = game.getChapterName();

        System.out.println("🔒 Locked Plants Stage: Some plants are locked!");
        System.out.println("🔒 Locked: " + String.join(", ", lockedPlants));

        int baseDifficulty = difficulty;
        for (int i = 0; i < waveCount; i++) {
            boolean isFinal = (i == waveCount - 1);
            int waveDifficulty = baseDifficulty + (i * 25);
            if (isFinal) {
                waveDifficulty = (int)(waveDifficulty * 2.0);
            }

            // ========== پاس دادن chapterName ==========
            Wave wave = new Wave(i + 1, waveDifficulty, isFinal, chapterName);
            game.addWave(wave);
        }
    }

    public boolean isPlantLocked(String plantName) {
        for (String locked : lockedPlants) {
            if (locked.equalsIgnoreCase(plantName)) {
                return true;
            }
        }
        return false;
    }

    public String[] getLockedPlants() {
        return lockedPlants;
    }

    @Override
    public String getStageType() {
        return "Locked Plants";
    }
}
