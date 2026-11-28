package Ap.Sut.model.stages;

import Ap.Sut.model.game.Game;
import Ap.Sut.model.game.Wave;

public class NormalStage extends Stage {

    public NormalStage(String name, int waveCount, int difficulty) {
        super(name, waveCount, difficulty);
    }

    @Override
    public void setupGame(Game game) {
        this.game = game;
        String chapterName = game.getChapterName();
        int userDifficulty = game.getDifficulty(); // ✅ حالا کار می‌کند

        // هزینه‌ی پایه: با difficulty=1 → 100، با difficulty=5 → 500
        int baseCost = 100 * userDifficulty;

        for (int i = 0; i < waveCount; i++) {
            boolean isFinal = (i == waveCount - 1);
            float multiplier = 1.0f;
            for (int j = 0; j < i; j++) {
                multiplier *= 1.25f; // هر موج ۲۵٪ سخت‌تر
            }
            if (isFinal) {
                multiplier *= 2.0f; // موج آخر دو برابر
            }
            int currentWaveCost = (int)(baseCost * multiplier);
            Wave wave = new Wave(i + 1, currentWaveCost, isFinal, chapterName);
            game.addWave(wave);
        }
    }

    @Override
    public String getStageType() {
        return "Normal";
    }
}
