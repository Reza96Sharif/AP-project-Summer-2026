package Ap.Sut.model.game;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class SunManager {

    private int currentSun;
    private List<SunDrop> fallingSuns;
    private int dropTimer;
    private Random random;
    private int gameTime;
    private boolean isNightMode;

    private static final int BASE_INTERVAL = 300;
    private static final int MAX_INTERVAL = 400;

    public SunManager() {
        this.currentSun = 5000;
        this.fallingSuns = new ArrayList<>();
        this.dropTimer = 0;
        this.random = new Random();
        this.gameTime = 0;
        this.isNightMode = false;
    }

    public void setNightMode(boolean night) {
        this.isNightMode = night;
        if (night) {
            System.out.println("🌙 Night mode: No sun will fall from the sky!");
        } else {
            System.out.println("☀️ Day mode: Sun will fall normally.");
        }
    }

    public void update(int ticks) {
        gameTime += ticks;

        // ۱. به‌روزرسانی همه خورشیدها (سقوط و انقضا)
        for (SunDrop drop : fallingSuns) {
            drop.update(ticks);
        }

        // ۲. حذف خورشیدهای جمع‌آوری شده یا منقضی
        fallingSuns.removeIf(drop -> drop.isCollected() || drop.isExpired());

        // ۳. تولید خورشید جدید (اگر شب نباشد)
        if (isNightMode) return;

        dropTimer += ticks;
        int interval = calculateDropInterval();
        if (dropTimer >= interval) {
            dropTimer = 0;
            spawnSunDrop();
        }
    }

    // ===== فقط به‌روزرسانی خورشیدهای موجود (بدون تولید) =====
    public void updateFallingSunsOnly(int ticks) {
        for (SunDrop drop : fallingSuns) {
            drop.update(ticks);
        }
        fallingSuns.removeIf(drop -> drop.isCollected() || drop.isExpired());
    }

    private int calculateDropInterval() {
        return (int)(BASE_INTERVAL + 0.05 * gameTime);
    }

    private void spawnSunDrop() {
        int x = random.nextInt(9);
        int y = random.nextInt(5);
        SunType type = selectSunType();
        SunDrop drop = new SunDrop(x, y, type);
        fallingSuns.add(drop);
        System.out.println("New " + type.name() + " sun is dropping at position (" + x + ", " + y + ")");
    }

    private SunType selectSunType() {
        int roll = random.nextInt(100);
        if (roll < 80) return SunType.NORMAL;
        else if (roll < 95) return SunType.SPECIAL;
        else return SunType.RADIOACTIVE;
    }

    public void collectSun(SunDrop drop) {
        if (drop.isCollected() || drop.isExpired()) return;
        drop.collect();
        currentSun += drop.getSunValue();
        System.out.println("Collected sun! +" + drop.getSunValue());
    }

    public void collectSunAt(int x, int y) {
        for (SunDrop drop : fallingSuns) {
            if (!drop.isCollected() && !drop.isExpired() && drop.getX() == x && drop.getY() == y) {
                collectSun(drop);
                return;
            }
        }
        System.out.println("No sun at position (" + x + ", " + y + ")");
    }

    public void addSunDrop(SunDrop drop) {
        fallingSuns.add(drop);
    }

    // ===== GETTERS =====
    public List<SunDrop> getFallingSuns() { return fallingSuns; }
    public int getCurrentSun() { return currentSun; }
    public void addSun(int amount) { this.currentSun += amount; }
    public boolean spendSun(int amount) {
        if (currentSun >= amount) {
            currentSun -= amount;
            return true;
        }
        return false;
    }
}
