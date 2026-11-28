package Ap.Sut.model.game;

import Ap.Sut.model.zombies.Zombie;
import java.util.List;

public class LawnMower {
    private int row;
    private float positionX;
    private float speed = 2f;        // سرعت حرکت
    private boolean isTriggered;
    private boolean isUsed;
    private static final float KILL_RADIUS = 1.2f; // فاصله برخورد

    public LawnMower(int row) {
        this.row = row;
        this.positionX = -0.5f;        // ابتدای ردیف
        this.isTriggered = false;
        this.isUsed = false;
    }

    // فعال‌سازی ماشین (بدون کشتن فوری)
    public void trigger() {
        if (isUsed || isTriggered) return;
        this.isTriggered = true;
        // موقعیت را روی نقطه برخورد (0) قرار می‌دهیم
        this.positionX = 0f;
    }

    // تنظیم موقعیت (برای شروع از جای زامبی)
    public void setPositionX(float pos) {
        this.positionX = pos;
    }

    // آپدیت فریم‌به‌فریم (هر تیک)
    public void update(float deltaTime, List<Zombie> activeZombies) {
        if (!isTriggered || isUsed) return;

        positionX += speed * deltaTime;

        for (Zombie zombie : activeZombies) {
            if (!zombie.isAlive()) continue;
            if (zombie.getLane() != this.row) continue;

            float diff = (float) zombie.getPositionX() - this.positionX;
            // فقط زامبی‌هایی که جلوی ماشین هستند و فاصله‌شان کمتر از شعاع است
            if (diff >= 0 && diff <= KILL_RADIUS) {
                zombie.takeDamage(9999);
                System.out.println("🚜 Mower killed " + zombie.getName() + " at row " + row);
            }
        }

        if (positionX > 10.0f) {
            this.isUsed = true;
            this.isTriggered = false;
        }
    }
    // Getters
    public int getRow() { return row; }
    public float getPositionX() { return positionX; }
    public boolean isTriggered() { return isTriggered; }
    public boolean isUsed() { return isUsed; }
}
