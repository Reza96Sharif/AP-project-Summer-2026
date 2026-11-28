package Ap.Sut.model.stages.special;

import Ap.Sut.model.game.Game;
import Ap.Sut.model.game.Wave;
import Ap.Sut.model.stages.Stage;

public class TimedWarStage extends Stage {

    private int timeLimit;
    private int targetKills;

    public TimedWarStage(String name, int waveCount, int difficulty) {
        super(name, waveCount, difficulty);
        this.timeLimit = 50; // 5 seconds
        this.targetKills = 12;
    }

    @Override
    public void setupGame(Game game) {
        this.game = game;

        // ========== دریافت نام فصل ==========
        String chapterName = game.getChapterName();

        System.out.println("⏱️ Timed War Stage: Kill " + targetKills + " zombies in " + timeLimit/10 + " seconds!");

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

    public int getTimeLimit() {
        return timeLimit;
    }

    public int getTargetKills() {
        return targetKills;
    }

    @Override
    public String getStageType() {
        return "Timed War";
    }
}
