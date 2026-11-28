package Ap.Sut.model.stages.special;

import Ap.Sut.model.game.Game;
import Ap.Sut.model.game.Wave;
import Ap.Sut.model.stages.Stage;
import Ap.Sut.model.zombies.Zombie;

public class DeadLineStage extends Stage {

    private int deadLineX;
    private boolean gameLost;

    public DeadLineStage(String name, int waveCount, int difficulty) {
        super(name, waveCount, difficulty);
        this.deadLineX = 3;
        this.gameLost = false;
    }

    @Override
    public void setupGame(Game game) {
        this.game = game;
        game.setDeadLine(deadLineX);
        // ========== دریافت نام فصل ==========
        String chapterName = game.getChapterName();

        System.out.println("🚫 Dead Line Stage: Zombies can't pass column " + deadLineX + "!");
        System.out.println("💀 If a zombie crosses the line, YOU LOSE!");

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

    public void checkDeadLine(Game game) {
        if (game == null || game.isGameOver()) return;

        for ( Zombie zombie : game.getActiveZombies()) {
            if (!zombie.isAlive()) continue;
            if (zombie.getPositionX() <= deadLineX) {
                gameLost = true;
                System.out.println("💀 ZOMBIE CROSSED THE DEAD LINE AT COLUMN " + deadLineX + "!");
                System.out.println("💀 YOU LOSE!");
                break;
            }
        }
    }

    public boolean isGameLost() {
        return gameLost;
    }

    public int getDeadLineX() {
        return deadLineX;
    }

    @Override
    public String getStageType() {
        return "Dead Line";
    }
}
