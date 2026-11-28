package Ap.Sut.model.game;

import Ap.Sut.model.zombies.special.RaZombie;

public class SunDrop {

    private int x;
    private int targetRow;
    private SunType type;
    private boolean collected;
    private float currentYProgress;
    private boolean reachedGround;
    private boolean hasLoggedGroundReached;

    // تایمر انقضا
    private int timeOnGroundTicks = 0;
    private static final int MAX_GROUND_TICKS = 500;
    private boolean expired = false;

    private static final float FALL_DURATION = 130f;

    // ===== سیستم جذب =====
    private boolean isBeingPulled = false;
    private float pullStartX, pullStartY, pullTargetX, pullTargetY;
    private float pullProgress = 0f;
    private static final float PULL_SPEED = 0.02f; // سرعت جذب در هر تیک
    private RaZombie pullTargetZombie; // زامبی هدف

    public SunDrop(int x, int targetRow, SunType type) {
        this.x = x;
        this.targetRow = targetRow;
        this.type = type;
        this.collected = false;
        this.currentYProgress = 0f;
        this.reachedGround = false;
        this.hasLoggedGroundReached = false;
    }

    public void update(int ticks) {
        if (collected || expired) return;

        // اگر در حال جذب شدن است، پیشرفت جذب را آپدیت کن
        if (isBeingPulled) {
            pullProgress += ticks * PULL_SPEED;
            if (pullProgress >= 1.0f) {
                pullProgress = 1.0f;
                // رسیدن به زامبی: جمع آوری خورشید
                if (pullTargetZombie != null) {
                    pullTargetZombie.addStolenSun(this.getSunValue());
                }
                this.collect();
            }
            return; // در حال جذب، سقوط عادی نداریم
        }

        // سقوط عادی
        if (!reachedGround) {
            currentYProgress += ticks / FALL_DURATION;
            if (currentYProgress >= 1.0f) {
                currentYProgress = 1.0f;
                reachedGround = true;
                if (!hasLoggedGroundReached) {
                    System.out.println("Sun reached the ground at lane " + targetRow + ", col " + x);
                    hasLoggedGroundReached = true;
                }
            }
        } else {
            timeOnGroundTicks += ticks;
            if (timeOnGroundTicks >= MAX_GROUND_TICKS) {
                expired = true;
                System.out.println("⏳ Sun at (" + x + ", " + targetRow + ") expired.");
            }
        }
    }

    public void collect() {
        this.collected = true;
    }

    // ===== متدهای جذب =====
    public void startPull(float startX, float startY, float targetX, float targetY, RaZombie targetZombie) {
        this.isBeingPulled = true;
        this.pullStartX = startX;
        this.pullStartY = startY;
        this.pullTargetX = targetX;
        this.pullTargetY = targetY;
        this.pullProgress = 0f;
        this.pullTargetZombie = targetZombie;
        // دیگر سقوط عادی متوقف می‌شود
        this.reachedGround = true; // فرض می‌کنیم روی زمین است
    }

    public boolean isBeingPulled() { return isBeingPulled; }
    public float getPullProgress() { return pullProgress; }
    public float getRenderX() {
        if (isBeingPulled) {
            return pullStartX + (pullTargetX - pullStartX) * pullProgress;
        }
        return x; // برمی‌گرداند مقدار پیش‌فرض (که در rendering از ستون استفاده می‌شود)
    }
    public float getRenderY() {
        if (isBeingPulled) {
            return pullStartY + (pullTargetY - pullStartY) * pullProgress;
        }
        // در حالت عادی، در rendering محاسبه می‌شود
        return -1; // علامت -1 یعنی از روش قدیمی استفاده کن
    }

    // Getters existing
    public int getX() { return x; }
    public int getY() { return targetRow; }
    public float getCurrentYProgress() { return currentYProgress; }
    public SunType getType() { return type; }
    public int getSunValue() { return type.getValue(); }
    public boolean isCollected() { return collected; }
    public boolean isReachedGround() { return reachedGround; }
    public boolean isExpired() { return expired; }
}