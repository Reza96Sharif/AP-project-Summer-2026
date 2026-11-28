package Ap.Sut.model.stages.special;

import Ap.Sut.model.game.Game;
import Ap.Sut.model.game.Wave;
import Ap.Sut.model.stages.Stage;

public class SaveOurSeedsStage extends Stage {

    private int seedX;
    private int seedY;

    public SaveOurSeedsStage(String name, int waveCount, int difficulty) {
        super(name, waveCount, difficulty);
        this.seedX = 4;
        this.seedY = 2;
    }

    @Override
    public void setupGame(Game game) {
        this.game = game;

        // ========== دریافت نام فصل ==========
        String chapterName = game.getChapterName();

        System.out.println("🛡️ Save Our Seeds Stage: Protect the seeds at (" + seedX + ", " + seedY + ")!");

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

    public int getSeedX() {
        return seedX;
    }

    public int getSeedY() {
        return seedY;
    }

    @Override
    public String getStageType() {
        return "Save Our Seeds";
    }
}
