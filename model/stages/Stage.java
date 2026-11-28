package Ap.Sut.model.stages;

import Ap.Sut.model.game.Game;

public abstract class Stage {

    protected String name;
    protected int waveCount;
    protected int difficulty;
    protected String description;
    protected boolean isUnlocked;
    protected boolean isCompleted;
    protected Game game;

    public Stage(String name, int waveCount, int difficulty) {
        this.name = name;
        this.waveCount = waveCount;
        this.difficulty = difficulty;
        this.description = "";
        this.isUnlocked = false;
        this.isCompleted = false;
    }

    // در فایل Ap/Sut/model/stages/Stage.java
    public String getUniqueId() {
        return getName(); // اگر getName() اسم یکتایی ندارد، بعداً تغییرش می‌دهیم
    }

    public abstract void setupGame(Game game);
    public abstract String getStageType();

    // ===== متد کمکی برای تنظیم نوع مرحله در Game =====
    protected void applyStageType(Game game) {
        game.setStageType(getStageType());
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void unlock() {
        this.isUnlocked = true;
    }

    public void complete() {
        this.isCompleted = true;
    }

    public String getName() { return name; }
    public int getWaveCount() { return waveCount; }
    public int getDifficulty() { return difficulty; }
    public String getDescription() { return description; }
    public boolean isUnlocked() { return isUnlocked; }
    public boolean isCompleted() { return isCompleted; }
    public Game getGame() { return game; }
}