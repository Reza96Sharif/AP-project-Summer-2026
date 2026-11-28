package Ap.Sut.model.stages.special;

import Ap.Sut.model.game.Game;
import Ap.Sut.model.game.Wave;
import Ap.Sut.model.stages.Stage;

public class NightOpsStage extends Stage {

    public NightOpsStage(String name, int waveCount, int difficulty) {
        super(name, waveCount, difficulty);
    }

    @Override
    public void setupGame(Game game) {
        this.game = game;

        // ========== فعال کردن حالت شب ==========
        game.setNightStage(true);

        // ========== دریافت نام فصل ==========
        String chapterName = game.getChapterName();

        System.out.println("🌙 Night Ops Stage: No sun from the sky!");
        System.out.println("☀️ Use sun producers (Sunflower, Sun-shroom, etc.) to generate sun!");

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

    @Override
    public String getStageType() {
        return "Night Ops";
    }
}
