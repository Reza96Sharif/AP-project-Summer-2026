package Ap.Sut.model.zombies.special;

import Ap.Sut.model.zombies.Zombie;

public class FishermanZombie extends Zombie {
    private int hookTimer = 0;
    private static final int HOOK_INTERVAL = 50; // هر ۵ ثانیه

    public FishermanZombie() {
        super("Fisherman", 100, 0.185, 10, 700);
    }

    @Override
    public void onSpawn() {
        System.out.println("🎣 Fisherman Zombie spawned! It will hook your plants!");
    }

    @Override
    public void onTick() {
        hookTimer++;
        if (hookTimer >= HOOK_INTERVAL) {
            hookTimer = 0;
            System.out.println("🎣 Fisherman pulled a plant forward in lane " + lane + "!");
            // در Game باید نزدیک‌ترین گیاه را ۱ خانه به جلو بکشد
        }
    }

    @Override
    public void onAttack() {
        // Fisherman حمله نمی‌کند، قلاب می‌زند
    }

    @Override
    public void onDeath() {
        System.out.println("💀 Fisherman Zombie died!");
    }
}
