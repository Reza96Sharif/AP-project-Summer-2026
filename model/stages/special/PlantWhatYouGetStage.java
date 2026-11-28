package Ap.Sut.model.stages.special;

import Ap.Sut.model.game.Game;
import Ap.Sut.model.game.Wave;
import Ap.Sut.model.stages.Stage;

public class PlantWhatYouGetStage extends Stage {

    private int startingSun;

    public PlantWhatYouGetStage(String name, int waveCount, int difficulty) {
        super(name, waveCount, difficulty);
        this.startingSun = 500;
    }

    @Override
    public void setupGame(Game game) {
        this.game = game;

        // ========== دریافت نام فصل ==========
        String chapterName = game.getChapterName();

        System.out.println("🌱 Plant What You Get Stage: You start with " + startingSun + " sun. No sun producers allowed!");

        int waveCost = 1000;
        for (int i = 0; i < waveCount; i++) {
            boolean isFinal = (i == waveCount - 1);
            int currentWaveCost = waveCost + (i * 500);
            if (isFinal) {
                currentWaveCost = (int)(currentWaveCost * 2.0);
            }

            // ========== پاس دادن chapterName ==========
            Wave wave = new Wave(i + 1, currentWaveCost, isFinal, chapterName);
            game.addWave(wave);
        }
    }

    public int getStartingSun() {
        return startingSun;
    }

    @Override
    public String getStageType() {
        return "Plant What You Get";
    }
}
