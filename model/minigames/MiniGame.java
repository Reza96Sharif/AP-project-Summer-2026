package Ap.Sut.model.minigames;

public abstract class MiniGame {

    protected String name;
    protected int currentLevel;
    protected int maxLevel;
    protected boolean isUnlocked;
    protected boolean isCompleted;

    public MiniGame(String name, int maxLevel) {
        this.name = name;
        this.maxLevel = maxLevel;
        this.currentLevel = 1;
        this.isUnlocked = false;
        this.isCompleted = false;
    }

    public abstract void start();
    public abstract void update();
    public abstract String getStatus();

    // متدهای جدید برای یکپارچگی با حلقه‌ی مینی‌گیم
    public boolean isGameOver() {
        // زیرکلاس‌ها باید این را override کنند
        return false;
    }

    public boolean isWin() {
        return false;
    }

    public void nextLevel() {
        if (currentLevel < maxLevel) {
            currentLevel++;
            System.out.println("Level " + currentLevel + " unlocked!");
        }
    }

    public void unlock() {
        this.isUnlocked = true;
    }

    public void complete() {
        this.isCompleted = true;
    }

    public String getName() { return name; }
    public int getCurrentLevel() { return currentLevel; }
    public int getMaxLevel() { return maxLevel; }
    public boolean isUnlocked() { return isUnlocked; }
    public boolean isCompleted() { return isCompleted; }
}
