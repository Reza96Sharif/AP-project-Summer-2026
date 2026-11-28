package Ap.Sut.model.stages.special;

import Ap.Sut.model.game.Game;
import Ap.Sut.model.game.Wave;
import Ap.Sut.model.stages.Stage;

public class LoveYourPlantsStage extends Stage {

    private int maxPlantLoss;

    public LoveYourPlantsStage(String name, int waveCount, int difficulty) {
        super(name, waveCount, difficulty);
        this.maxPlantLoss = 5;
    }

    @Override
    public void setupGame(Game game) {
        this.game = game;

        // ========== دریافت نام فصل ==========
        String chapterName = game.getChapterName();

        System.out.println("💚 Love Your Plants Stage: You can only lose " + maxPlantLoss + " plants!");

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

    public int getMaxPlantLoss() {
        return maxPlantLoss;
    }

    @Override
    public String getStageType() {
        return "Love Your Plants";
    }
}
